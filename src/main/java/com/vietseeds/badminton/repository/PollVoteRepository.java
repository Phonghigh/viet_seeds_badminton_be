package com.vietseeds.badminton.repository;

import com.vietseeds.badminton.entity.PollVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PollVoteRepository extends JpaRepository<PollVote, Long> {

    @Query("SELECT v FROM PollVote v WHERE v.option.poll.id = :pollId AND v.player.id = :playerId")
    Optional<PollVote> findByPollIdAndPlayerId(@Param("pollId") String pollId,
                                               @Param("playerId") Long playerId);

    @Query("SELECT v FROM PollVote v WHERE v.option.poll.id = :pollId")
    List<PollVote> findByPollId(@Param("pollId") String pollId);

    long countByOptionId(String optionId);
}
