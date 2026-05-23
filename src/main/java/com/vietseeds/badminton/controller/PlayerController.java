package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.request.UpdatePlayerRequest;
import com.vietseeds.badminton.dto.response.*;
import com.vietseeds.badminton.service.ActivityService;
import com.vietseeds.badminton.service.PlayerService;
import com.vietseeds.badminton.service.QuestService;
import com.vietseeds.badminton.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;
    private final QuestService questService;

    @GetMapping
    public ResponseEntity<PagedResponse<PlayerDto>> list(
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String role,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        Pageable pageable = PageRequest.of(page - 1, limit);
        return ResponseEntity.ok(PagedResponse.from(playerService.listPlayers(sort, role, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlayerDto>> getPlayer(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(playerService.getPlayer(id)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<PlayerDto>> update(
            @PathVariable Long id,
            @RequestBody UpdatePlayerRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long currentId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(playerService.updatePlayer(id, currentId, req)));
    }

    @GetMapping("/{id}/achievements")
    public ResponseEntity<ApiResponse<List<AchievementDto>>> achievements(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(playerService.getPlayerAchievements(id)));
    }

    @GetMapping("/{id}/quests")
    public ResponseEntity<ApiResponse<List<QuestDto>>> quests(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(questService.getActiveQuestsForPlayer(id)));
    }
}
