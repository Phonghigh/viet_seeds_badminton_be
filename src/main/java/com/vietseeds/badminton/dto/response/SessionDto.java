package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.Rsvp;
import com.vietseeds.badminton.entity.Session;

import java.util.List;
import java.util.Map;

public record SessionDto(
        String id,
        String title,
        String date,
        String startTime,
        String endTime,
        CourtDto court,
        String status,
        Integer capacity,
        Integer shuttlesUsed,
        RosterDto roster
) {
    public record RosterDto(List<Long> going, List<Long> maybe, List<Long> notGoing) {}

    public static SessionDto from(Session s) {
        List<Long> going = s.getRsvps().stream()
                .filter(r -> r.getStatus() == Rsvp.Status.GOING)
                .map(r -> r.getPlayer().getId()).toList();
        List<Long> maybe = s.getRsvps().stream()
                .filter(r -> r.getStatus() == Rsvp.Status.MAYBE)
                .map(r -> r.getPlayer().getId()).toList();
        List<Long> notGoing = s.getRsvps().stream()
                .filter(r -> r.getStatus() == Rsvp.Status.NOT_GOING)
                .map(r -> r.getPlayer().getId()).toList();

        return new SessionDto(
                s.getId(), s.getTitle(),
                s.getDate().toString(),
                s.getStartTime().toString(),
                s.getEndTime() != null ? s.getEndTime().toString() : null,
                CourtDto.from(s.getCourt()),
                s.getStatus().name().toLowerCase(),
                s.getCapacity(),
                s.getShuttlesUsed(),
                new RosterDto(going, maybe, notGoing)
        );
    }
}
