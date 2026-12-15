package fr.acc.api.utilisateur;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Nouveau mot de passe : 8 à 48 caractères (cahier des charges). */
public record ModifierMotDePasseRequest(@NotNull @Size(min = 8, max = 48) String motDePasse) {

    /** Ne jamais afficher le mot de passe dans les logs. */
    @Override
    public String toString() {
        return "ModifierMotDePasseRequest[motDePasse=***]";
    }
}
