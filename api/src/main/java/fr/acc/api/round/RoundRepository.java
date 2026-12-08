package fr.acc.api.round;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RoundRepository extends MongoRepository<Round, String> {

    List<Round> findByTournoiIdOrderByNumeroAsc(String tournoiId);

    Optional<Round> findByIdAndTournoiId(String id, String tournoiId);

    void deleteByTournoiId(String tournoiId);
}
