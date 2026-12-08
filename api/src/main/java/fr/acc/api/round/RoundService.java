package fr.acc.api.round;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.tournoi.Tournoi;
import fr.acc.api.tournoi.TournoiRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RoundService {

    private final RoundRepository rounds;
    private final TournoiRepository tournois;

    public RoundService(RoundRepository rounds, TournoiRepository tournois) {
        this.rounds = rounds;
        this.tournois = tournois;
    }

    @Transactional(readOnly = true)
    public List<RoundResponse> lister(UUID tournoiId) {
        trouverTournoi(tournoiId);
        return rounds.findByTournoi_IdOrderByNumeroAsc(tournoiId).stream().map(RoundResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public RoundResponse obtenir(UUID tournoiId, UUID roundId) {
        return RoundResponse.de(trouver(tournoiId, roundId));
    }

    @Transactional(readOnly = true)
    public RoundResponse obtenir(UUID roundId) {
        return RoundResponse.de(trouver(roundId));
    }

    public Round trouver(UUID roundId) {
        return rounds.findById(roundId).orElseThrow(() -> new RessourceIntrouvableException("Round", roundId.toString()));
    }

    /** Crée un ensemble de rounds ; les numéros doivent être uniques dans le tournoi. */
    public void creer(UUID tournoiId, List<CreerRoundRequest> requetes) {
        Tournoi tournoi = trouverTournoi(tournoiId);
        Set<Integer> numerosPris = rounds.findByTournoi_IdOrderByNumeroAsc(tournoiId).stream()
                .map(Round::getNumero).collect(Collectors.toCollection(HashSet::new));
        Set<UUID> ids = new HashSet<>();
        List<Round> nouveaux = requetes.stream()
                .map(r -> new Round(r.id() == null ? UUID.randomUUID() : r.id(), tournoi, r.numero()))
                .toList();
        for (Round round : nouveaux) {
            if (!numerosPris.add(round.getNumero())) {
                throw new ConflitException("Le round n°" + round.getNumero() + " existe déjà dans ce tournoi");
            }
            if (!ids.add(round.getId()) || rounds.existsById(round.getId())) {
                throw new RequeteInvalideException("Identifiant de round déjà utilisé : " + round.getId());
            }
        }
        rounds.saveAll(nouveaux);
    }

    /** Supprime le round ; ses matchs et leurs scores suivent (ON DELETE CASCADE). */
    public void supprimer(UUID tournoiId, UUID roundId) {
        rounds.delete(trouver(tournoiId, roundId));
    }

    private Round trouver(UUID tournoiId, UUID roundId) {
        return rounds.findByIdAndTournoi_Id(roundId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Round", roundId.toString()));
    }

    private Tournoi trouverTournoi(UUID tournoiId) {
        return tournois.findById(tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Tournoi", tournoiId.toString()));
    }
}
