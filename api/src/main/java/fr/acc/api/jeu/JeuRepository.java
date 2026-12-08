package fr.acc.api.jeu;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JeuRepository extends JpaRepository<Jeu, UUID> {
}
