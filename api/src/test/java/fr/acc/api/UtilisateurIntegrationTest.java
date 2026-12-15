package fr.acc.api;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.putRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Gestion des utilisateurs : l'API relaie l'API d'administration de Keycloak (simulée par WireMock). */
class UtilisateurIntegrationTest extends IntegrationTestBase {

    /** Démarré avant le contexte Spring, qui lit son URL au démarrage. */
    private static final WireMockServer KEYCLOAK = new WireMockServer(wireMockConfig().dynamicPort());

    static {
        KEYCLOAK.start();
    }

    private static final String ID = UUID.randomUUID().toString();
    private static final String URL_TOKEN = "/realms/acc/protocol/openid-connect/token";
    private static final String URL_UTILISATEUR = "/admin/realms/acc/users/" + ID;
    private static final String UTILISATEUR_KEYCLOAK = """
            { "id": "%s", "username": "jean@acc.test", "email": "jean@acc.test",
              "firstName": "Jean", "lastName": "Dupont", "enabled": true }""".formatted(ID);

    @DynamicPropertySource
    static void keycloak(DynamicPropertyRegistry registry) {
        registry.add("app.keycloak.url", KEYCLOAK::baseUrl);
    }

    @Autowired
    private OAuth2AuthorizedClientService clientsAutorises;

    @AfterAll
    static void arreterKeycloak() {
        KEYCLOAK.stop();
    }

    @BeforeEach
    void simulerKeycloak() {
        KEYCLOAK.resetAll();
        clientsAutorises.removeAuthorizedClient("keycloak-admin", "acc-api");
        KEYCLOAK.stubFor(post(URL_TOKEN).willReturn(okJson(
                "{\"access_token\":\"jeton-admin\",\"token_type\":\"Bearer\",\"expires_in\":300}")));
        KEYCLOAK.stubFor(get(URL_UTILISATEUR).willReturn(okJson(UTILISATEUR_KEYCLOAK)));
        KEYCLOAK.stubFor(put(URL_UTILISATEUR).willReturn(aResponse().withStatus(204)));
        KEYCLOAK.stubFor(put(URL_UTILISATEUR + "/reset-password").willReturn(aResponse().withStatus(204)));
    }

    /** Jeton d'un utilisateur sans rôle admin. */
    private static RequestPostProcessor jetonDe(String sub) {
        return jwt().jwt(j -> j.subject(sub));
    }

    private ResultActions patchAvec(RequestPostProcessor jeton, String url, Object corps) throws Exception {
        return mockMvc.perform(patch(url).with(jeton).contentType(MediaType.APPLICATION_JSON).content(json(corps)));
    }

