package fr.acc.api.jeu;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreerJeuRequest(
        @NotBlank @Size(max = 100) String titre,
        @Size(max = 2048) String imageUrl,
        List<@Valid EvenementDto> evenements) {
}
