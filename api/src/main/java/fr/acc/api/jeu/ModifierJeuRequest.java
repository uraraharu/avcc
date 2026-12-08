package fr.acc.api.jeu;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Mise à jour partielle : un champ absent (null) n'est pas modifié ; la liste d'évènements est remplacée. */
public record ModifierJeuRequest(
        @Size(min = 1, max = 100) String titre,
        @Size(max = 2048) String imageUrl,
        List<@Valid EvenementDto> evenements) {
}
