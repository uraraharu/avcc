package fr.acc.api.joueur;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface JoueurRepository extends MongoRepository<Joueur, String> {

    boolean existsByTagname(String tagname);
}
