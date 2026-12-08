package fr.acc.api.auth;

import fr.acc.api.utilisateur.Utilisateur;
import fr.acc.api.utilisateur.UtilisateurRepository;
import fr.acc.api.utilisateur.UtilisateurService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Charge un administrateur par e-mail. Le "username" du principal est l'identifiant de l'utilisateur,
 * afin que la session reste valide même si l'e-mail est modifié.
 */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    public static final List<GrantedAuthority> ROLES_ADMIN = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));

    private final UtilisateurRepository utilisateurs;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        Utilisateur utilisateur = utilisateurs.findByEmail(UtilisateurService.normaliserEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants invalides"));
        return User.withUsername(utilisateur.getId().toString())
                .password(utilisateur.getMotDePasseHash())
                .authorities(ROLES_ADMIN)
                .build();
    }

    /** Identifiant de l'utilisateur porté par le principal de la session. */
    public static UUID idUtilisateur(String nomPrincipal) {
        return UUID.fromString(nomPrincipal);
    }
}
