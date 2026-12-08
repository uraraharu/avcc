package fr.acc.api;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EquipeIntegrationTest extends IntegrationTestBase {

    private String tournoiId;
    private String url;

    @BeforeEach
    void creerTournoi() throws Exception {
        tournoiId = creerTournoi(creerJeu("LoL"), 2);
        url = "/api/tournois/" + tournoiId + "/equipes";
    }

    @Test
    @DisplayName("CRUD d'une équipe dans un tournoi")
    void crud() throws Exception {
        String id = creerEquipe(tournoiId, "MGT E-SPORT");

        getJson(url).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].points").value(0));
        patchJson(url + "/" + id, Map.of("nom", "SAMERS E-SPORT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("SAMERS E-SPORT"))
                .andExpect(jsonPath("$.imageUrl").value("https://img/e"));
        supprimer(url + "/" + id).andExpect(status().isOk());
        getJson(url + "/" + id).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("règles : nom obligatoire et unique, capacité du tournoi, tournoi inconnu")
    void regles() throws Exception {
        String a = creerEquipe(tournoiId, "A");
        postJson(url, Map.of("imageUrl", "x")).andExpect(status().isBadRequest());
        postJson(url, Map.of("nom", "A")).andExpect(status().isConflict());
        creerEquipe(tournoiId, "B");
        patchJson(url + "/" + a, Map.of("nom", "B")).andExpect(status().isConflict());
        postJson(url, Map.of("nom", "C")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Le tournoi est complet (2 équipes)"));
        getJson("/api/tournois/" + INCONNU + "/equipes").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("ajout / retrait de joueurs ; un joueur ne peut être dans deux équipes du même tournoi")
    void joueurs() throws Exception {
        String a = creerEquipe(tournoiId, "A");
        String b = creerEquipe(tournoiId, "B");
        String joueur = creerJoueur("ShadowFury");

        postSansCorps(url + "/" + a + "/joueurs/" + joueur).andExpect(status().isOk())
                .andExpect(jsonPath("$.joueurs[*].id", contains(joueur)));
        postSansCorps(url + "/" + a + "/joueurs/" + joueur).andExpect(jsonPath("$.joueurs", hasSize(1)));
        postSansCorps(url + "/" + b + "/joueurs/" + joueur).andExpect(status().isConflict());
        postSansCorps(url + "/" + a + "/joueurs/" + INCONNU).andExpect(status().isNotFound());

        supprimer(url + "/" + a + "/joueurs/" + joueur).andExpect(status().isOk())
                .andExpect(jsonPath("$.joueurs", empty()));
        supprimer(url + "/" + a + "/joueurs/" + joueur).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("attribution des points d'un évènement du jeu au classement de l'équipe")
    void attribuerEvenement() throws Exception {
        String equipe = creerEquipe(tournoiId, "A");
        JsonNode jeu = lire(getJson("/api/tournois/" + tournoiId)).get("jeu");
        String victoire = jeu.get("evenements").get(0).get("id").asText();
        String pentakill = jeu.get("evenements").get(1).get("id").asText();

        postSansCorps(url + "/" + equipe + "/evenements/" + victoire).andExpect(jsonPath("$.points").value(3));
        postSansCorps(url + "/" + equipe + "/evenements/" + pentakill).andExpect(jsonPath("$.points").value(4));
        postSansCorps(url + "/" + equipe + "/evenements/" + INCONNU).andExpect(status().isNotFound());
    }
}
