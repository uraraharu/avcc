package fr.acc.api.match;

import fr.acc.api.round.Round;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Match d'un round : chaque équipe participante a son score (table {@code scores}). */
@Entity
@Table(name = "matchs")
public class Match {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id")
    private Round round;

    private int numero;

    @ElementCollection
    @CollectionTable(name = "scores", joinColumns = @JoinColumn(name = "match_id"))
    private List<ScoreEquipe> scores = new ArrayList<>();

    protected Match() {
        // Requis par JPA
    }

    public Match(UUID id, Round round, int numero, List<UUID> equipeIds) {
        this.id = id;
        this.round = round;
        this.numero = numero;
        this.scores = new ArrayList<>(equipeIds.stream().map(e -> new ScoreEquipe(e, 0)).toList());
    }

    public boolean contientEquipe(UUID equipeId) {
        return scores.stream().anyMatch(s -> s.equipeId().equals(equipeId));
    }

    public UUID getId() {
        return id;
    }

    public Round getRound() {
        return round;
    }

    public int getNumero() {
        return numero;
    }

    public List<ScoreEquipe> getScores() {
        return List.copyOf(scores);
    }
}
