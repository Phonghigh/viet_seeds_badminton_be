package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.Achievement;
import com.vietseeds.badminton.entity.PlayerAchievement;

public record AchievementDto(
        String id,
        String name,
        String description,
        String color,
        String icon,
        String rarity,
        Integer xpReward,
        String earnedAt
) {
    public static AchievementDto from(Achievement a) {
        return new AchievementDto(
                a.getId(), a.getName(), a.getDescription(),
                a.getColor(), a.getIcon(),
                a.getRarity().name().toLowerCase(),
                a.getXpReward(), null
        );
    }

    public static AchievementDto from(PlayerAchievement pa) {
        Achievement a = pa.getAchievement();
        return new AchievementDto(
                a.getId(), a.getName(), a.getDescription(),
                a.getColor(), a.getIcon(),
                a.getRarity().name().toLowerCase(),
                a.getXpReward(),
                pa.getEarnedAt().toString()
        );
    }
}
