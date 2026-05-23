package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.request.CreateSessionRequest;
import com.vietseeds.badminton.dto.request.RsvpRequest;
import com.vietseeds.badminton.dto.request.UpdateCostsRequest;
import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.CostDto;
import com.vietseeds.badminton.dto.response.SessionDto;
import com.vietseeds.badminton.entity.*;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final CourtRepository courtRepository;
    private final RsvpRepository rsvpRepository;
    private final PlayerRepository playerRepository;
    private final ActivityService activityService;
    private final XpService xpService;
    private final ClubSettingsRepository settingsRepository;

    @Value("${app.club.shuttle-unit-price}")
    private int defaultShuttlePrice;

    public Page<SessionDto> list(Session.Status status, String courtId, Long playerId, Pageable pageable) {
        Page<Session> page;
        if (playerId != null) {
            page = sessionRepository.findByPlayerIdAndStatus(playerId, status, pageable);
        } else if (status != null && courtId != null) {
            page = sessionRepository.findByStatusAndCourtId(status, courtId, pageable);
        } else if (status != null) {
            page = sessionRepository.findByStatus(status, pageable);
        } else if (courtId != null) {
            page = sessionRepository.findByCourtId(courtId, pageable);
        } else {
            page = sessionRepository.findAll(pageable);
        }
        return page.map(SessionDto::from);
    }

    public SessionDto getById(String id) {
        return SessionDto.from(findOrThrow(id));
    }

    @Transactional
    public SessionDto create(CreateSessionRequest req) {
        Court court = courtRepository.findById(req.courtId())
                .orElseThrow(() -> AppException.notFound("Court not found: " + req.courtId()));

        String id = "s-" + UUID.randomUUID().toString().substring(0, 8);
        Session session = Session.builder()
                .id(id)
                .title(req.title())
                .date(req.date())
                .startTime(req.startTime())
                .endTime(req.endTime())
                .court(court)
                .capacity(req.capacity() != null ? req.capacity() : 12)
                .build();

        return SessionDto.from(sessionRepository.save(session));
    }

    @Transactional
    public SessionDto updateStatus(String id, Session.Status status) {
        Session session = findOrThrow(id);
        session.setStatus(status);
        return SessionDto.from(sessionRepository.save(session));
    }

    @Transactional
    public void delete(String id) {
        findOrThrow(id);
        sessionRepository.deleteById(id);
    }

    @Transactional
    public ApiResponse.XpGain rsvp(String sessionId, Long playerId, RsvpRequest req) {
        Session session = findOrThrow(sessionId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> AppException.notFound("Player not found"));

        Rsvp.Status newStatus = switch (req.status()) {
            case "going" -> Rsvp.Status.GOING;
            case "maybe" -> Rsvp.Status.MAYBE;
            case "not_going" -> Rsvp.Status.NOT_GOING;
            default -> throw AppException.badRequest("Invalid RSVP status");
        };

        if (newStatus == Rsvp.Status.GOING) {
            long goingCount = rsvpRepository.countBySessionIdAndStatus(sessionId, Rsvp.Status.GOING);
            if (goingCount >= session.getCapacity()) {
                throw AppException.conflict("SESSION_FULL", "Session is at capacity");
            }
        }

        Rsvp rsvp = rsvpRepository.findByPlayerIdAndSessionId(playerId, sessionId)
                .orElse(Rsvp.builder().player(player).session(session).build());
        rsvp.setStatus(newStatus);
        rsvpRepository.save(rsvp);

        activityService.emit(player, ActivityItem.Type.JOIN,
                player.getNick() + " RSVP'd " + req.status(), null, null, null, session);

        if (newStatus == Rsvp.Status.GOING) {
            int xpEarned = getShuttlePrice();  // reuse settings; actually xpPerAttendance
            var settings = settingsRepository.findById(1L);
            int xp = settings.map(ClubSettings::getXpPerAttendance).orElse(30);
            return xpService.award(player, xp);
        }
        return null;
    }

    @Transactional
    public void removeRsvp(String sessionId, Long playerId) {
        rsvpRepository.findByPlayerIdAndSessionId(playerId, sessionId)
                .ifPresent(rsvpRepository::delete);
    }

    public CostDto getCosts(String sessionId) {
        Session session = findOrThrow(sessionId);
        var settings = settingsRepository.findById(1L);
        int shuttlePrice = settings.map(ClubSettings::getShuttleUnitPrice).orElse(defaultShuttlePrice);

        long hours = 0;
        if (session.getStartTime() != null && session.getEndTime() != null) {
            hours = ChronoUnit.HOURS.between(session.getStartTime(), session.getEndTime());
        }

        int courtFee = (int) (session.getCourt().getPrice() * Math.max(hours, 1));
        int shuttleFee = session.getShuttlesUsed() * shuttlePrice;
        int total = courtFee + shuttleFee;

        long going = rsvpRepository.countBySessionIdAndStatus(sessionId, Rsvp.Status.GOING);
        int perPlayer = going > 0 ? total / (int) going : total;

        return new CostDto(courtFee, shuttleFee, 0, total, perPlayer,
                session.getShuttlesUsed(), shuttlePrice);
    }

    @Transactional
    public CostDto updateCosts(String sessionId, UpdateCostsRequest req) {
        Session session = findOrThrow(sessionId);
        if (req.shuttlesUsed() != null) session.setShuttlesUsed(req.shuttlesUsed());
        sessionRepository.save(session);
        return getCosts(sessionId);
    }

    public Session findOrThrow(String id) {
        return sessionRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Session not found: " + id));
    }

    private int getShuttlePrice() {
        return settingsRepository.findById(1L)
                .map(ClubSettings::getShuttleUnitPrice).orElse(defaultShuttlePrice);
    }
}
