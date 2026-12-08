package fr.acc.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JeuIntegrationTest extends IntegrationTestBase {

    @Test
    @DisplayName("CRUD complet d'un jeu avec ses évènements")
    void crud() throws Exception {
        String id = creerJeu("Rocket League");

        getJson("/api/jeux").andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        getJson("/api/jeux/" + id)
                .andExpect(jsonPath("$.titre").value("Rocket League"))
                .andExpect(jsonPath("$.evenements", hasSize(2)))
                .andExpect(jsonPath("$.evenements[0].id").isNotEmpty())
                .andExpect(jsonPath("$.evenements[0].points").value(3));

        patchJson("/api/jeux/" + id, Map.of("titre", "RL", "evenements", List.of(Map.of("libelle", "But", "points", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("RL"))
                .andExpect(jsonPath("$.imageUrl").value("https://img/Rocket League.png"))
                .andExpect(jsonPath("$.evenements", hasSize(1)));

        supprimer("/api/jeux/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.message").value("Jeu supprimé"));
        getJson("/api/jeux/" + id).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("validation : titre obligatoire, évènement sans libellé refusé, id d'évènement invalide")
    void validation() throws Exception {
        postJson("/api/jeux", Map.of("imageUrl", "x")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.titre").exists());
        postJson("/api/jeux", Map.of("titre", "LoL", "evenements", List.of(Map.of("points", 3))))
                .andExpect(status().isBadRequest());
        postJson("/api/jeux", Map.of("titre", "LoL",
                "evenements", List.of(Map.of("id", "pas-un-uuid", "libelle", "V", "points", 3))))
                .andExpect(status().isBadRequest());
        postJson("/api/jeux", "{pas du json").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("suppression refusée (409) si un tournoi utilise le jeu")
    void suppressionJeuUtilise() throws Exception {
        String jeuId = creerJeu("Fortnite");
        creerTournoi(jeuId, 4);
        supprimer("/api/jeux/" + jeuId).andExpect(status().isConflict());
    }
}
