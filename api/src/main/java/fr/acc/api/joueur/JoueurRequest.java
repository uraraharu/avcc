package fr.acc.api.joueur;

import jakarta.validation.constraints.Size;

/**
 * Création (tagname obligatoire, vérifié par le service) ou mise à jour partielle d'un joueur
 * (un champ absent n'est pas modifié).
 */
public record JoueurRequest(@Size(min = 1, max = 50) String tagname, @Size(max = 2048) String avatarUrl) {
}
