package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.PlayerQuest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PlayerQuestRepository extends JpaRepository<PlayerQuest, Long> {

    Optional<PlayerQuest> findByPlayerIdAndQuestId(Long playerId, Long questId);

    @Query("""
        SELECT pq FROM PlayerQuest pq
        JOIN pq.quest q
        WHERE pq.player.id = :playerId
        AND (q.expiresAt IS NULL OR q.expiresAt > :now)
        """)
    List<PlayerQuest> findActiveByPlayerId(@Param("playerId") Long playerId,
                                           @Param("now") LocalDateTime now);
}
