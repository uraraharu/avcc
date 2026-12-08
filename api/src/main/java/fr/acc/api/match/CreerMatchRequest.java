package fr.acc.api.match;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Match à créer : l'id (UUID) est optionnel et généré s'il est absent ; au moins 2 équipes. */
public record CreerMatchRequest(
        String id,
        @NotNull @Min(1) Integer numero,
        @NotNull @Size(min = 2) List<@NotBlank String> equipeIds) {
}
