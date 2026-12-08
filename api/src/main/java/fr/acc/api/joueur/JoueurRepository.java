package fr.acc.api.joueur;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JoueurRepository extends JpaRepository<Joueur, UUID> {

    boolean existsByTagname(String tagname);
}
