package fr.acc.api.utilisateur;

/** Informations publiques d'un utilisateur (jamais le mot de passe). */
public record UtilisateurResponse(String id, String email, String nom) {

    public static UtilisateurResponse de(Utilisateur utilisateur) {
        return new UtilisateurResponse(utilisateur.id(), utilisateur.email(), utilisateur.nom());
    }
}
