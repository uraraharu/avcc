package fr.acc.api.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Paramétrage applicatif, alimenté par les variables d'environnement (voir application.yml et .env). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(List<String> corsOrigines, Keycloak keycloak) {

    public AppProperties {
        corsOrigines = corsOrigines == null ? List.of() : List.copyOf(corsOrigines);
        keycloak = keycloak == null ? new Keycloak(null, null) : keycloak;
    }

    /**
     * Accès de l'API à Keycloak pour l'administration des comptes.
     *
     * @param url   URL de Keycloak vue par l'API (peut être interne au réseau Docker)
     * @param realm realm des utilisateurs
     */
    public record Keycloak(String url, String realm) {

        public Keycloak {
            url = url == null ? "http://localhost:8180" : url.replaceAll("/+$", "");
            realm = realm == null ? "acc" : realm;
        }
    }
}