    private ResultActions putAvec(RequestPostProcessor jeton, String url, Object corps) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.put(url).with(jeton)
                .contentType(MediaType.APPLICATION_JSON).content(json(corps)));
    }

    @Test
    @DisplayName("lire un utilisateur : id, e-mail et nom ; jeton du compte de service réutilisé")
    void lire() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(jetonDe("autre")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.email").value("jean@acc.test"))
                .andExpect(jsonPath("$.nom").value("Jean Dupont"));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(session))
                .andExpect(status().isOk());

        KEYCLOAK.verify(2, getRequestedFor(urlEqualTo(URL_UTILISATEUR))
                .withHeader("Authorization", equalTo("Bearer jeton-admin")));
        KEYCLOAK.verify(1, postRequestedFor(urlEqualTo(URL_TOKEN)));
    }

    @Test
    @DisplayName("lire : 401 sans jeton, 404 si inconnu de Keycloak, 400 si identifiant mal formé")
    void lireErreurs() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID)).andExpect(status().isUnauthorized());

        KEYCLOAK.stubFor(get(URL_UTILISATEUR).willReturn(aResponse().withStatus(404)));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Utilisateur introuvable : " + ID));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/pas-un-uuid").with(session))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("modifier son propre profil : e-mail et nom envoyés à Keycloak, autres champs conservés")
    void modifierSoiMeme() throws Exception {
        patchAvec(jetonDe(ID), "/api/utilisateurs/" + ID, Map.of("email", "neuf@acc.test", "nom", "Jean D."))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ID))
                .andExpect(jsonPath("$.email").value("neuf@acc.test"))
                .andExpect(jsonPath("$.nom").value("Jean D."));

        KEYCLOAK.verify(putRequestedFor(urlEqualTo(URL_UTILISATEUR)).withRequestBody(equalToJson("""
                { "id": "%s", "username": "jean@acc.test", "email": "neuf@acc.test",
                  "firstName": "Jean D.", "lastName": "", "enabled": true }""".formatted(ID))));
    }

    @Test
    @DisplayName("modifier : un admin peut modifier un autre compte ; corps vide = aucune modification")
    void modifierParAdmin() throws Exception {
        patchJson("/api/utilisateurs/" + ID, Map.of("email", "neuf@acc.test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Jean Dupont"));

        patchJson("/api/utilisateurs/" + ID, Map.of()).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("jean@acc.test"));
        KEYCLOAK.verify(1, putRequestedFor(urlEqualTo(URL_UTILISATEUR)));
    }

    @Test
    @DisplayName("modifier : 403 sur le compte d'un autre sans rôle admin, 400 si données invalides, 409 si e-mail pris")
    void modifierErreurs() throws Exception {
        patchAvec(jetonDe("autre"), "/api/utilisateurs/" + ID, Map.of("nom", "Pirate"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Accès refusé"));

        patchJson("/api/utilisateurs/" + ID, Map.of("email", "pas-un-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.email").exists());
        patchJson("/api/utilisateurs/" + ID, Map.of("nom", "   ")).andExpect(status().isBadRequest());
        KEYCLOAK.verify(0, putRequestedFor(urlEqualTo(URL_UTILISATEUR)));

        KEYCLOAK.stubFor(put(URL_UTILISATEUR).willReturn(aResponse().withStatus(409)));
        patchJson("/api/utilisateurs/" + ID, Map.of("email", "pris@acc.test"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Adresse e-mail déjà utilisée"));
    }

    @Test
    @DisplayName("changer son mot de passe : envoyé à Keycloak comme mot de passe définitif")
    void changerMotDePasse() throws Exception {
        putAvec(jetonDe(ID), "/api/utilisateurs/" + ID + "/mot-de-passe", Map.of("motDePasse", "nouveau-mdp-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Mot de passe modifié"));

        KEYCLOAK.verify(putRequestedFor(urlEqualTo(URL_UTILISATEUR + "/reset-password")).withRequestBody(equalToJson(
                "{ \"type\": \"password\", \"value\": \"nouveau-mdp-123\", \"temporary\": false }")));
    }

    @Test
    @DisplayName("mot de passe : 8 à 48 caractères, 403 pour le compte d'un autre, 400 si refusé par Keycloak")
    void changerMotDePasseErreurs() throws Exception {
        String url = "/api/utilisateurs/" + ID + "/mot-de-passe";
        putJson(url, Map.of("motDePasse", "a".repeat(7))).andExpect(status().isBadRequest());
        putJson(url, Map.of("motDePasse", "a".repeat(49))).andExpect(status().isBadRequest());
        putJson(url, Map.of()).andExpect(status().isBadRequest());
        putAvec(jetonDe("autre"), url, Map.of("motDePasse", "a".repeat(8))).andExpect(status().isForbidden());
        KEYCLOAK.verify(0, putRequestedFor(urlEqualTo(URL_UTILISATEUR + "/reset-password")));

        putJson(url, Map.of("motDePasse", "a".repeat(48))).andExpect(status().isOk());

        KEYCLOAK.stubFor(put(URL_UTILISATEUR + "/reset-password").willReturn(aResponse().withStatus(400)));
        putJson(url, Map.of("motDePasse", "motdepasse")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mot de passe refusé par la politique de sécurité"));
    }

    @Test
    @DisplayName("Keycloak en erreur ou compte de service refusé : 502, puis nouveau jeton demandé")
    void keycloakIndisponible() throws Exception {
        KEYCLOAK.stubFor(get(URL_UTILISATEUR).willReturn(aResponse().withStatus(500)));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(session))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Serveur d'authentification indisponible"));

        KEYCLOAK.stubFor(get(URL_UTILISATEUR).willReturn(aResponse().withStatus(401)));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(session))
                .andExpect(status().isBadGateway());
        KEYCLOAK.stubFor(get(URL_UTILISATEUR).willReturn(okJson(UTILISATEUR_KEYCLOAK)));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(session))
                .andExpect(status().isOk());
        KEYCLOAK.verify(2, postRequestedFor(urlEqualTo(URL_TOKEN)));

        clientsAutorises.removeAuthorizedClient("keycloak-admin", "acc-api");
        KEYCLOAK.stubFor(post(URL_TOKEN).willReturn(aResponse().withStatus(401)
                .withHeader("Content-Type", "application/json").withBody("{\"error\":\"unauthorized_client\"}")));
        mockMvc.perform(MockMvcRequestBuilders.get("/api/utilisateurs/" + ID).with(session))
                .andExpect(status().isBadGateway());
    }
}
