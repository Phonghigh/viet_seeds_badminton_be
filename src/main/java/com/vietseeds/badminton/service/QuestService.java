package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.response.QuestDto;
import com.vietseeds.badminton.entity.Quest;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.entity.PlayerQuest;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.PlayerQuestRepository;
import com.vietseeds.badminton.repository.PlayerRepository;
import com.vietseeds.badminton.repository.QuestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestService {

    private final QuestRepository questRepository;
    private final PlayerQuestRepository playerQuestRepository;
    private final PlayerRepository playerRepository;

    public List<QuestDto> getActiveQuestsForPlayer(Long playerId) {
        playerRepository.findById(playerId)
                .orElseThrow(() -> AppException.notFound("Player not found"));
        return playerQuestRepository.findActiveByPlayerId(playerId, LocalDateTime.now())
                .stream().map(QuestDto::from).toList();
    }

    public List<Quest> listTemplates() {
        return questRepository.findAll();
    }
}
