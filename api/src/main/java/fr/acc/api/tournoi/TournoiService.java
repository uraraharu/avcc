package fr.acc.api.tournoi;

import fr.acc.api.common.Ids;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.equipe.EquipeRepository;
import fr.acc.api.jeu.Jeu;
import fr.acc.api.jeu.JeuRepository;
import fr.acc.api.jeu.JeuService;
import fr.acc.api.match.MatchRepository;
import fr.acc.api.round.RoundRepository;
import fr.acc.api.round.RoundService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class TournoiService {

    private final TournoiRepository tournois;
    private final JeuRepository jeux;
    private final JeuService jeuService;
    private final RoundService roundService;
    private final EquipeRepository equipes;
    private final RoundRepository rounds;
    private final MatchRepository matchs;

    public TournoiService(TournoiRepository tournois, JeuRepository jeux, JeuService jeuService,
                          RoundService roundService, EquipeRepository equipes, RoundRepository rounds,
                          MatchRepository matchs) {
        this.tournois = tournois;
        this.jeux = jeux;
        this.jeuService = jeuService;
        this.roundService = roundService;
        this.equipes = equipes;
        this.rounds = rounds;
        this.matchs = matchs;
    }

    public List<TournoiResume> lister() {
        List<Tournoi> tous = tournois.findAll();
        Map<String, Jeu> jeuxParId = jeux.findAllById(tous.stream().map(Tournoi::jeuId).distinct().toList())
                .stream().collect(Collectors.toMap(Jeu::id, Function.identity()));
        return tous.stream().map(t -> TournoiResume.de(t, jeuxParId.get(t.jeuId()))).toList();
    }

    public Tournoi trouver(String id) {
        return tournois.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Tournoi", id));
    }

    public TournoiResponse obtenir(String id) {
        Tournoi tournoi = trouver(id);
        Jeu jeu = jeux.findById(tournoi.jeuId()).orElse(null);
        return TournoiResponse.de(tournoi, jeu, roundService.lister(id));
    }

    public TournoiResponse creer(CreerTournoiRequest requete) {
        jeuService.obtenir(requete.jeuId());
        verifierDates(requete.dateDebut(), requete.dateFin());
        boolean actif = requete.actif() == null || requete.actif();
        Tournoi tournoi = tournois.save(new Tournoi(Ids.nouveau(), requete.nom().trim(), actif,
                requete.dateDebut(), requete.dateFin(), requete.jeuId(), requete.nombreEquipes()));
        return obtenir(tournoi.id());
    }

    public TournoiResponse modifier(String id, ModifierTournoiRequest requete) {
        Tournoi actuel = trouver(id);
        if (requete.jeuId() != null) {
            jeuService.obtenir(requete.jeuId());
        }
        int nombreEquipes = requete.nombreEquipes() == null ? actuel.nombreEquipes() : requete.nombreEquipes();
        if (nombreEquipes < equipes.countByTournoiId(id)) {
            throw new RequeteInvalideException("Le nombre d'équipes est inférieur au nombre d'équipes inscrites");
        }
        Tournoi modifie = new Tournoi(
                actuel.id(),
                requete.nom() == null ? actuel.nom() : requete.nom().trim(),
                requete.actif() == null ? actuel.actif() : requete.actif(),
                requete.dateDebut() == null ? actuel.dateDebut() : requete.dateDebut(),
                requete.dateFin() == null ? actuel.dateFin() : requete.dateFin(),
                requete.jeuId() == null ? actuel.jeuId() : requete.jeuId(),
                nombreEquipes);
        verifierDates(modifie.dateDebut(), modifie.dateFin());
        tournois.save(modifie);
        return obtenir(id);
    }

    /** Supprime le tournoi ainsi que ses équipes, rounds et matchs (qui n'existent pas en dehors). */
    public void supprimer(String id) {
        trouver(id);
        matchs.deleteByTournoiId(id);
        rounds.deleteByTournoiId(id);
        equipes.deleteByTournoiId(id);
        tournois.deleteById(id);
    }

    private static void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut != null && fin != null && fin.isBefore(debut)) {
            throw new RequeteInvalideException("La date de fin doit être postérieure à la date de début");
        }
    }
}
