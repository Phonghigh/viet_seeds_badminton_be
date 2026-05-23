package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.Match;
import com.vietseeds.badminton.entity.MatchParticipant;

import java.util.List;

public record MatchDto(
        String id,
        String courtLabel,
        List<Long> team1,
        List<Long> team2,
        Integer score1,
        Integer score2,
        Long winnerId,
        String startedAt,
        String completedAt
) {
    public static MatchDto from(Match m) {
        List<Long> team1 = m.getParticipants().stream()
                .filter(p -> p.getTeam() == 1)
                .map(p -> p.getPlayer().getId()).toList();
        List<Long> team2 = m.getParticipants().stream()
                .filter(p -> p.getTeam() == 2)
                .map(p -> p.getPlayer().getId()).toList();

        Long winnerId = m.getParticipants().stream()
                .filter(MatchParticipant::getIsWinner)
                .map(p -> p.getPlayer().getId())
                .findFirst().orElse(null);

        return new MatchDto(
                m.getId(), m.getCourtLabel(), team1, team2,
                m.getScore1(), m.getScore2(), winnerId,
                m.getStartedAt() != null ? m.getStartedAt().toString() : null,
                m.getCompletedAt() != null ? m.getCompletedAt().toString() : null
        );
    }
}
