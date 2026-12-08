package fr.acc.api.round;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoundRepository extends JpaRepository<Round, UUID> {

    List<Round> findByTournoi_IdOrderByNumeroAsc(UUID tournoiId);

    Optional<Round> findByIdAndTournoi_Id(UUID id, UUID tournoiId);
}
