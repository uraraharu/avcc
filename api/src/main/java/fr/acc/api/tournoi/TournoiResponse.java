package fr.acc.api.tournoi;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.acc.api.jeu.JeuResponse;
import fr.acc.api.round.RoundResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Détail d'un tournoi, avec son jeu et ses rounds. */
public record TournoiResponse(
        UUID id,
        String nom,
        boolean actif,
        @JsonFormat(pattern = FORMAT_DATE) LocalDate dateDebut,
        @JsonFormat(pattern = FORMAT_DATE) LocalDate dateFin,
        int nombreEquipes,
        JeuResponse jeu,
        List<RoundResponse> rounds) {

    public static final String FORMAT_DATE = "dd/MM/yyyy";

    public TournoiResponse {
        rounds = List.copyOf(rounds);
    }

    public static TournoiResponse de(Tournoi tournoi, List<RoundResponse> rounds) {
        return new TournoiResponse(tournoi.getId(), tournoi.getNom(), tournoi.isActif(), tournoi.getDateDebut(),
                tournoi.getDateFin(), tournoi.getNombreEquipes(), JeuResponse.de(tournoi.getJeu()), rounds);
    }
}
