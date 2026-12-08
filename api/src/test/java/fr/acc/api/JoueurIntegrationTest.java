package fr.acc.api;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JoueurIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("CRUD d'un joueur ; tagname unique et obligatoire")
    void crud() throws Exception {
        String id = creerJoueur("ShadowStriker");

        getJson("/api/joueurs").andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].equipeIds", empty()));
        postJson("/api/joueurs", Map.of("tagname", "ShadowStriker")).andExpect(status().isConflict());
        postJson("/api/joueurs", Map.of("avatarUrl", "x")).andExpect(status().isBadRequest());

        patchJson("/api/joueurs/" + id, Map.of("avatarUrl", "https://img/a.png"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tagname").value("ShadowStriker"))
                .andExpect(jsonPath("$.avatarUrl").value("https://img/a.png"));
        patchJson("/api/joueurs/" + id, Map.of("tagname", "Shadow")).andExpect(jsonPath("$.tagname").value("Shadow"));

        supprimer("/api/joueurs/" + id).andExpect(status().isOk());
        getJson("/api/joueurs/" + id).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("équipes d'appartenance déduites des équipes ; suppression retire le joueur des équipes")
    void equipesDAppartenance() throws Exception {
        String joueurId = creerJoueur("EpicSniper");
        String tournoiId = creerTournoi(creerJeu("LoL"), 4);
        String equipeId = creerEquipe(tournoiId, "Nova Dragons");
        postSansCorps("/api/tournois/" + tournoiId + "/equipes/" + equipeId + "/joueurs/" + joueurId)
                .andExpect(status().isOk());

        getJson("/api/joueurs/" + joueurId).andExpect(jsonPath("$.equipeIds", contains(equipeId)));
        getJson("/api/joueurs").andExpect(jsonPath("$[0].equipeIds", contains(equipeId)));

        supprimer("/api/joueurs/" + joueurId).andExpect(status().isOk());
        getJson("/api/tournois/" + tournoiId + "/equipes/" + equipeId).andExpect(jsonPath("$.joueurIds", empty()));
    }
}
