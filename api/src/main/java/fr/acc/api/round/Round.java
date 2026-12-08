package fr.acc.api.round;

import fr.acc.api.match.Match;
import fr.acc.api.tournoi.Tournoi;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Tour de jeu d'un tournoi ; le numéro est unique au sein du tournoi. Ses matchs sont supprimés avec lui. */
@Entity
@Table(name = "rounds")
public class Round {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tournoi_id")
    private Tournoi tournoi;

    private int numero;

    @OneToMany(mappedBy = "round")
    @OrderBy("numero")
    private List<Match> matchs = new ArrayList<>();

    protected Round() {
        // Requis par JPA
    }

    public Round(UUID id, Tournoi tournoi, int numero) {
        this.id = id;
        this.tournoi = tournoi;
        this.numero = numero;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTournoiId() {
        return tournoi.getId();
    }

    public int getNumero() {
        return numero;
    }

    public List<Match> getMatchs() {
        return List.copyOf(matchs);
    }
}
