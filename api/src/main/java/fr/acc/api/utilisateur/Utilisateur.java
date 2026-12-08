package fr.acc.api.utilisateur;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/** Administrateur de l'API. Le mot de passe n'est stocké que sous forme de hash BCrypt. */
@Document("utilisateurs")
public record Utilisateur(@Id String id, @Indexed(unique = true) String email, String motDePasseHash, String nom) {

    public Utilisateur avecInfos(String nouvelEmail, String nouveauNom) {
        return new Utilisateur(id, nouvelEmail, motDePasseHash, nouveauNom);
    }

    public Utilisateur avecMotDePasseHash(String nouveauHash) {
        return new Utilisateur(id, email, nouveauHash, nom);
    }
}
