package fr.acc.api.common;

import java.util.UUID;

/** Génération et validation des identifiants (UUID) de l'API. */
public final class Ids {

    private Ids() {
    }

    public static String nouveau() {
        return UUID.randomUUID().toString();
    }

    /** Retourne l'identifiant fourni par le client s'il est un UUID valide, sinon en génère un. */
    public static String ouNouveau(String candidat) {
        if (candidat == null || candidat.isBlank()) {
            return nouveau();
        }
        try {
            return UUID.fromString(candidat).toString();
        } catch (IllegalArgumentException e) {
            throw new RequeteInvalideException("Identifiant invalide (UUID attendu) : " + candidat);
        }
    }
}
