package fr.acc.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.acc.api.utilisateur.AdminInitializer;
import fr.acc.api.utilisateur.UtilisateurRepository;
import jakarta.servlet.http.Cookie;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;

class AuthIntegrationTest extends IntegrationTestBase {

    @Autowired
    private AdminInitializer adminInitializer;

    @Autowired
    private UtilisateurRepository utilisateurs;

    @Test
    @DisplayName("inscription : 201, mot de passe haché, session authentifiée")
    void inscription_creeCompteEtSession() throws Exception {
        Cookie cookie = inscrire("Nouveau@ACC.test", "motdepasse123");

        mockMvc.perform(get("/api/auth/moi").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nouveau@acc.test"))
                .andExpect(jsonPath("$.motDePasseHash").doesNotExist());
        assertThat(utilisateurs.findByEmail("nouveau@acc.test").orElseThrow().getMotDePasseHash())
                .startsWith("$2").doesNotContain("motdepasse123");
    }

    @Test
    @DisplayName("inscription : 401 si l'e-mail existe déjà, 400 si mot de passe trop court")
    void inscription_echecs() throws Exception {
        postAnonyme("/api/auth/inscription", Map.of("email", "orga@acc.test", "motDePasse", "motdepasse123"))
                .andExpect(status().isUnauthorized());
        postAnonyme("/api/auth/inscription", Map.of("email", "court@acc.test", "motDePasse", "1234567"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.motDePasse").exists());
    }

    @Test
    @DisplayName("connexion : 200 avec bons identifiants, 401 sinon")
    void connexion() throws Exception {
        Cookie cookie = mockMvc.perform(post("/api/auth/connexion").contentType("application/json")
                        .content(json(Map.of("email", "ORGA@acc.test", "motDePasse", "motdepasse123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("orga@acc.test"))
                .andReturn().getResponse().getCookie(COOKIE_SESSION);
        mockMvc.perform(get("/api/auth/moi").cookie(cookie)).andExpect(status().isOk());

        postAnonyme("/api/auth/connexion", Map.of("email", "orga@acc.test", "motDePasse", "mauvais-mdp"))
                .andExpect(status().isUnauthorized());
        postAnonyme("/api/auth/connexion", Map.of("email", "inconnu@acc.test", "motDePasse", "motdepasse123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("sans session : lecture libre, écriture et /moi refusées (401)")
    void sansSession() throws Exception {
        mockMvc.perform(get("/api/tournois")).andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/moi")).andExpect(status().isUnauthorized());
        postAnonyme("/api/jeux", Map.of("titre", "Fortnite")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentification requise"));
    }

    @Test
    @DisplayName("déconnexion : la session n'est plus authentifiée")
    void deconnexion() throws Exception {
        postSansCorps("/api/auth/deconnexion").andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/moi").cookie(session)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("administrateur initial créé une seule fois depuis les variables d'environnement")
    void adminInitial() throws Exception {
        adminInitializer.run(new DefaultApplicationArguments());
        adminInitializer.run(new DefaultApplicationArguments());

        assertThat(utilisateurs.findAll()).filteredOn(u -> u.getEmail().equals("admin@acc.test")).hasSize(1);
        postAnonyme("/api/auth/connexion", Map.of("email", "admin@acc.test", "motDePasse", "motdepasse-admin"))
                .andExpect(status().isOk());
    }
}
