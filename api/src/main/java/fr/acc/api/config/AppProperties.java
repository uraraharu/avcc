package fr.acc.api.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Paramétrage applicatif, alimenté par les variables d'environnement (voir application.yml et .env). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(List<String> corsOrigines) {

    public AppProperties {
        corsOrigines = corsOrigines == null ? List.of() : List.copyOf(corsOrigines);
    }
}
