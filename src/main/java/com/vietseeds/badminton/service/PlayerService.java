package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.request.UpdatePlayerRequest;
import com.vietseeds.badminton.dto.response.AchievementDto;
import com.vietseeds.badminton.dto.response.PlayerDto;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.PlayerAchievementRepository;
import com.vietseeds.badminton.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerAchievementRepository playerAchievementRepository;

    public Page<PlayerDto> listPlayers(String sort, String role, Pageable pageable) {
        Page<Player> players;

        if (role != null) {
            Player.Role r = Player.Role.valueOf(role.toUpperCase());
            players = playerRepository.findByRole(r, pageable);
        } else {
            players = switch (sort != null ? sort : "level") {
                case "wins" -> playerRepository.findAllOrderByWins(pageable);
                case "streak" -> playerRepository.findAllOrderByStreak(pageable);
                case "attendance" -> playerRepository.findAllOrderByAttendance(pageable);
                default -> playerRepository.findAllOrderByLevel(pageable);
            };
        }

        return players.map(PlayerDto::from);
    }

    public PlayerDto getPlayer(Long id) {
        return PlayerDto.from(findOrThrow(id));
    }

    @Transactional
    public PlayerDto updatePlayer(Long id, Long currentPlayerId, UpdatePlayerRequest req) {
        Player player = findOrThrow(id);
        if (!player.getId().equals(currentPlayerId)) {
            throw AppException.forbidden("You can only update your own profile");
        }
        if (req.name() != null) player.setName(req.name());
        if (req.nick() != null) player.setNick(req.nick());
        return PlayerDto.from(playerRepository.save(player));
    }

    public List<AchievementDto> getPlayerAchievements(Long id) {
        findOrThrow(id);
        return playerAchievementRepository.findByPlayerId(id).stream()
                .map(AchievementDto::from).toList();
    }

    public Player findOrThrow(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Player not found: " + id));
    }
}
