package fr.acc.api.match;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.Ids;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.equipe.EquipeRepository;
import fr.acc.api.round.Round;
import fr.acc.api.round.RoundService;
import fr.acc.api.tournoi.TournoiRepository;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
public class MatchService {

    private final MatchRepository matchs;
    private final RoundService roundService;
    private final EquipeRepository equipes;
    private final TournoiRepository tournois;
    private final MongoTemplate mongoTemplate;

    public MatchService(MatchRepository matchs, RoundService roundService, EquipeRepository equipes,
                        TournoiRepository tournois, MongoTemplate mongoTemplate) {
        this.matchs = matchs;
        this.roundService = roundService;
        this.equipes = equipes;
        this.tournois = tournois;
        this.mongoTemplate = mongoTemplate;
    }

    public List<Match> lister(String tournoiId) {
        if (!tournois.existsById(tournoiId)) {
            throw new RessourceIntrouvableException("Tournoi", tournoiId);
        }
        return matchs.findByTournoiIdOrderByNumeroAsc(tournoiId);
    }

    public Match obtenir(String tournoiId, String matchId) {
        return matchs.findByIdAndTournoiId(matchId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Match", matchId));
    }

    /** Crée un ou plusieurs matchs dans un round ; renvoie le round concerné. */
    public Round creer(String roundId, List<CreerMatchRequest> requetes) {
        Round round = roundService.trouver(roundId);
        Set<Integer> numerosPris = matchs.findByRoundIdOrderByNumeroAsc(roundId).stream()
                .map(Match::numero).collect(Collectors.toCollection(HashSet::new));
        Set<String> ids = new HashSet<>();
        List<Match> nouveaux = requetes.stream().map(r -> versMatch(round, r)).toList();
        for (Match match : nouveaux) {
            if (!numerosPris.add(match.numero())) {
                throw new ConflitException("Le match n°" + match.numero() + " existe déjà dans ce round");
            }
            if (!ids.add(match.id()) || matchs.existsById(match.id())) {
                throw new RequeteInvalideException("Identifiant de match déjà utilisé : " + match.id());
            }
        }
        matchs.saveAll(nouveaux);
        return round;
    }

    public Round supprimer(String roundId, String matchId) {
        Round round = roundService.trouver(roundId);
        matchs.findByIdAndRoundId(matchId, roundId)
                .orElseThrow(() -> new RessourceIntrouvableException("Match", matchId));
        matchs.deleteById(matchId);
        return round;
    }

    /** Enregistre le score d'une équipe dans un match (mise à jour atomique de l'élément du tableau). */
    public void modifierScore(String tournoiId, String matchId, String equipeId, int score) {
        Match match = obtenir(tournoiId, matchId);
        if (!match.contientEquipe(equipeId)) {
            throw new RessourceIntrouvableException("Équipe dans le match", equipeId);
        }
        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(matchId).and("scores.equipeId").is(equipeId)),
                new Update().set("scores.$.score", score),
                Match.class);
    }

    private Match versMatch(Round round, CreerMatchRequest requete) {
        Set<String> equipeIds = new LinkedHashSet<>(requete.equipeIds());
        if (equipeIds.size() != requete.equipeIds().size()) {
            throw new RequeteInvalideException("Une équipe ne peut figurer qu'une fois dans un match");
        }
        if (equipes.countByTournoiIdAndIdIn(round.tournoiId(), equipeIds) != equipeIds.size()) {
            throw new RequeteInvalideException("Toutes les équipes doivent appartenir au tournoi du round");
        }
        List<ScoreEquipe> scores = equipeIds.stream().map(id -> new ScoreEquipe(id, 0)).toList();
        return new Match(Ids.ouNouveau(requete.id()), round.tournoiId(), round.id(), requete.numero(), scores);
    }
}
