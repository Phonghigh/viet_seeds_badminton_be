package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.PlayerQuest;

public record QuestDto(
        Long id,
        String label,
        Integer xp,
        Boolean done,
        Integer progress,
        Integer total,
        String type,
        String expiresAt
) {
    public static QuestDto from(PlayerQuest pq) {
        var q = pq.getQuest();
        return new QuestDto(
                q.getId(), q.getLabel(), q.getXp(),
                pq.getDone(), pq.getProgress(), q.getTotal(),
                q.getType().name().toLowerCase(),
                q.getExpiresAt() != null ? q.getExpiresAt().toString() : null
        );
    }
}
