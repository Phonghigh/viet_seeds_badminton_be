package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Rsvp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RsvpRepository extends JpaRepository<Rsvp, Long> {

    Optional<Rsvp> findByPlayerIdAndSessionId(Long playerId, String sessionId);

    List<Rsvp> findBySessionId(String sessionId);

    List<Rsvp> findBySessionIdAndStatus(String sessionId, Rsvp.Status status);

    long countBySessionIdAndStatus(String sessionId, Rsvp.Status status);

    boolean existsByPlayerIdAndSessionId(Long playerId, String sessionId);
}
