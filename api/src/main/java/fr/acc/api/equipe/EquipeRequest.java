package fr.acc.api.equipe;

import jakarta.validation.constraints.Size;

/**
 * Création (nom obligatoire, vérifié par le service) ou mise à jour partielle d'une équipe
 * (un champ absent n'est pas modifié).
 */
public record EquipeRequest(@Size(min = 1, max = 100) String nom, @Size(max = 2048) String imageUrl) {
}
