package fr.acc.api.common;

/** Un service dont dépend l'API (ex. : Keycloak) a échoué ou est injoignable → HTTP 502. */
public class ServiceExterneIndisponibleException extends RuntimeException {

    public ServiceExterneIndisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
