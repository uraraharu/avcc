package fr.acc.api.auth;

import fr.acc.api.utilisateur.ModifierMotDePasseRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InscriptionRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(min = ModifierMotDePasseRequest.MIN, max = ModifierMotDePasseRequest.MAX) String motDePasse,
        @Size(max = 100) String nom) {
}
