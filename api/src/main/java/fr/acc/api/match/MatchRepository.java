package fr.acc.api.match;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatchRepository extends MongoRepository<Match, String> {

    List<Match> findByTournoiIdOrderByNumeroAsc(String tournoiId);

    Optional<Match> findByIdAndTournoiId(String id, String tournoiId);

    List<Match> findByRoundIdOrderByNumeroAsc(String roundId);

    Optional<Match> findByIdAndRoundId(String id, String roundId);

    void deleteByRoundId(String roundId);

    void deleteByTournoiId(String tournoiId);
}
