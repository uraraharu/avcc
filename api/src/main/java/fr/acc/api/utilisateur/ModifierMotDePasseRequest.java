package fr.acc.api.utilisateur;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Nouveau mot de passe : entre 8 et 48 caractères (cahier des charges). */
public record ModifierMotDePasseRequest(
        @NotBlank @Size(min = MIN, max = MAX) String motDePasse) {

    public static final int MIN = 8;
    public static final int MAX = 48;
}
