package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.ActivityItem;

public record ActivityItemDto(
        Long id,
        Long who,
        String type,
        String text,
        Long target,
        Integer xp,
        Integer level,
        String sessionId,
        String createdAt
) {
    public static ActivityItemDto from(ActivityItem a) {
        return new ActivityItemDto(
                a.getId(),
                a.getPlayer().getId(),
                a.getType().name().toLowerCase(),
                a.getText(),
                a.getTarget() != null ? a.getTarget().getId() : null,
                a.getXp(),
                a.getNewLevel(),
                a.getSession() != null ? a.getSession().getId() : null,
                a.getCreatedAt().toString()
        );
    }
}
