package fr.acc.api.jeu;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface JeuRepository extends MongoRepository<Jeu, String> {
}
