package fr.acc.api.utilisateur;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.common.ServiceExterneIndisponibleException;
import fr.acc.api.config.AppProperties;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Appels à l'API d'administration de Keycloak ({@code /admin/realms/<realm>/users}) avec le jeton du compte de
 * service. Les erreurs de Keycloak sont traduites en erreurs de l'API ; une panne ou un refus du compte de service
 * devient une {@link ServiceExterneIndisponibleException} (502).
 */
@Component
public class KeycloakAdminClient {

    static final String REGISTRATION = "keycloak-admin";
    static final String PRINCIPAL = "acc-api";

    private static final Logger LOG = LoggerFactory.getLogger(KeycloakAdminClient.class);
    private static final ParameterizedTypeReference<Map<String, Object>> REPRESENTATION =
            new ParameterizedTypeReference<>() { };
    private static final String UTILISATEUR = "/users/{id}";

    private final OAuth2AuthorizedClientManager clientManager;
    private final OAuth2AuthorizedClientService clientsAutorises;
    private final RestClient restClient;

    public KeycloakAdminClient(OAuth2AuthorizedClientManager clientManager,
                               OAuth2AuthorizedClientService clientsAutorises,
                               RestClient.Builder builder, AppProperties properties) {
        this.clientManager = clientManager;
        this.clientsAutorises = clientsAutorises;
        AppProperties.Keycloak keycloak = properties.keycloak();
        this.restClient = builder
                .baseUrl(keycloak.url() + "/admin/realms/" + keycloak.realm())
                .requestInterceptor((requete, corps, execution) -> {
                    requete.getHeaders().setBearerAuth(jetonDuCompteDeService());
                    return execution.execute(requete, corps);
                })
                .build();
    }

    /** Représentation complète de l'utilisateur (tous les champs Keycloak, pour une mise à jour sans perte). */
    public Map<String, Object> lire(UUID id) {
        return appeler(id, "Requête refusée par le serveur d'authentification",
                () -> restClient.get().uri(UTILISATEUR, id).retrieve().body(REPRESENTATION));
    }

    public void modifier(UUID id, Map<String, Object> representation) {
        appeler(id, "Profil refusé par le serveur d'authentification", () -> restClient.put().uri(UTILISATEUR, id)
                .contentType(MediaType.APPLICATION_JSON).body(representation).retrieve().toBodilessEntity());
    }

    public void changerMotDePasse(UUID id, String motDePasse) {
        Map<String, Object> identifiant = Map.of("type", "password", "value", motDePasse, "temporary", false);
        appeler(id, "Mot de passe refusé par la politique de sécurité", () -> restClient.put()
                .uri(UTILISATEUR + "/reset-password", id)
                .contentType(MediaType.APPLICATION_JSON).body(identifiant).retrieve().toBodilessEntity());
    }

    private <T> T appeler(UUID id, String messageRefus, Supplier<T> appel) {
        try {
            return appel.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new RessourceIntrouvableException("Utilisateur", id.toString());
        } catch (HttpClientErrorException.Conflict e) {
            throw new ConflitException("Adresse e-mail déjà utilisée");
        } catch (HttpClientErrorException.BadRequest e) {
            throw new RequeteInvalideException(messageRefus);
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            // Jeton révoqué ou droits du compte de service insuffisants : un nouveau jeton sera demandé
            clientsAutorises.removeAuthorizedClient(REGISTRATION, PRINCIPAL);
            throw indisponible(e);
        } catch (RestClientException | OAuth2AuthorizationException e) {
            throw indisponible(e);
        }
    }

    private String jetonDuCompteDeService() {
        OAuth2AuthorizedClient client = clientManager.authorize(OAuth2AuthorizeRequest
                .withClientRegistrationId(REGISTRATION).principal(PRINCIPAL).build());
        if (client == null) {
            throw new IllegalStateException("Aucun jeton obtenu pour le client " + REGISTRATION);
        }
        return client.getAccessToken().getTokenValue();
    }

    private static ServiceExterneIndisponibleException indisponible(Exception e) {
        LOG.error("Échec d'un appel à l'API d'administration Keycloak", e);
        return new ServiceExterneIndisponibleException("Serveur d'authentification indisponible", e);
    }
}
