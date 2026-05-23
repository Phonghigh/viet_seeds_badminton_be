package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.PagedResponse;
import com.vietseeds.badminton.dto.response.PlayerDto;
import com.vietseeds.badminton.entity.ClubSettings;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.ClubSettingsRepository;
import com.vietseeds.badminton.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final PlayerRepository playerRepository;
    private final ClubSettingsRepository settingsRepository;

    @GetMapping("/users")
    public ResponseEntity<PagedResponse<PlayerDto>> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int limit
    ) {
        var pageable = PageRequest.of(page - 1, limit);
        return ResponseEntity.ok(PagedResponse.from(playerRepository.findAll(pageable).map(PlayerDto::from)));
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<ApiResponse<PlayerDto>> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Player not found"));

        if (body.containsKey("role")) {
            player.setRole(Player.Role.valueOf(((String) body.get("role")).toUpperCase()));
        }
        if (body.containsKey("xp")) {
            player.setXp((Integer) body.get("xp"));
        }

        return ResponseEntity.ok(ApiResponse.ok(PlayerDto.from(playerRepository.save(player))));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        playerRepository.findById(id).orElseThrow(() -> AppException.notFound("Player not found"));
        playerRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<ClubSettings>> getSettings() {
        ClubSettings settings = settingsRepository.findById(1L)
                .orElse(ClubSettings.builder().id(1L).build());
        return ResponseEntity.ok(ApiResponse.ok(settings));
    }

    @PatchMapping("/settings")
    public ResponseEntity<ApiResponse<ClubSettings>> updateSettings(@RequestBody Map<String, Object> body) {
        ClubSettings settings = settingsRepository.findById(1L)
                .orElse(ClubSettings.builder().id(1L).build());

        if (body.containsKey("clubName")) settings.setClubName((String) body.get("clubName"));
        if (body.containsKey("defaultCapacity")) settings.setDefaultCapacity((Integer) body.get("defaultCapacity"));
        if (body.containsKey("shuttleUnitPrice")) settings.setShuttleUnitPrice((Integer) body.get("shuttleUnitPrice"));
        if (body.containsKey("xpPerWin")) settings.setXpPerWin((Integer) body.get("xpPerWin"));
        if (body.containsKey("xpPerAttendance")) settings.setXpPerAttendance((Integer) body.get("xpPerAttendance"));
        if (body.containsKey("xpPerVote")) settings.setXpPerVote((Integer) body.get("xpPerVote"));

        return ResponseEntity.ok(ApiResponse.ok(settingsRepository.save(settings)));
    }
}
