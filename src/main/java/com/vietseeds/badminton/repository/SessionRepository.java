package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Session;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SessionRepository extends JpaRepository<Session, String> {

    Page<Session> findByStatus(Session.Status status, Pageable pageable);

    Page<Session> findByCourtId(String courtId, Pageable pageable);

    Page<Session> findByStatusAndCourtId(Session.Status status, String courtId, Pageable pageable);

    @Query("""
        SELECT DISTINCT s FROM Session s
        JOIN s.rsvps r
        WHERE r.player.id = :playerId
        AND (:status IS NULL OR s.status = :status)
        ORDER BY s.date DESC
        """)
    Page<Session> findByPlayerIdAndStatus(@Param("playerId") Long playerId,
                                          @Param("status") Session.Status status,
                                          Pageable pageable);
}
