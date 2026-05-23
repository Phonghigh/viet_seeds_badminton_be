package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MatchRepository extends JpaRepository<Match, String> {

    List<Match> findBySessionId(String sessionId);

    long countBySessionId(String sessionId);

    long countBySessionIdAndCompletedAtIsNotNull(String sessionId);
}
