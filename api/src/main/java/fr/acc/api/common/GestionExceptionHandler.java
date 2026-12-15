package fr.acc.api.common;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Traduit les exceptions en réponses JSON homogènes, sans jamais exposer de détail interne. */
@RestControllerAdvice
public class GestionExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GestionExceptionHandler.class);

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ApiError> introuvable(RessourceIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> routeInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "Ressource introuvable");
    }

    @ExceptionHandler(RequeteInvalideException.class)
    public ResponseEntity<ApiError> requeteInvalide(RequeteInvalideException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ConflitException.class)
    public ResponseEntity<ApiError> conflit(ConflitException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Action réservée au propriétaire du compte ou à un administrateur. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> accesRefuse(AccessDeniedException e) {
        return reponse(HttpStatus.FORBIDDEN, "Accès refusé");
    }

    @ExceptionHandler(ServiceExterneIndisponibleException.class)
    public ResponseEntity<ApiError> serviceExterne(ServiceExterneIndisponibleException e) {
        return reponse(HttpStatus.BAD_GATEWAY, e.getMessage());
    }

    /** Contrainte SQL violée (unicité, clé étrangère...), ex. : deux requêtes simultanées avec le même e-mail. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> integrite(DataIntegrityViolationException e) {
        return reponse(HttpStatus.CONFLICT, "Opération incompatible avec les données existantes");
    }

    /** Paramètre d'URL mal formé (ex. : identifiant qui n'est pas un UUID). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> parametreInvalide(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + e.getName());
    }

    /** Validation des corps de type tableau JSON (rounds, matchs en lot). */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> validationMethode(HandlerMethodValidationException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> corpsIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requête invalide ou mal formé");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> methodeNonSupportee(HttpRequestMethodNotSupportedException e) {
        return reponse(HttpStatus.METHOD_NOT_ALLOWED, "Méthode non supportée");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(err -> champs.putIfAbsent(err.getField(), err.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(ApiError.of(HttpStatus.BAD_REQUEST, "Données invalides", champs));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> inattendue(Exception e) {
        LOG.error("Erreur inattendue", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne");
    }

    private static ResponseEntity<ApiError> reponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ApiError.of(status, message));
    }
}
