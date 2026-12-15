package fr.acc.api.utilisateur;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Mise à jour partielle du profil : un champ absent n'est pas modifié. */
public record ModifierUtilisateurRequest(
        @Email @Size(max = 254) String email,
        @Size(max = 100) @Pattern(regexp = "(?s).*\\S.*", message = "ne doit pas être vide") String nom) {
}
