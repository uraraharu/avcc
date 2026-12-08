package fr.acc.api.tournoi;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

/** Mise à jour partielle : un champ absent (null) n'est pas modifié. */
public record ModifierTournoiRequest(
        @Size(min = 1, max = 100) String nom,
        UUID jeuId,
        Boolean actif,
        @Min(2) Integer nombreEquipes,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateDebut,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateFin) {
}
