package fr.acc.api.common;

/** Ressource absente → HTTP 404. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String ressource, String id) {
        super(ressource + " introuvable : " + id);
    }
}
