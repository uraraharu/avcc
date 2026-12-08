package fr.acc.api.equipe;

import fr.acc.api.joueur.Joueur;
import fr.acc.api.tournoi.Tournoi;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Équipe inscrite à un tournoi (n'existe pas en dehors). {@code points} est le total des points de
 * classement remportés lors du tournoi, distinct des scores de match.
 */
@Entity
@Table(name = "equipes")
public class Equipe {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournoi_id")
    private Tournoi tournoi;

    @Column(nullable = false)
    private String nom;

    @Column(name = "image_url")
    private String imageUrl;

    private int points;

    @ManyToMany
    @JoinTable(name = "equipe_joueurs",
            joinColumns = @JoinColumn(name = "equipe_id"),
            inverseJoinColumns = @JoinColumn(name = "joueur_id"))
    @OrderBy("tagname")
    private Set<Joueur> joueurs = new LinkedHashSet<>();

    protected Equipe() {
        // Requis par JPA
    }

    public Equipe(UUID id, Tournoi tournoi, String nom, String imageUrl) {
        this.id = id;
        this.tournoi = tournoi;
        this.nom = nom;
        this.imageUrl = imageUrl;
    }

    public void modifier(String nouveauNom, String nouvelleImageUrl) {
        this.nom = nouveauNom;
        this.imageUrl = nouvelleImageUrl;
    }

    public void ajouterJoueur(Joueur joueur) {
        joueurs.add(joueur);
    }

    public boolean retirerJoueur(UUID joueurId) {
        return joueurs.removeIf(j -> j.getId().equals(joueurId));
    }

    public boolean contientJoueur(UUID joueurId) {
        return joueurs.stream().anyMatch(j -> j.getId().equals(joueurId));
    }

    public UUID getId() {
        return id;
    }

    public UUID getTournoiId() {
        return tournoi.getId();
    }

    public String getNom() {
        return nom;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getPoints() {
        return points;
    }

    public List<Joueur> getJoueurs() {
        return List.copyOf(joueurs);
    }
}
