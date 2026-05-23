package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.Poll;
import com.vietseeds.badminton.entity.PollVote;

import java.util.List;

public record PollDto(
        String id,
        String sessionId,
        String type,
        String question,
        String status,
        Integer xpReward,
        List<OptionDto> options,
        int totalVotes,
        String userVote,
        String closedAt
) {
    public record OptionDto(
            String id,
            String label,
            String courtId,
            String timeSlot,
            List<Long> votes,
            int count
    ) {}

    public static PollDto from(Poll p, Long currentPlayerId) {
        String userVote = null;

        List<OptionDto> options = p.getOptions().stream().map(opt -> {
            List<Long> voterIds = opt.getVotes().stream()
                    .map(v -> v.getPlayer().getId()).toList();
            return new OptionDto(
                    opt.getId(), opt.getLabel(),
                    opt.getCourt() != null ? opt.getCourt().getId() : null,
                    opt.getTimeSlot(),
                    voterIds, voterIds.size()
            );
        }).toList();

        // find current user's vote
        String myVote = null;
        for (var opt : p.getOptions()) {
            for (PollVote v : opt.getVotes()) {
                if (v.getPlayer().getId().equals(currentPlayerId)) {
                    myVote = opt.getId();
                    break;
                }
            }
        }

        int total = options.stream().mapToInt(OptionDto::count).sum();

        return new PollDto(
                p.getId(), p.getSession().getId(),
                p.getType().name().toLowerCase(),
                p.getQuestion(),
                p.getStatus().name().toLowerCase(),
                p.getXpReward(),
                options, total, myVote,
                p.getClosedAt() != null ? p.getClosedAt().toString() : null
        );
    }
}
