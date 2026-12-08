package fr.acc.api;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoundMatchIntegrationTest extends IntegrationTestBase {

    private String tournoiId;
    private String equipeA;
    private String equipeB;
    private String equipeC;

    @BeforeEach
    void preparer() throws Exception {
        tournoiId = creerTournoi(creerJeu("Rocket League"), 4);
        equipeA = creerEquipe(tournoiId, "A");
        equipeB = creerEquipe(tournoiId, "B");
        equipeC = creerEquipe(tournoiId, "C");
    }

    private String rounds() {
        return "/api/tournois/" + tournoiId + "/rounds";
    }

    @Test
    @DisplayName("création d'un lot de rounds (id fourni ou généré), liste, détail, suppression")
    void rounds_crud() throws Exception {
        String idFourni = UUID.randomUUID().toString();
        postJson(rounds(), List.of(Map.of("id", idFourni, "numero", 2), Map.of("numero", 1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rounds", hasSize(2)))
                .andExpect(jsonPath("$.rounds[0].nom").value("Round 1"))
                .andExpect(jsonPath("$.rounds[1].id").value(idFourni));

        getJson(rounds()).andExpect(jsonPath("$", hasSize(2)));
        getJson(rounds() + "/" + idFourni).andExpect(jsonPath("$.numero").value(2));

        supprimer(rounds() + "/" + idFourni).andExpect(status().isOk())
                .andExpect(jsonPath("$.rounds", hasSize(1)));
        getJson(rounds() + "/" + idFourni).andExpect(status().isNotFound());
        supprimer(rounds() + "/" + idFourni).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("rounds : numéro en double, liste vide, numéro invalide, tournoi inconnu")
    void rounds_validation() throws Exception {
        postJson(rounds(), List.of(Map.of("numero", 1))).andExpect(status().isCreated());
        postJson(rounds(), List.of(Map.of("numero", 1))).andExpect(status().isConflict());
        postJson(rounds(), List.of(Map.of("numero", 2), Map.of("numero", 2))).andExpect(status().isConflict());
        postJson(rounds(), List.of()).andExpect(status().isBadRequest());
        postJson(rounds(), List.of(Map.of("numero", 0))).andExpect(status().isBadRequest());
        String id = UUID.randomUUID().toString();
        postJson(rounds(), List.of(Map.of("id", id, "numero", 3), Map.of("id", id, "numero", 4)))
                .andExpect(status().isBadRequest());
        getJson("/api/tournois/" + INCONNU + "/rounds").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("matchs : création unitaire et en lot, liste, détail, suppression")
    void matchs_crud() throws Exception {
        String roundId = creerRound(1);

        postJson("/api/rounds/" + roundId + "/matchs", Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeB)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchIds", hasSize(1)));
        postJson("/api/rounds/" + roundId + "/matchs/lot", List.of(
                Map.of("numero", 2, "equipeIds", List.of(equipeA, equipeC)),
                Map.of("numero", 3, "equipeIds", List.of(equipeB, equipeC))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchIds", hasSize(3)));

        String matchs = "/api/tournois/" + tournoiId + "/matchs";
        getJson(matchs).andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].scores[*].equipeId", containsInAnyOrder(equipeA, equipeB)))
                .andExpect(jsonPath("$[0].scores[*].score", contains(0, 0)));
        String matchId = lire(getJson(matchs)).get(0).get("id").asText();
        getJson(matchs + "/" + matchId).andExpect(jsonPath("$.roundId").value(roundId));
        getJson(rounds()).andExpect(jsonPath("$[0].matchIds", hasSize(3)));

        supprimer("/api/rounds/" + roundId + "/matchs/" + matchId).andExpect(status().isOk())
                .andExpect(jsonPath("$.matchIds", hasSize(2)));
        getJson(matchs + "/" + matchId).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("matchs : équipes hors tournoi, en double, moins de 2, numéro déjà pris, round inconnu")
    void matchs_validation() throws Exception {
        String roundId = creerRound(1);
        String url = "/api/rounds/" + roundId + "/matchs";
        String equipeAutreTournoi = creerEquipe(creerTournoi(creerJeu("Fortnite"), 2), "X");

        postJson(url, Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeAutreTournoi)))
                .andExpect(status().isBadRequest());
        postJson(url, Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeA))).andExpect(status().isBadRequest());
        postJson(url, Map.of("numero", 1, "equipeIds", List.of(equipeA))).andExpect(status().isBadRequest());
        postJson(url, Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeB))).andExpect(status().isCreated());
        postJson(url, Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeC))).andExpect(status().isConflict());
        postJson("/api/rounds/" + INCONNU + "/matchs", Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeB)))
                .andExpect(status().isNotFound());
        getJson("/api/tournois/" + INCONNU + "/matchs").andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("saisie du score d'une équipe dans un match ; retrait de l'équipe des matchs à sa suppression")
    void scores() throws Exception {
        String roundId = creerRound(1);
        postJson("/api/rounds/" + roundId + "/matchs", Map.of("numero", 1, "equipeIds", List.of(equipeA, equipeB)));
        String matchs = "/api/tournois/" + tournoiId + "/matchs";
        String matchId = lire(getJson(matchs)).get(0).get("id").asText();
        String url = matchs + "/" + matchId + "/scores/";

        putJson(url + equipeB, Map.of("score", 3)).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Score mis à jour"));
        getJson(matchs + "/" + matchId)
                .andExpect(jsonPath("$.scores[?(@.equipeId == '" + equipeB + "')].score", contains(3)))
                .andExpect(jsonPath("$.scores[?(@.equipeId == '" + equipeA + "')].score", contains(0)));

        putJson(url + equipeC, Map.of("score", 1)).andExpect(status().isNotFound());
        putJson(url + equipeA, Map.of("score", -1)).andExpect(status().isBadRequest());
        putJson(url + equipeA, Map.of()).andExpect(status().isBadRequest());

        supprimer("/api/tournois/" + tournoiId + "/equipes/" + equipeA).andExpect(status().isOk());
        getJson(matchs + "/" + matchId).andExpect(jsonPath("$.scores[*].equipeId", contains(equipeB)));
    }

    private String creerRound(int numero) throws Exception {
        return lire(postJson(rounds(), List.of(Map.of("numero", numero))))
                .get("rounds").get(0).get("id").asText();
    }
}
