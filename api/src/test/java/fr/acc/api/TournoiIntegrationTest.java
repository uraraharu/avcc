package fr.acc.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.acc.api.equipe.EquipeRepository;
import fr.acc.api.match.MatchRepository;
import fr.acc.api.round.RoundRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TournoiIntegrationTest extends IntegrationTestBase {

    @Autowired
    private EquipeRepository equipes;

    @Autowired
    private RoundRepository rounds;

    @Autowired
    private MatchRepository matchs;

    @Test
    @DisplayName("création, liste, détail (dates DD/MM/YYYY, jeu, rounds)")
    void creerListerObtenir() throws Exception {
        String jeuId = creerJeu("League of Legends");
        String id = creerTournoi(jeuId, 8);

        getJson("/api/tournois").andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Tournoi test"))
                .andExpect(jsonPath("$[0].jeu.titre").value("League of Legends"))
                .andExpect(jsonPath("$[0].actif").value(true));
        getJson("/api/tournois/" + id)
                .andExpect(jsonPath("$.dateDebut").value("01/04/2026"))
                .andExpect(jsonPath("$.dateFin").value("07/04/2026"))
                .andExpect(jsonPath("$.nombreEquipes").value(8))
                .andExpect(jsonPath("$.rounds", hasSize(0)));
    }

    @Test
    @DisplayName("validation à la création : au moins 2 équipes, jeu existant, dates cohérentes")
    void validationCreation() throws Exception {
        String jeuId = creerJeu("LoL");
        Map<String, Object> base = new HashMap<>(Map.of("nom", "T", "jeuId", jeuId, "nombreEquipes", 2));

        postJson("/api/tournois", avec(base, "nombreEquipes", 1)).andExpect(status().isBadRequest());
        postJson("/api/tournois", avec(base, "jeuId", INCONNU)).andExpect(status().isNotFound());
        postJson("/api/tournois", avec(base, "jeuId", "pas-un-uuid")).andExpect(status().isBadRequest());
        postJson("/api/tournois", avec(base, "dateDebut", "2026-04-01")).andExpect(status().isBadRequest());
        Map<String, Object> datesInversees = avec(base, "dateDebut", "10/04/2026");
        datesInversees.put("dateFin", "01/04/2026");
        postJson("/api/tournois", datesInversees).andExpect(status().isBadRequest());
        postJson("/api/tournois", base).andExpect(status().isCreated())
                .andExpect(jsonPath("$.dateDebut").doesNotExist());
    }

    @Test
    @DisplayName("modification du nom, du jeu et du statut")
    void modifier() throws Exception {
        String id = creerTournoi(creerJeu("LoL"), 4);
        String autreJeu = creerJeu("Fortnite");

        patchJson("/api/tournois/" + id, Map.of("nom", "Finale", "jeuId", autreJeu, "actif", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Finale"))
                .andExpect(jsonPath("$.jeu.titre").value("Fortnite"))
                .andExpect(jsonPath("$.actif").value(false))
                .andExpect(jsonPath("$.dateDebut").value("01/04/2026"));

        creerEquipe(id, "A");
        creerEquipe(id, "B");
        creerEquipe(id, "C");
        patchJson("/api/tournois/" + id, Map.of("nombreEquipes", 2)).andExpect(status().isBadRequest());
        patchJson("/api/tournois/" + id, Map.of("jeuId", INCONNU)).andExpect(status().isNotFound());
        patchJson("/api/tournois/" + INCONNU, Map.of("nom", "X")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("suppression en cascade des équipes, rounds et matchs")
    void supprimerCascade() throws Exception {
        String id = creerTournoi(creerJeu("LoL"), 4);
        String a = creerEquipe(id, "A");
        String b = creerEquipe(id, "B");
        postJson("/api/tournois/" + id + "/rounds", List.of(Map.of("numero", 1))).andExpect(status().isCreated());
        String roundId = rounds.findByTournoi_IdOrderByNumeroAsc(UUID.fromString(id)).get(0).getId().toString();
        postJson("/api/rounds/" + roundId + "/matchs", Map.of("numero", 1, "equipeIds", List.of(a, b)))
                .andExpect(status().isCreated());

        supprimer("/api/tournois/" + id).andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Tournoi supprimé"));

        getJson("/api/tournois/" + id).andExpect(status().isNotFound());
        UUID tournoiId = UUID.fromString(id);
        assertThat(equipes.countByTournoi_Id(tournoiId)).isZero();
        assertThat(rounds.findByTournoi_IdOrderByNumeroAsc(tournoiId)).isEmpty();
        assertThat(matchs.findByRound_Tournoi_IdOrderByRound_NumeroAscNumeroAsc(tournoiId)).isEmpty();
        assertThat(jdbcTemplate.queryForObject("select count(*) from scores", Integer.class)).isZero();
    }

    private static Map<String, Object> avec(Map<String, Object> base, String cle, Object valeur) {
        Map<String, Object> copie = new HashMap<>(base);
        copie.put(cle, valeur);
        return copie;
    }
}
