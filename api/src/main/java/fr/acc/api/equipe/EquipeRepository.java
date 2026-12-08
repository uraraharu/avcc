package fr.acc.api.equipe;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EquipeRepository extends MongoRepository<Equipe, String> {

    List<Equipe> findByTournoiId(String tournoiId);

    Optional<Equipe> findByIdAndTournoiId(String id, String tournoiId);

    long countByTournoiId(String tournoiId);

    long countByTournoiIdAndIdIn(String tournoiId, Collection<String> ids);

    boolean existsByTournoiIdAndNom(String tournoiId, String nom);

    /** Équipes du tournoi contenant ce joueur. */
    boolean existsByTournoiIdAndJoueurIds(String tournoiId, String joueurId);

    /** Équipes contenant au moins un des joueurs donnés. */
    List<Equipe> findByJoueurIdsIn(Collection<String> joueurIds);

    void deleteByTournoiId(String tournoiId);
}
