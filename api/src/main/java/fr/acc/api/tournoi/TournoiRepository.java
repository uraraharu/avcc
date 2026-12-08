package fr.acc.api.tournoi;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TournoiRepository extends JpaRepository<Tournoi, UUID> {

    boolean existsByJeu_Id(UUID jeuId);

    /** Tous les tournois avec leur jeu, en une requête (évite le N+1). */
    @Query("select t from Tournoi t join fetch t.jeu order by t.dateDebut desc nulls last, t.nom")
    List<Tournoi> findAllAvecJeu();
}
