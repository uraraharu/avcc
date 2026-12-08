package fr.acc.api.common;

/** Opération incompatible avec l'état actuel des données → HTTP 409. */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
