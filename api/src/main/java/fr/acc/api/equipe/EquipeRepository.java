package fr.acc.api.equipe;

import fr.acc.api.joueur.Appartenance;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EquipeRepository extends JpaRepository<Equipe, UUID> {

    List<Equipe> findByTournoi_IdOrderByNomAsc(UUID tournoiId);

    Optional<Equipe> findByIdAndTournoi_Id(UUID id, UUID tournoiId);

    long countByTournoi_Id(UUID tournoiId);

    long countByTournoi_IdAndIdIn(UUID tournoiId, Collection<UUID> ids);

    boolean existsByTournoi_IdAndNom(UUID tournoiId, String nom);

    @Query("select count(e) > 0 from Equipe e join e.joueurs j where e.tournoi.id = :tournoiId and j.id = :joueurId")
    boolean joueurInscritDansTournoi(@Param("tournoiId") UUID tournoiId, @Param("joueurId") UUID joueurId);

    @Query("select e.id from Equipe e join e.joueurs j where j.id = :joueurId")
    List<UUID> findIdsByJoueurId(@Param("joueurId") UUID joueurId);

    @Query("select new fr.acc.api.joueur.Appartenance(j.id, e.id) from Equipe e join e.joueurs j")
    List<Appartenance> findAppartenances();

    /** Incrément atomique des points de classement (pas de lecture-modification-écriture concurrente). */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Equipe e set e.points = e.points + :points where e.id = :id")
    int ajouterPoints(@Param("id") UUID id, @Param("points") int points);
}
