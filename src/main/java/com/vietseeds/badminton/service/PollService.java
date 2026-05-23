package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.request.CreatePollRequest;
import com.vietseeds.badminton.dto.request.VoteRequest;
import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.PollDto;
import com.vietseeds.badminton.entity.*;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PollService {

    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final PollVoteRepository pollVoteRepository;
    private final SessionRepository sessionRepository;
    private final PlayerRepository playerRepository;
    private final CourtRepository courtRepository;
    private final ActivityService activityService;
    private final XpService xpService;
    private final ClubSettingsRepository settingsRepository;

    public List<PollDto> listBySession(String sessionId, Long currentPlayerId) {
        return pollRepository.findBySessionId(sessionId).stream()
                .map(p -> PollDto.from(p, currentPlayerId)).toList();
    }

    public PollDto getById(String pollId, Long currentPlayerId) {
        Poll poll = findOrThrow(pollId);
        return PollDto.from(poll, currentPlayerId);
    }

    @Transactional
    public PollDto create(CreatePollRequest req, Long currentPlayerId) {
        Session session = sessionRepository.findById(req.sessionId())
                .orElseThrow(() -> AppException.notFound("Session not found"));

        String pollId = "poll-" + UUID.randomUUID().toString().substring(0, 8);
        Poll poll = Poll.builder()
                .id(pollId)
                .session(session)
                .type(Poll.Type.valueOf(req.type().toUpperCase()))
                .question(req.question())
                .xpReward(req.xpReward() != null ? req.xpReward() : 25)
                .build();

        pollRepository.save(poll);

        for (var opt : req.options()) {
            Court court = opt.courtId() != null
                    ? courtRepository.findById(opt.courtId()).orElse(null) : null;
            PollOption option = PollOption.builder()
                    .id("opt-" + UUID.randomUUID().toString().substring(0, 8))
                    .poll(poll)
                    .label(opt.label())
                    .court(court)
                    .timeSlot(opt.timeSlot())
                    .build();
            pollOptionRepository.save(option);
            poll.getOptions().add(option);
        }

        return PollDto.from(poll, currentPlayerId);
    }

    @Transactional
    public ApiResponse.XpGain vote(String pollId, VoteRequest req, Long playerId) {
        Poll poll = findOrThrow(pollId);

        if (poll.getStatus() == Poll.Status.CLOSED) {
            throw AppException.conflict("SESSION_CLOSED", "Poll is closed");
        }

        // remove any existing vote in this poll
        pollVoteRepository.findByPollIdAndPlayerId(pollId, playerId)
                .ifPresent(pollVoteRepository::delete);

        PollOption option = poll.getOptions().stream()
                .filter(o -> o.getId().equals(req.optionId()))
                .findFirst()
                .orElseThrow(() -> AppException.notFound("Option not found: " + req.optionId()));

        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> AppException.notFound("Player not found"));

        PollVote vote = PollVote.builder().player(player).option(option).build();
        pollVoteRepository.save(vote);

        activityService.emit(player, ActivityItem.Type.VOTE,
                player.getNick() + " voted on a poll", null, poll.getXpReward(), null, poll.getSession());

        int xpReward = poll.getXpReward();
        return xpService.award(player, xpReward);
    }

    @Transactional
    public void removeVote(String pollId, Long playerId) {
        pollVoteRepository.findByPollIdAndPlayerId(pollId, playerId)
                .ifPresent(pollVoteRepository::delete);
    }

    @Transactional
    public PollDto close(String pollId, Long currentPlayerId) {
        Poll poll = findOrThrow(pollId);
        poll.setStatus(Poll.Status.CLOSED);
        poll.setClosedAt(LocalDateTime.now());
        pollRepository.save(poll);
        return PollDto.from(poll, currentPlayerId);
    }

    private Poll findOrThrow(String id) {
        return pollRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Poll not found: " + id));
    }
}
