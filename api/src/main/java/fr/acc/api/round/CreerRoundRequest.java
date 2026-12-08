package fr.acc.api.round;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/** Round à créer : l'id est optionnel et généré s'il est absent. */
public record CreerRoundRequest(UUID id, @NotNull @Min(1) Integer numero) {
}
