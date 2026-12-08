package fr.acc.api.utilisateur;

import fr.acc.api.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Crée le premier administrateur au démarrage à partir de ADMIN_EMAIL / ADMIN_MOT_DE_PASSE,
 * s'il n'existe pas déjà. Aucun mot de passe ni hash n'est ainsi committé.
 */
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdminInitializer.class);

    private final AppProperties properties;
    private final UtilisateurService utilisateurService;

    public AdminInitializer(AppProperties properties, UtilisateurService utilisateurService) {
        this.properties = properties;
        this.utilisateurService = utilisateurService;
    }

    @Override
    public void run(ApplicationArguments args) {
        AppProperties.Admin admin = properties.admin();
        if (!admin.estConfigure()) {
            return;
        }
        if (utilisateurService.existeParEmail(admin.email())) {
            LOG.info("Administrateur initial déjà présent");
            return;
        }
        utilisateurService.creer(admin.email(), admin.motDePasse(), "Administrateur");
        LOG.info("Administrateur initial créé");
    }
}
