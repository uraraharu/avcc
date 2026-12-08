package fr.acc.api.utilisateur;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Administrateur de l'API. Le mot de passe n'est stocké que sous forme de hash BCrypt. */
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "mot_de_passe_hash", nullable = false)
    private String motDePasseHash;

    private String nom;

    protected Utilisateur() {
        // Requis par JPA
    }

    public Utilisateur(UUID id, String email, String motDePasseHash, String nom) {
        this.id = id;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.nom = nom;
    }

    public void modifierInfos(String nouvelEmail, String nouveauNom) {
        this.email = nouvelEmail;
        this.nom = nouveauNom;
    }

    public void changerMotDePasseHash(String nouveauHash) {
        this.motDePasseHash = nouveauHash;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public String getNom() {
        return nom;
    }
}
