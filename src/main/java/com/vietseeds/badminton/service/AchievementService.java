package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.response.AchievementDto;
import com.vietseeds.badminton.entity.Achievement;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.entity.PlayerAchievement;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.AchievementRepository;
import com.vietseeds.badminton.repository.PlayerAchievementRepository;
import com.vietseeds.badminton.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final PlayerAchievementRepository playerAchievementRepository;
    private final PlayerRepository playerRepository;
    private final XpService xpService;
    private final ActivityService activityService;

    public List<AchievementDto> listAll() {
        return achievementRepository.findAll().stream().map(AchievementDto::from).toList();
    }

    public AchievementDto getById(String id) {
        return AchievementDto.from(findOrThrow(id));
    }

    @Transactional
    public void award(String achievementId, Long playerId) {
        Achievement achievement = findOrThrow(achievementId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> AppException.notFound("Player not found"));

        if (playerAchievementRepository.existsByPlayerIdAndAchievementId(playerId, achievementId)) {
            throw AppException.conflict("CONFLICT", "Player already has this achievement");
        }

        PlayerAchievement pa = PlayerAchievement.builder()
                .player(player).achievement(achievement).build();
        playerAchievementRepository.save(pa);

        xpService.award(player, achievement.getXpReward());
        activityService.emit(player, com.vietseeds.badminton.entity.ActivityItem.Type.BADGE,
                player.getNick() + " earned " + achievement.getName(), null,
                achievement.getXpReward(), null, null);
    }

    private Achievement findOrThrow(String id) {
        return achievementRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Achievement not found: " + id));
    }
}
