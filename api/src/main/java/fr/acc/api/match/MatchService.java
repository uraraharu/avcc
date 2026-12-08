package fr.acc.api.match;

import fr.acc.api.common.ConflitException;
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
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MatchService {

    private final MatchRepository matchs;
    private final RoundService roundService;
    private final EquipeRepository equipes;
    private final TournoiRepository tournois;

    public MatchService(MatchRepository matchs, RoundService roundService, EquipeRepository equipes,
                        TournoiRepository tournois) {
        this.matchs = matchs;
        this.roundService = roundService;
        this.equipes = equipes;
        this.tournois = tournois;
    }

    @Transactional(readOnly = true)
    public List<MatchResponse> lister(UUID tournoiId) {
        if (!tournois.existsById(tournoiId)) {
            throw new RessourceIntrouvableException("Tournoi", tournoiId.toString());
        }
        return matchs.findByRound_Tournoi_IdOrderByRound_NumeroAscNumeroAsc(tournoiId).stream()
                .map(MatchResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public MatchResponse obtenir(UUID tournoiId, UUID matchId) {
        return MatchResponse.de(trouver(tournoiId, matchId));
    }

    /** Crée un ou plusieurs matchs dans un round. */
    public void creer(UUID roundId, List<CreerMatchRequest> requetes) {
        Round round = roundService.trouver(roundId);
        Set<Integer> numerosPris = matchs.findByRound_Id(roundId).stream()
                .map(Match::getNumero).collect(Collectors.toCollection(HashSet::new));
        Set<UUID> ids = new HashSet<>();
        List<Match> nouveaux = requetes.stream().map(r -> versMatch(round, r)).toList();
        for (Match match : nouveaux) {
            if (!numerosPris.add(match.getNumero())) {
                throw new ConflitException("Le match n°" + match.getNumero() + " existe déjà dans ce round");
            }
            if (!ids.add(match.getId()) || matchs.existsById(match.getId())) {
                throw new RequeteInvalideException("Identifiant de match déjà utilisé : " + match.getId());
            }
        }
        matchs.saveAll(nouveaux);
    }

    public void supprimer(UUID roundId, UUID matchId) {
        Match match = matchs.findByIdAndRound_Id(matchId, roundId)
                .orElseThrow(() -> new RessourceIntrouvableException("Match", matchId.toString()));
        matchs.delete(match);
    }

    /** Enregistre le score d'une équipe dans un match (mise à jour atomique). */
    public void modifierScore(UUID tournoiId, UUID matchId, UUID equipeId, int score) {
        trouver(tournoiId, matchId);
        if (matchs.modifierScore(matchId, equipeId, score) == 0) {
            throw new RessourceIntrouvableException("Équipe dans le match", equipeId.toString());
        }
    }

    private Match trouver(UUID tournoiId, UUID matchId) {
        return matchs.findByIdAndRound_Tournoi_Id(matchId, tournoiId)
                .orElseThrow(() -> new RessourceIntrouvableException("Match", matchId.toString()));
    }

    private Match versMatch(Round round, CreerMatchRequest requete) {
        Set<UUID> equipeIds = new LinkedHashSet<>(requete.equipeIds());
        if (equipeIds.size() != requete.equipeIds().size()) {
            throw new RequeteInvalideException("Une équipe ne peut figurer qu'une fois dans un match");
        }
        if (equipes.countByTournoi_IdAndIdIn(round.getTournoiId(), equipeIds) != equipeIds.size()) {
            throw new RequeteInvalideException("Toutes les équipes doivent appartenir au tournoi du round");
        }
        UUID id = requete.id() == null ? UUID.randomUUID() : requete.id();
        return new Match(id, round, requete.numero(), List.copyOf(equipeIds));
    }
}
