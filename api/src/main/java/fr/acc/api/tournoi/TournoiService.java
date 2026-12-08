package fr.acc.api.tournoi;

import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.equipe.EquipeRepository;
import fr.acc.api.jeu.Jeu;
import fr.acc.api.jeu.JeuService;
import fr.acc.api.round.RoundService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TournoiService {

    private final TournoiRepository tournois;
    private final JeuService jeuService;
    private final RoundService roundService;
    private final EquipeRepository equipes;

    public TournoiService(TournoiRepository tournois, JeuService jeuService, RoundService roundService,
                          EquipeRepository equipes) {
        this.tournois = tournois;
        this.jeuService = jeuService;
        this.roundService = roundService;
        this.equipes = equipes;
    }

    @Transactional(readOnly = true)
    public List<TournoiResume> lister() {
        return tournois.findAllAvecJeu().stream().map(TournoiResume::de).toList();
    }

    @Transactional(readOnly = true)
    public TournoiResponse obtenir(UUID id) {
        return TournoiResponse.de(trouver(id), roundService.lister(id));
    }

    public TournoiResponse creer(CreerTournoiRequest requete) {
        Jeu jeu = jeuService.trouver(requete.jeuId());
        verifierDates(requete.dateDebut(), requete.dateFin());
        boolean actif = requete.actif() == null || requete.actif();
        Tournoi tournoi = tournois.save(new Tournoi(UUID.randomUUID(), requete.nom().trim(), actif,
                requete.dateDebut(), requete.dateFin(), jeu, requete.nombreEquipes()));
        return TournoiResponse.de(tournoi, List.of());
    }

    public TournoiResponse modifier(UUID id, ModifierTournoiRequest requete) {
        Tournoi tournoi = trouver(id);
        Jeu jeu = requete.jeuId() == null ? tournoi.getJeu() : jeuService.trouver(requete.jeuId());
        int nombreEquipes = requete.nombreEquipes() == null ? tournoi.getNombreEquipes() : requete.nombreEquipes();
        if (nombreEquipes < equipes.countByTournoi_Id(id)) {
            throw new RequeteInvalideException("Le nombre d'équipes est inférieur au nombre d'équipes inscrites");
        }
        LocalDate debut = requete.dateDebut() == null ? tournoi.getDateDebut() : requete.dateDebut();
        LocalDate fin = requete.dateFin() == null ? tournoi.getDateFin() : requete.dateFin();
        verifierDates(debut, fin);
        tournoi.modifier(
                requete.nom() == null ? tournoi.getNom() : requete.nom().trim(),
                requete.actif() == null ? tournoi.isActif() : requete.actif(),
                debut, fin, jeu, nombreEquipes);
        return TournoiResponse.de(tournoi, roundService.lister(id));
    }

    /** Supprime le tournoi ; ses équipes, rounds, matchs et scores suivent (ON DELETE CASCADE). */
    public void supprimer(UUID id) {
        tournois.delete(trouver(id));
    }

    public Tournoi trouver(UUID id) {
        return tournois.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Tournoi", id.toString()));
    }

    private static void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut != null && fin != null && fin.isBefore(debut)) {
            throw new RequeteInvalideException("La date de fin doit être postérieure à la date de début");
        }
    }
}
