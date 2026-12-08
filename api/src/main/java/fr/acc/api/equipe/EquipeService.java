package fr.acc.api.equipe;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.Ids;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.jeu.Evenement;
import fr.acc.api.jeu.Jeu;
import fr.acc.api.jeu.JeuRepository;
import fr.acc.api.joueur.JoueurRepository;
import fr.acc.api.match.Match;
import fr.acc.api.tournoi.Tournoi;
import fr.acc.api.tournoi.TournoiRepository;
import java.util.List;
import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class EquipeService {

    private final EquipeRepository equipes;
    private final TournoiRepository tournois;
    private final JoueurRepository joueurs;
    private final JeuRepository jeux;
    private final MongoTemplate mongoTemplate;

    public EquipeService(EquipeRepository equipes, TournoiRepository tournois, JoueurRepository joueurs,
                         JeuRepository jeux, MongoTemplate mongoTemplate) {
        this.equipes = equipes;
        this.tournois = tournois;
        this.joueurs = joueurs;
        this.jeux = jeux;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Equipe> lister(String tournoiId) {
        trouverTournoi(tournoiId);
        return equipes.findByTournoiId(tournoiId);
    }

    public Equipe obtenir(String tournoiId, String equipeId) {
        return equipes.findByIdAndTournoiId(equipeId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Équipe", equipeId));
    }

    public Equipe creer(String tournoiId, EquipeRequest requete) {
        Tournoi tournoi = trouverTournoi(tournoiId);
        if (requete.nom() == null || requete.nom().isBlank()) {
            throw new RequeteInvalideException("Le nom de l'équipe est obligatoire");
        }
        if (equipes.countByTournoiId(tournoiId) >= tournoi.nombreEquipes()) {
            throw new ConflitException("Le tournoi est complet (" + tournoi.nombreEquipes() + " équipes)");
        }
        String nom = requete.nom().trim();
        verifierNomLibre(tournoiId, nom);
        return equipes.save(new Equipe(Ids.nouveau(), tournoiId, nom, requete.imageUrl(), 0, List.of()));
    }

    public Equipe modifier(String tournoiId, String equipeId, EquipeRequest requete) {
        Equipe actuelle = obtenir(tournoiId, equipeId);
        String nom = requete.nom() == null ? actuelle.nom() : requete.nom().trim();
        if (!nom.equals(actuelle.nom())) {
            verifierNomLibre(tournoiId, nom);
        }
        String imageUrl = requete.imageUrl() == null ? actuelle.imageUrl() : requete.imageUrl();
        return equipes.save(actuelle.avecInfos(nom, imageUrl));
    }

    /** Retire l'équipe du tournoi et de tous les matchs où elle figurait. */
    public void supprimer(String tournoiId, String equipeId) {
        obtenir(tournoiId, equipeId);
        mongoTemplate.updateMulti(
                Query.query(Criteria.where("tournoiId").is(tournoiId)),
                new Update().pull("scores", new Document("equipeId", equipeId)),
                Match.class);
        equipes.deleteById(equipeId);
    }

    public Equipe ajouterJoueur(String tournoiId, String equipeId, String joueurId) {
        Equipe equipe = obtenir(tournoiId, equipeId);
        if (!joueurs.existsById(joueurId)) {
            throw new RessourceIntrouvableException("Joueur", joueurId);
        }
        if (equipe.joueurIds().contains(joueurId)) {
            return equipe;
        }
        if (equipes.existsByTournoiIdAndJoueurIds(tournoiId, joueurId)) {
            throw new ConflitException("Ce joueur fait déjà partie d'une autre équipe de ce tournoi");
        }
        return equipes.save(equipe.avecJoueur(joueurId));
    }

    public Equipe retirerJoueur(String tournoiId, String equipeId, String joueurId) {
        Equipe equipe = obtenir(tournoiId, equipeId);
        if (!equipe.joueurIds().contains(joueurId)) {
            throw new RessourceIntrouvableException("Joueur dans l'équipe", joueurId);
        }
        return equipes.save(equipe.sansJoueur(joueurId));
    }

    /**
     * Attribue à l'équipe les points d'un évènement du jeu du tournoi (ex. : victoire, pentakill).
     * L'incrément est atomique côté MongoDB.
     */
    public Equipe attribuerEvenement(String tournoiId, String equipeId, String evenementId) {
        Tournoi tournoi = trouverTournoi(tournoiId);
        obtenir(tournoiId, equipeId);
        Jeu jeu = jeux.findById(tournoi.jeuId())
                .orElseThrow(() -> new RessourceIntrouvableException("Jeu", tournoi.jeuId()));
        Evenement evenement = jeu.evenement(evenementId)
                .orElseThrow(() -> new RessourceIntrouvableException("Évènement", evenementId));
        return mongoTemplate.findAndModify(
                Query.query(Criteria.where("_id").is(equipeId)),
                new Update().inc("points", evenement.points()),
                FindAndModifyOptions.options().returnNew(true),
                Equipe.class);
    }

    private Tournoi trouverTournoi(String tournoiId) {
        return tournois.findById(tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Tournoi", tournoiId));
    }

    private void verifierNomLibre(String tournoiId, String nom) {
        if (equipes.existsByTournoiIdAndNom(tournoiId, nom)) {
            throw new ConflitException("Une équipe porte déjà ce nom dans ce tournoi : " + nom);
        }
    }
}
