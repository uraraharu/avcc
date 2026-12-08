package fr.acc.api.common;

/** Données incohérentes fournies par le client → HTTP 400. */
public class RequeteInvalideException extends RuntimeException {

    public RequeteInvalideException(String message) {
        super(message);
    }
}
