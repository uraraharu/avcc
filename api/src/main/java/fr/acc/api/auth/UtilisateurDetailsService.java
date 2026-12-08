package fr.acc.api.auth;

import fr.acc.api.utilisateur.Utilisateur;
import fr.acc.api.utilisateur.UtilisateurRepository;
import fr.acc.api.utilisateur.UtilisateurService;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Charge un administrateur par e-mail. Le "username" du principal est l'identifiant de l'utilisateur,
 * afin que la session reste valide même si l'e-mail est modifié.
 */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final UtilisateurRepository utilisateurs;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Utilisateur utilisateur = utilisateurs.findByEmail(UtilisateurService.normaliserEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants invalides"));
        return versUserDetails(utilisateur);
    }

    public static UserDetails versUserDetails(Utilisateur utilisateur) {
        return User.withUsername(utilisateur.id())
                .password(utilisateur.motDePasseHash())
                .authorities(List.of(new SimpleGrantedAuthority(ROLE_ADMIN)))
                .build();
    }
}
