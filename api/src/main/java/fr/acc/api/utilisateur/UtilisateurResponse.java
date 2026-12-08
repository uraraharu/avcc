package fr.acc.api.utilisateur;

import java.util.UUID;

/** Informations publiques d'un utilisateur (jamais le mot de passe). */
public record UtilisateurResponse(UUID id, String email, String nom) {

    public static UtilisateurResponse de(Utilisateur utilisateur) {
        return new UtilisateurResponse(utilisateur.getId(), utilisateur.getEmail(), utilisateur.getNom());
    }
}
