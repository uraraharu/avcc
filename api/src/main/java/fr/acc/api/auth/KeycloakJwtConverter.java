package fr.acc.api.auth;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Transforme un jeton d'accès Keycloak en authentification Spring : chaque rôle de realm
 * ({@code realm_access.roles}) devient une autorité {@code ROLE_<NOM>} (ex. : {@code admin} → {@code ROLE_ADMIN}).
 * Le principal est le {@code sub} du jeton, identifiant stable de l'utilisateur dans Keycloak.
 */
public class KeycloakJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String CLAIM_REALM_ACCESS = "realm_access";
    private static final String CLAIM_ROLES = "roles";

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<GrantedAuthority> autorites = rolesDeRealm(jwt).stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(Locale.ROOT)))
                .toList();
        return new JwtAuthenticationToken(jwt, autorites, jwt.getSubject());
    }

    /** Rôles de realm portés par le jeton ; liste vide si la claim est absente ou mal formée. */
    static List<String> rolesDeRealm(Jwt jwt) {
        if (!(jwt.getClaims().get(CLAIM_REALM_ACCESS) instanceof Map<?, ?> realmAccess)
                || !(realmAccess.get(CLAIM_ROLES) instanceof Collection<?> roles)) {
            return List.of();
        }
        return roles.stream().filter(String.class::isInstance).map(String.class::cast).toList();
    }
}
