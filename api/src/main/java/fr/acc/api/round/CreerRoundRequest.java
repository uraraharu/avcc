package fr.acc.api.round;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Round à créer : l'id (UUID) est optionnel et généré s'il est absent. */
public record CreerRoundRequest(String id, @NotNull @Min(1) Integer numero) {
}
