package fr.acc.api.tournoi;

import fr.acc.api.jeu.Jeu;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Compétition autour d'un jeu. Ses équipes, rounds et matchs sont supprimés avec lui
 * (clés étrangères ON DELETE CASCADE).
 */
@Entity
@Table(name = "tournois")
public class Tournoi {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nom;

    private boolean actif;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jeu_id")
    private Jeu jeu;

    @Column(name = "nombre_equipes")
    private int nombreEquipes;

    protected Tournoi() {
        // Requis par JPA
    }

    public Tournoi(UUID id, String nom, boolean actif, LocalDate dateDebut, LocalDate dateFin, Jeu jeu,
                   int nombreEquipes) {
        this.id = id;
        this.nom = nom;
        this.actif = actif;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.jeu = jeu;
        this.nombreEquipes = nombreEquipes;
    }

    public void modifier(String nouveauNom, boolean nouvelEtat, LocalDate debut, LocalDate fin, Jeu nouveauJeu,
                         int nouveauNombreEquipes) {
        this.nom = nouveauNom;
        this.actif = nouvelEtat;
        this.dateDebut = debut;
        this.dateFin = fin;
        this.jeu = nouveauJeu;
        this.nombreEquipes = nouveauNombreEquipes;
    }

    public UUID getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public boolean isActif() {
        return actif;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public Jeu getJeu() {
        return jeu;
    }

    public int getNombreEquipes() {
        return nombreEquipes;
    }
}
