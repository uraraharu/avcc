package fr.acc.api.equipe;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.jeu.Evenement;
import fr.acc.api.joueur.Joueur;
import fr.acc.api.joueur.JoueurRepository;
import fr.acc.api.tournoi.Tournoi;
import fr.acc.api.tournoi.TournoiService;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EquipeService {

    private final EquipeRepository equipes;
    private final TournoiService tournoiService;
    private final JoueurRepository joueurs;

    public EquipeService(EquipeRepository equipes, TournoiService tournoiService, JoueurRepository joueurs) {
        this.equipes = equipes;
        this.tournoiService = tournoiService;
        this.joueurs = joueurs;
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> lister(UUID tournoiId) {
        tournoiService.trouver(tournoiId);
        return equipes.findByTournoi_IdOrderByNomAsc(tournoiId).stream().map(EquipeResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EquipeResponse obtenir(UUID tournoiId, UUID equipeId) {
        return EquipeResponse.de(trouver(tournoiId, equipeId));
    }

    public EquipeResponse creer(UUID tournoiId, EquipeRequest requete) {
        Tournoi tournoi = tournoiService.trouver(tournoiId);
        if (requete.nom() == null || requete.nom().isBlank()) {
            throw new RequeteInvalideException("Le nom de l'équipe est obligatoire");
        }
        if (equipes.countByTournoi_Id(tournoiId) >= tournoi.getNombreEquipes()) {
            throw new ConflitException("Le tournoi est complet (" + tournoi.getNombreEquipes() + " équipes)");
        }
        String nom = requete.nom().trim();
        verifierNomLibre(tournoiId, nom);
        return EquipeResponse.de(equipes.save(new Equipe(UUID.randomUUID(), tournoi, nom, requete.imageUrl())));
    }

    public EquipeResponse modifier(UUID tournoiId, UUID equipeId, EquipeRequest requete) {
        Equipe equipe = trouver(tournoiId, equipeId);
        String nom = requete.nom() == null ? equipe.getNom() : requete.nom().trim();
        if (!nom.equals(equipe.getNom())) {
            verifierNomLibre(tournoiId, nom);
        }
        equipe.modifier(nom, requete.imageUrl() == null ? equipe.getImageUrl() : requete.imageUrl());
        return EquipeResponse.de(equipe);
    }

    /** Retire l'équipe du tournoi ; ses scores de match suivent (ON DELETE CASCADE). */
    public void supprimer(UUID tournoiId, UUID equipeId) {
        equipes.delete(trouver(tournoiId, equipeId));
    }

    public EquipeResponse ajouterJoueur(UUID tournoiId, UUID equipeId, UUID joueurId) {
        Equipe equipe = trouver(tournoiId, equipeId);
        Joueur joueur = joueurs.findById(joueurId)
                .orElseThrow(() -> new RessourceIntrouvableException("Joueur", joueurId.toString()));
        if (equipe.contientJoueur(joueurId)) {
            return EquipeResponse.de(equipe);
        }
        if (equipes.joueurInscritDansTournoi(tournoiId, joueurId)) {
            throw new ConflitException("Ce joueur fait déjà partie d'une autre équipe de ce tournoi");
        }
        equipe.ajouterJoueur(joueur);
        return EquipeResponse.de(equipe);
    }

    public EquipeResponse retirerJoueur(UUID tournoiId, UUID equipeId, UUID joueurId) {
        Equipe equipe = trouver(tournoiId, equipeId);
        if (!equipe.retirerJoueur(joueurId)) {
            throw new RessourceIntrouvableException("Joueur dans l'équipe", joueurId.toString());
        }
        return EquipeResponse.de(equipe);
    }

    /** Attribue à l'équipe les points d'un évènement du jeu du tournoi (ex. : victoire, pentakill). */
    public EquipeResponse attribuerEvenement(UUID tournoiId, UUID equipeId, UUID evenementId) {
        Equipe equipe = trouver(tournoiId, equipeId);
        Evenement evenement = tournoiService.trouver(tournoiId).getJeu().evenement(evenementId)
                .orElseThrow(() -> new RessourceIntrouvableException("Évènement", evenementId.toString()));
        equipes.ajouterPoints(equipe.getId(), evenement.getPoints());
        return EquipeResponse.de(trouver(tournoiId, equipeId));
    }

    private Equipe trouver(UUID tournoiId, UUID equipeId) {
        return equipes.findByIdAndTournoi_Id(equipeId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Équipe", equipeId.toString()));
    }

    private void verifierNomLibre(UUID tournoiId, String nom) {
        if (equipes.existsByTournoi_IdAndNom(tournoiId, nom)) {
            throw new ConflitException("Une équipe porte déjà ce nom dans ce tournoi : " + nom);
        }
    }
}
