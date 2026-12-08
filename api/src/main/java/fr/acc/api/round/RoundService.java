package fr.acc.api.round;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.Ids;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.match.Match;
import fr.acc.api.match.MatchRepository;
import fr.acc.api.tournoi.TournoiRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class RoundService {

    private final RoundRepository rounds;
    private final MatchRepository matchs;
    private final TournoiRepository tournois;

    public RoundService(RoundRepository rounds, MatchRepository matchs, TournoiRepository tournois) {
        this.rounds = rounds;
        this.matchs = matchs;
        this.tournois = tournois;
    }

    public List<RoundResponse> lister(String tournoiId) {
        verifierTournoi(tournoiId);
        Map<String, List<String>> matchIdsParRound = matchs.findByTournoiIdOrderByNumeroAsc(tournoiId).stream()
                .collect(Collectors.groupingBy(Match::roundId, Collectors.mapping(Match::id, Collectors.toList())));
        return rounds.findByTournoiIdOrderByNumeroAsc(tournoiId).stream()
                .map(r -> RoundResponse.de(r, matchIdsParRound.getOrDefault(r.id(), List.of())))
                .toList();
    }

    public RoundResponse obtenir(String tournoiId, String roundId) {
        Round round = rounds.findByIdAndTournoiId(roundId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Round", roundId));
        return versResponse(round);
    }

    public Round trouver(String roundId) {
        return rounds.findById(roundId).orElseThrow(() -> new RessourceIntrouvableException("Round", roundId));
    }

    public RoundResponse versResponse(Round round) {
        List<String> matchIds = matchs.findByRoundIdOrderByNumeroAsc(round.id()).stream().map(Match::id).toList();
        return RoundResponse.de(round, matchIds);
    }

    /** Crée un ensemble de rounds ; les numéros doivent être uniques dans le tournoi. */
    public void creer(String tournoiId, List<CreerRoundRequest> requetes) {
        verifierTournoi(tournoiId);
        Set<Integer> numerosPris = rounds.findByTournoiIdOrderByNumeroAsc(tournoiId).stream()
                .map(Round::numero).collect(Collectors.toCollection(HashSet::new));
        Set<String> ids = new HashSet<>();
        List<Round> nouveaux = requetes.stream()
                .map(r -> new Round(Ids.ouNouveau(r.id()), tournoiId, r.numero()))
                .toList();
        for (Round round : nouveaux) {
            if (!numerosPris.add(round.numero())) {
                throw new ConflitException("Le round n°" + round.numero() + " existe déjà dans ce tournoi");
            }
            if (!ids.add(round.id()) || rounds.existsById(round.id())) {
                throw new RequeteInvalideException("Identifiant de round déjà utilisé : " + round.id());
            }
        }
        rounds.saveAll(nouveaux);
    }

    /** Supprime le round et ses matchs. */
    public void supprimer(String tournoiId, String roundId) {
        rounds.findByIdAndTournoiId(roundId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Round", roundId));
        matchs.deleteByRoundId(roundId);
        rounds.deleteById(roundId);
    }

    private void verifierTournoi(String tournoiId) {
        if (!tournois.existsById(tournoiId)) {
            throw new RessourceIntrouvableException("Tournoi", tournoiId);
        }
    }
}
