package fr.acc.api;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Sécurité : jetons Keycloak vérifiés par l'API (décodeur simulé, conversion des rôles réelle). */
class AuthIntegrationTest extends IntegrationTestBase {

    @MockitoBean
    private JwtDecoder jwtDecoder;

    private static Jwt jeton(Map<String, Object> claims) {
        return Jwt.withTokenValue("jeton").header("alg", "RS256").subject("kc-123")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300))
                .claims(c -> c.putAll(claims)).build();
    }

    private void decoderRenvoie(Map<String, Object> claims) {
        given(jwtDecoder.decode(anyString())).willReturn(jeton(claims));
    }

    @Test
    @DisplayName("jeton Bearer avec le rôle de realm admin : écriture autorisée")
    void jetonAdmin_ecritureAutorisee() throws Exception {
        decoderRenvoie(Map.of("realm_access", Map.of("roles", List.of("offline_access", "admin"))));

        mockMvc.perform(post("/api/jeux").header(HttpHeaders.AUTHORIZATION, "Bearer jeton")
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("titre", "Fortnite"))))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("jeton Bearer sans rôle admin : 403 en écriture, lecture et /moi autorisées")
    void jetonSansRoleAdmin_ecritureRefusee() throws Exception {
        decoderRenvoie(Map.of("realm_access", "mal formé", "email", "joueur@acc.test"));

        mockMvc.perform(post("/api/jeux").header(HttpHeaders.AUTHORIZATION, "Bearer jeton")
                        .contentType(MediaType.APPLICATION_JSON).content(json(Map.of("titre", "Fortnite"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Accès refusé"));
        mockMvc.perform(get("/api/auth/moi").header(HttpHeaders.AUTHORIZATION, "Bearer jeton"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("kc-123"))
                .andExpect(jsonPath("$.roles").isEmpty());
    }

    @Test
    @DisplayName("jeton invalide (signature, émetteur, audience, expiration) : 401 JSON")
    void jetonInvalide_401() throws Exception {
        given(jwtDecoder.decode(anyString())).willThrow(new BadJwtException("audience invalide"));

        mockMvc.perform(get("/api/auth/moi").header(HttpHeaders.AUTHORIZATION, "Bearer faux"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(jsonPath("$.message").value("Authentification requise"));
    }

    @Test
    @DisplayName("sans jeton : lecture libre, écriture et /moi refusées (401)")
    void sansJeton() throws Exception {
        mockMvc.perform(get("/api/tournois")).andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/moi")).andExpect(status().isUnauthorized());
        postAnonyme("/api/jeux", Map.of("titre", "Fortnite")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentification requise"));
    }

    @Test
    @DisplayName("/moi : identité et rôles lus dans le jeton, nom de repli = preferred_username")
    void moi() throws Exception {
        mockMvc.perform(get("/api/auth/moi").with(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("orga-id"))
                .andExpect(jsonPath("$.email").value("orga@acc.test"))
                .andExpect(jsonPath("$.roles[0]").value("admin"));

        mockMvc.perform(get("/api/auth/moi").with(jwt().jwt(j -> j.subject("x")
                        .claim("preferred_username", "pseudo"))))
                .andExpect(jsonPath("$.nom").value("pseudo"));
        mockMvc.perform(get("/api/auth/moi").with(jwt().jwt(j -> j.subject("x")
                        .claim("name", "Jean Dupont").claim("preferred_username", "pseudo"))))
                .andExpect(jsonPath("$.nom").value("Jean Dupont"));
    }
}
