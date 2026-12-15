package fr.acc.api.utilisateur;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

/**
 * Jeton du compte de service {@code acc-api-admin} (flux client_credentials), obtenu auprès de Keycloak et
 * conservé en mémoire jusqu'à son expiration. Le client est déclaré dans {@code spring.security.oauth2.client}.
 */
@Configuration
public class KeycloakAdminConfig {

    @Bean
    public OAuth2AuthorizedClientManager keycloakAdminClientManager(ClientRegistrationRepository registrations,
                                                                    OAuth2AuthorizedClientService clients) {
        var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, clients);
        manager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder()
                .clientCredentials().build());
        return manager;
    }
}
