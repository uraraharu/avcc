package fr.acc.api.match;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchRepository extends JpaRepository<Match, UUID> {

    List<Match> findByRound_Tournoi_IdOrderByRound_NumeroAscNumeroAsc(UUID tournoiId);

    Optional<Match> findByIdAndRound_Tournoi_Id(UUID id, UUID tournoiId);

    Optional<Match> findByIdAndRound_Id(UUID id, UUID roundId);

    List<Match> findByRound_Id(UUID roundId);

    /** Mise à jour atomique du score d'une équipe dans un match ; renvoie le nombre de lignes modifiées. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "update scores set score = :score where match_id = :matchId and equipe_id = :equipeId",
            nativeQuery = true)
    int modifierScore(@Param("matchId") UUID matchId, @Param("equipeId") UUID equipeId, @Param("score") int score);
}
