package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.request.MatchResultRequest;
import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.MatchDto;
import com.vietseeds.badminton.entity.*;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MatchService {

    private final MatchRepository matchRepository;
    private final SessionRepository sessionRepository;
    private final RsvpRepository rsvpRepository;
    private final PlayerRepository playerRepository;
    private final ActivityService activityService;
    private final XpService xpService;
    private final ClubSettingsRepository settingsRepository;

    public List<MatchDto> getMatches(String sessionId) {
        return matchRepository.findBySessionId(sessionId).stream()
                .map(MatchDto::from).toList();
    }

    @Transactional
    public List<MatchDto> generatePairings(String sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> AppException.notFound("Session not found"));

        List<Long> goingIds = rsvpRepository.findBySessionIdAndStatus(sessionId, Rsvp.Status.GOING)
                .stream().map(r -> r.getPlayer().getId()).toList();

        if (goingIds.size() < 4) {
            throw AppException.badRequest("Need at least 4 players to generate matches");
        }

        List<Long> shuffled = new ArrayList<>(goingIds);
        Collections.shuffle(shuffled);

        List<Match> matches = new ArrayList<>();
        char courtLabel = 'A';

        for (int i = 0; i + 3 < shuffled.size(); i += 4) {
            String matchId = "m-" + UUID.randomUUID().toString().substring(0, 8);
            Match match = Match.builder()
                    .id(matchId)
                    .session(session)
                    .courtLabel(String.valueOf(courtLabel++))
                    .build();

            Match saved = matchRepository.save(match);

            saveParticipant(saved, shuffled.get(i), 1);
            saveParticipant(saved, shuffled.get(i + 1), 1);
            saveParticipant(saved, shuffled.get(i + 2), 2);
            saveParticipant(saved, shuffled.get(i + 3), 2);

            matches.add(saved);
        }

        return matches.stream().map(MatchDto::from).toList();
    }

    @Transactional
    public ApiResponse.XpGain recordResult(String sessionId, String matchId, MatchResultRequest req,
                                            Long currentPlayerId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> AppException.notFound("Match not found"));

        if (!match.getSession().getId().equals(sessionId)) {
            throw AppException.notFound("Match not in this session");
        }

        match.setScore1(req.score1());
        match.setScore2(req.score2());
        match.setCompletedAt(LocalDateTime.now());

        int winTeam = req.score1() > req.score2() ? 1 : 2;

        var settings = settingsRepository.findById(1L);
        int xpPerWin = settings.map(ClubSettings::getXpPerWin).orElse(50);

        ApiResponse.XpGain xpGain = null;

        for (MatchParticipant p : match.getParticipants()) {
            boolean isWinner = p.getTeam() == winTeam;
            p.setIsWinner(isWinner);

            if (isWinner) {
                Player player = p.getPlayer();
                player.setWins(player.getWins() + 1);
                playerRepository.save(player);
                activityService.emit(player, ActivityItem.Type.WIN,
                        player.getNick() + " won a match", null, xpPerWin, null, match.getSession());

                if (player.getId().equals(currentPlayerId)) {
                    xpGain = xpService.award(player, xpPerWin);
                } else {
                    xpService.award(player, xpPerWin);
                }
            }
        }

        matchRepository.save(match);
        return xpGain;
    }

    private void saveParticipant(Match match, Long playerId, int team) {
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> AppException.notFound("Player not found: " + playerId));
        MatchParticipant mp = MatchParticipant.builder()
                .match(match).player(player).team(team).build();
        match.getParticipants().add(mp);
    }
}
