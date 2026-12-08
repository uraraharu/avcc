package fr.acc.api.auth;

import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;

/** Utilisateur connecté, tel que décrit par son jeton Keycloak ({@code id} = {@code sub}). */
public record UtilisateurCourantResponse(String id, String email, String nom, List<String> roles) {

    public UtilisateurCourantResponse {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }

    public static UtilisateurCourantResponse de(Jwt jwt) {
        String nom = jwt.getClaimAsString("name");
        return new UtilisateurCourantResponse(
                jwt.getSubject(),
                jwt.getClaimAsString("email"),
                nom != null ? nom : jwt.getClaimAsString("preferred_username"),
                KeycloakJwtConverter.rolesDeRealm(jwt));
    }
}
