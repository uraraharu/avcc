package fr.acc.api.utilisateur;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** Champs modifiables d'un utilisateur ; un champ absent (null) n'est pas modifié. */
public record ModifierUtilisateurRequest(@Email @Size(max = 254) String email, @Size(max = 100) String nom) {
}
