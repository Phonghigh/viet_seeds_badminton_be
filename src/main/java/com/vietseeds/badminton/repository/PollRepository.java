package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.Poll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PollRepository extends JpaRepository<Poll, String> {

    List<Poll> findBySessionId(String sessionId);

    List<Poll> findBySessionIdAndStatus(String sessionId, Poll.Status status);
}
