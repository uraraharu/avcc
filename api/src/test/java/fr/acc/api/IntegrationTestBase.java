package fr.acc.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import java.util.List;
import java.util.Map;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Base des tests d'intégration : contexte complet, MongoDB embarqué, session réelle par cookie. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class IntegrationTestBase {

    protected static final String COOKIE_SESSION = "ACC_SESSION";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected MongoTemplate mongoTemplate;

    /** Cookie de session d'un administrateur connecté, recréé avant chaque test. */
    protected Cookie session;

    @BeforeEach
    void viderBaseEtConnecter() throws Exception {
        mongoTemplate.getCollectionNames()
                .forEach(nom -> mongoTemplate.getCollection(nom).deleteMany(new Document()));
        session = inscrire("orga@acc.test", "motdepasse123");
    }

    protected Cookie inscrire(String email, String motDePasse) throws Exception {
        return mockMvc.perform(post("/api/auth/inscription").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", motDePasse))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getCookie(COOKIE_SESSION);
    }

    // --- Requêtes authentifiées / anonymes -------------------------------------------------------

    protected ResultActions getJson(String url) throws Exception {
        return mockMvc.perform(get(url));
    }

    protected ResultActions postJson(String url, Object corps) throws Exception {
        return mockMvc.perform(avecSession(post(url)).contentType(MediaType.APPLICATION_JSON).content(json(corps)));
    }

    protected ResultActions postSansCorps(String url) throws Exception {
        return mockMvc.perform(avecSession(post(url)));
    }

    protected ResultActions patchJson(String url, Object corps) throws Exception {
        return mockMvc.perform(avecSession(patch(url)).contentType(MediaType.APPLICATION_JSON).content(json(corps)));
    }

    protected ResultActions putJson(String url, Object corps) throws Exception {
        return mockMvc.perform(avecSession(put(url)).contentType(MediaType.APPLICATION_JSON).content(json(corps)));
    }

    protected ResultActions supprimer(String url) throws Exception {
        return mockMvc.perform(avecSession(delete(url)));
    }

    protected ResultActions postAnonyme(String url, Object corps) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json(corps)));
    }

    // --- Jeu de données ---------------------------------------------------------------------------

    protected String creerJeu(String titre) throws Exception {
        return id(postJson("/api/jeux", Map.of(
                "titre", titre,
                "imageUrl", "https://img/" + titre + ".png",
                "evenements", List.of(
                        Map.of("libelle", "Victoire", "points", 3),
                        Map.of("libelle", "Pentakill", "points", 1))))
                .andExpect(status().isCreated()));
    }

    protected String creerTournoi(String jeuId, int nombreEquipes) throws Exception {
        return id(postJson("/api/tournois", Map.of(
                "nom", "Tournoi test",
                "jeuId", jeuId,
                "nombreEquipes", nombreEquipes,
                "dateDebut", "01/04/2026",
                "dateFin", "07/04/2026"))
                .andExpect(status().isCreated()));
    }

    protected String creerEquipe(String tournoiId, String nom) throws Exception {
        return id(postJson("/api/tournois/" + tournoiId + "/equipes", Map.of("nom", nom, "imageUrl", "https://img/e"))
                .andExpect(status().isCreated()));
    }

    protected String creerJoueur(String tagname) throws Exception {
        return id(postJson("/api/joueurs", Map.of("tagname", tagname)).andExpect(status().isCreated()));
    }

    protected JsonNode lire(ResultActions resultat) throws Exception {
        return objectMapper.readTree(resultat.andReturn().getResponse().getContentAsString());
    }

    protected String id(ResultActions resultat) throws Exception {
        return lire(resultat).get("id").asText();
    }

    protected String json(Object corps) throws Exception {
        return objectMapper.writeValueAsString(corps);
    }

    private MockHttpServletRequestBuilder avecSession(MockHttpServletRequestBuilder requete) {
        return session == null ? requete : requete.cookie(session);
    }
}
