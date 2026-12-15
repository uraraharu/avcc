package fr.acc.api.utilisateur;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Informations publiques d'un utilisateur ; {@code nom} = prénom et nom Keycloak (absent s'ils sont vides). */
public record UtilisateurResponse(String id, String email, String nom) {

    /** Construit la réponse à partir d'une représentation d'utilisateur de l'API d'administration Keycloak. */
    static UtilisateurResponse de(Map<String, Object> representation) {
        String nom = Stream.of(representation.get("firstName"), representation.get("lastName"))
                .filter(String.class::isInstance).map(String.class::cast)
                .map(String::trim).filter(partie -> !partie.isEmpty())
                .collect(Collectors.joining(" "));
        return new UtilisateurResponse(
                Objects.toString(representation.get("id"), null),
                Objects.toString(representation.get("email"), null),
                nom.isEmpty() ? null : nom);
    }
}
