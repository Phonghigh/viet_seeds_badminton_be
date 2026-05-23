package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class XpService {

    private final PlayerRepository playerRepository;

    @Transactional
    public ApiResponse.XpGain award(Player player, int xp) {
        int before = player.getLevel();
        player.setXp(player.getXp() + xp);

        while (player.getXp() >= player.getXpMax()) {
            player.setXp(player.getXp() - player.getXpMax());
            player.setLevel(player.getLevel() + 1);
            player.setXpMax((int) (player.getXpMax() * 1.2));
        }

        boolean leveledUp = player.getLevel() > before;
        playerRepository.save(player);

        return new ApiResponse.XpGain(xp, player.getXp(), player.getLevel(), leveledUp);
    }
}
