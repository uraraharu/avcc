package fr.acc.api.joueur;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/**
 * Joueur conservé en base indépendamment des tournois, pour pouvoir être inscrit dans d'autres équipes.
 * Ses équipes d'appartenance sont portées par la table de liaison {@code equipe_joueurs}.
 */
@Entity
@Table(name = "joueurs")
public class Joueur {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String tagname;

    @Column(name = "avatar_url")
    private String avatarUrl;

    protected Joueur() {
        // Requis par JPA
    }

    public Joueur(UUID id, String tagname, String avatarUrl) {
        this.id = id;
        this.tagname = tagname;
        this.avatarUrl = avatarUrl;
    }

    public void modifier(String nouveauTagname, String nouvelAvatarUrl) {
        this.tagname = nouveauTagname;
        this.avatarUrl = nouvelAvatarUrl;
    }

    public UUID getId() {
        return id;
    }

    public String getTagname() {
        return tagname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}
