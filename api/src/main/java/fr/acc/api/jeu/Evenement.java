package fr.acc.api.jeu;

import fr.acc.api.common.Ids;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Évènement d'un jeu rapportant des points au classement (ex. : victoire → 3 pts, pentakill → 1 pt bonus).
 * Embarqué dans le document {@link Jeu}. L'id est généré s'il n'est pas fourni.
 */
public record Evenement(String id, @NotBlank @Size(max = 100) String libelle, @NotNull Integer points) {

    Evenement avecId() {
        return new Evenement(Ids.ouNouveau(id), libelle.trim(), points);
    }
}
