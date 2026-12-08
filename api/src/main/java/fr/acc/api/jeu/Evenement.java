package fr.acc.api.jeu;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

/** Évènement d'un jeu rapportant des points au classement (ex. : victoire → 3 pts, pentakill → 1 pt bonus). */
@Entity
@Table(name = "evenements")
public class Evenement {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String libelle;

    private int points;

    protected Evenement() {
        // Requis par JPA
    }

    public Evenement(UUID id, String libelle, int points) {
        this.id = id;
        this.libelle = libelle;
        this.points = points;
    }

    void modifier(String nouveauLibelle, int nouveauxPoints) {
        this.libelle = nouveauLibelle;
        this.points = nouveauxPoints;
    }

    public UUID getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public int getPoints() {
        return points;
    }
}
