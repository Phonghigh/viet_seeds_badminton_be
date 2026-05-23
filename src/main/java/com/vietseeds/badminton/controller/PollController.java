package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.request.CreatePollRequest;
import com.vietseeds.badminton.dto.request.VoteRequest;
import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.PollDto;
import com.vietseeds.badminton.service.PollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/polls")
@RequiredArgsConstructor
public class PollController {

    private final PollService pollService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PollDto>>> list(
            @RequestParam String sessionId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(pollService.listBySession(sessionId, playerId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PollDto>> getById(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(pollService.getById(id, playerId)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PollDto>> create(
            @Valid @RequestBody CreatePollRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(pollService.create(req, playerId)));
    }

    @PostMapping("/{id}/vote")
    public ResponseEntity<ApiResponse<Void>> vote(
            @PathVariable String id,
            @Valid @RequestBody VoteRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        ApiResponse.XpGain xp = pollService.vote(id, req, playerId);
        return ResponseEntity.ok(ApiResponse.<Void>builder().xp(xp).build());
    }

    @DeleteMapping("/{id}/vote")
    public ResponseEntity<Void> removeVote(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        pollService.removeVote(id, playerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PollDto>> close(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(pollService.close(id, playerId)));
    }
}
