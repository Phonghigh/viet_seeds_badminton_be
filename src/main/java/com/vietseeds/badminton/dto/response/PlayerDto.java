package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.entity.PlayerAchievement;

import java.util.List;

public record PlayerDto(
        Long id,
        String name,
        String nick,
        Integer level,
        Integer xp,
        Integer xpMax,
        Integer streak,
        Integer wins,
        Integer attendance,
        String role,
        List<String> achievements
) {
    public static PlayerDto from(Player p) {
        List<String> achIds = p.getPlayerAchievements().stream()
                .map(pa -> pa.getAchievement().getId())
                .toList();
        return new PlayerDto(
                p.getId(), p.getName(), p.getNick(),
                p.getLevel(), p.getXp(), p.getXpMax(),
                p.getStreak(), p.getWins(), p.getAttendance(),
                p.getRole().name().toLowerCase(),
                achIds
        );
    }
}
