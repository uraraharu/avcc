package fr.acc.api.utilisateur;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.Ids;
import fr.acc.api.common.RessourceIntrouvableException;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurs, PasswordEncoder passwordEncoder) {
        this.utilisateurs = utilisateurs;
        this.passwordEncoder = passwordEncoder;
    }

    public Utilisateur creer(String email, String motDePasse, String nom) {
        String emailNormalise = normaliserEmail(email);
        if (utilisateurs.existsByEmail(emailNormalise)) {
            throw new ConflitException("Un compte existe déjà pour cet e-mail");
        }
        return utilisateurs.save(new Utilisateur(
                Ids.nouveau(), emailNormalise, passwordEncoder.encode(motDePasse), videVersNull(nom)));
    }

    public Utilisateur obtenir(String id) {
        return utilisateurs.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Utilisateur", id));
    }

    public boolean existeParEmail(String email) {
        return utilisateurs.existsByEmail(normaliserEmail(email));
    }

    public Utilisateur modifier(String id, ModifierUtilisateurRequest requete) {
        Utilisateur actuel = obtenir(id);
        String email = requete.email() == null ? actuel.email() : normaliserEmail(requete.email());
        if (!email.equals(actuel.email()) && utilisateurs.existsByEmail(email)) {
            throw new ConflitException("Un compte existe déjà pour cet e-mail");
        }
        String nom = requete.nom() == null ? actuel.nom() : videVersNull(requete.nom());
        return utilisateurs.save(actuel.avecInfos(email, nom));
    }

    public void modifierMotDePasse(String id, String motDePasse) {
        Utilisateur actuel = obtenir(id);
        utilisateurs.save(actuel.avecMotDePasseHash(passwordEncoder.encode(motDePasse)));
    }

    public static String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String videVersNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
