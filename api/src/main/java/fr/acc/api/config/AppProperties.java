package fr.acc.api.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Paramétrage applicatif, alimenté par les variables d'environnement (voir application.yml et .env). */
@ConfigurationProperties(prefix = "app")
public record AppProperties(boolean inscriptionsOuvertes, List<String> corsOrigines, Admin admin) {

    public AppProperties {
        corsOrigines = corsOrigines == null ? List.of() : List.copyOf(corsOrigines);
        admin = admin == null ? new Admin(null, null) : admin;
    }

    public record Admin(String email, String motDePasse) {

        public boolean estConfigure() {
            return email != null && !email.isBlank() && motDePasse != null && !motDePasse.isBlank();
        }
    }
}
