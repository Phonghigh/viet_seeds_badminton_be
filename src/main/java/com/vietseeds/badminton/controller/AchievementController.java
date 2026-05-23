package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.response.AchievementDto;
import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/achievements")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AchievementDto>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(achievementService.listAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AchievementDto>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(achievementService.getById(id)));
    }

    @PostMapping("/{id}/award")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> award(
            @PathVariable String id,
            @RequestBody Map<String, Long> body
    ) {
        achievementService.award(id, body.get("playerId"));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
