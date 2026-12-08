package fr.acc.api.tournoi;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface TournoiRepository extends MongoRepository<Tournoi, String> {

    boolean existsByJeuId(String jeuId);
}
