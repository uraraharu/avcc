package fr.acc.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UtilisateurIntegrationTest extends IntegrationTestBase {

    private String monId() throws Exception {
        return lire(mockMvc.perform(get("/api/auth/moi").cookie(session))).get("id").asText();
    }

    @Test
    @DisplayName("consultation d'un utilisateur : réservée aux connectés, 404 si inconnu, 400 si id mal formé")
    void obtenir() throws Exception {
        String id = monId();
        mockMvc.perform(get("/api/utilisateurs/" + id).cookie(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("orga@acc.test"));
        mockMvc.perform(get("/api/utilisateurs/" + id)).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/utilisateurs/" + INCONNU).cookie(session)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/utilisateurs/pas-un-uuid").cookie(session)).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("modification de l'e-mail et du nom ; conflit si l'e-mail est pris")
    void modifier() throws Exception {
        String id = monId();
        patchJson("/api/utilisateurs/" + id, Map.of("email", "Orga2@acc.test", "nom", "Orga"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("orga2@acc.test"))
                .andExpect(jsonPath("$.nom").value("Orga"));

        // La session reste valide après changement d'e-mail (principal = id).
        mockMvc.perform(get("/api/auth/moi").cookie(session)).andExpect(jsonPath("$.nom").value("Orga"));

        inscrire("autre@acc.test", "motdepasse123");
        patchJson("/api/utilisateurs/" + id, Map.of("email", "autre@acc.test")).andExpect(status().isConflict());
        patchJson("/api/utilisateurs/" + id, Map.of("email", "pas-un-email")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("changement de mot de passe : 8 à 48 caractères, connexion avec le nouveau")
    void modifierMotDePasse() throws Exception {
        String id = monId();
        putJson("/api/utilisateurs/" + id + "/mot-de-passe", Map.of("motDePasse", "court"))
                .andExpect(status().isBadRequest());
        putJson("/api/utilisateurs/" + id + "/mot-de-passe", Map.of("motDePasse", "x".repeat(49)))
                .andExpect(status().isBadRequest());
        putJson("/api/utilisateurs/" + id + "/mot-de-passe", Map.of("motDePasse", "nouveau-mdp-42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Mot de passe mis à jour"));

        postAnonyme("/api/auth/connexion", Map.of("email", "orga@acc.test", "motDePasse", "nouveau-mdp-42"))
                .andExpect(status().isOk());
        postAnonyme("/api/auth/connexion", Map.of("email", "orga@acc.test", "motDePasse", "motdepasse123"))
                .andExpect(status().isUnauthorized());
    }
}
