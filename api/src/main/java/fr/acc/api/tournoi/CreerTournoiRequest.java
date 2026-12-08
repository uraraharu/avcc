package fr.acc.api.tournoi;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Dates au format DD/MM/YYYY. Un tournoi est actif par défaut. */
public record CreerTournoiRequest(
        @NotBlank @Size(max = 100) String nom,
        @NotBlank String jeuId,
        @NotNull @Min(2) Integer nombreEquipes,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateDebut,
        @JsonFormat(pattern = TournoiResponse.FORMAT_DATE) LocalDate dateFin,
        Boolean actif) {
}
