package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.PollOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PollOptionRepository extends JpaRepository<PollOption, String> {

    List<PollOption> findByPollId(String pollId);
}
