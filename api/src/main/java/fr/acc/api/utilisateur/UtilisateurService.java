package fr.acc.api.utilisateur;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.RessourceIntrouvableException;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UtilisateurService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurs, PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.passwordEncoder = passwordEncoder;
    }

    public UtilisateurResponse creer(String email, String motDePasse, String nom) {
        String emailNormalise = normaliserEmail(email);
        if (utilisateurs.existsByEmail(emailNormalise)) {
            throw new ConflitException("Un compte existe déjà pour cet e-mail");
        }
        Utilisateur cree = utilisateurs.save(new Utilisateur(
                UUID.randomUUID(), emailNormalise, passwordEncoder.encode(motDePasse), videVersNull(nom)));
        return UtilisateurResponse.de(cree);
    }

    @Transactional(readOnly = true)
    public UtilisateurResponse obtenir(UUID id) {
        return UtilisateurResponse.de(trouver(id));
    }

    @Transactional(readOnly = true)
    public boolean existeParEmail(String email) {
        return utilisateurs.existsByEmail(normaliserEmail(email));
    }

    public UtilisateurResponse modifier(UUID id, ModifierUtilisateurRequest requete) {
        Utilisateur utilisateur = trouver(id);
        String email = requete.email() == null ? utilisateur.getEmail() : normaliserEmail(requete.email());
        if (!email.equals(utilisateur.getEmail()) && utilisateurs.existsByEmail(email)) {
            throw new ConflitException("Un compte existe déjà pour cet e-mail");
        }
        String nom = requete.nom() == null ? utilisateur.getNom() : videVersNull(requete.nom());
        utilisateur.modifierInfos(email, nom);
        return UtilisateurResponse.de(utilisateur);
    }

    public void modifierMotDePasse(UUID id, String motDePasse) {
        trouver(id).changerMotDePasseHash(passwordEncoder.encode(motDePasse));
    }

    public static String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Utilisateur trouver(UUID id) {
        return utilisateurs.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Utilisateur", id.toString()));
    }

    private static String videVersNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
