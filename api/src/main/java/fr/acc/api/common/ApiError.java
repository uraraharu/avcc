package fr.acc.api.common;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;

/** Format homogène des erreurs renvoyées par l'API. */
public record ApiError(Instant timestamp, int status, String error, String message, Map<String, String> champs) {

    public static ApiError of(HttpStatus status, String message) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, null);
    }

    public static ApiError of(HttpStatus status, String message, Map<String, String> champs) {
        return new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, Map.copyOf(champs));
    }
}
