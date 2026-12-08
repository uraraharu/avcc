package fr.acc.api.jeu;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/** Évènement en entrée (id optionnel, généré s'il est absent) et en sortie de l'API. */
public record EvenementDto(UUID id, @NotBlank @Size(max = 100) String libelle, @NotNull Integer points) {

    public static EvenementDto de(Evenement evenement) {
        return new EvenementDto(evenement.getId(), evenement.getLibelle(), evenement.getPoints());
    }

    Evenement versEntite() {
        return new Evenement(id == null ? UUID.randomUUID() : id, libelle.trim(), points);
    }
}
