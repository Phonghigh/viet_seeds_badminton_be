package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.request.CreateSessionRequest;
import com.vietseeds.badminton.dto.request.MatchResultRequest;
import com.vietseeds.badminton.dto.request.RsvpRequest;
import com.vietseeds.badminton.dto.request.UpdateCostsRequest;
import com.vietseeds.badminton.dto.response.*;
import com.vietseeds.badminton.entity.Session;
import com.vietseeds.badminton.service.MatchService;
import com.vietseeds.badminton.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;
    private final MatchService matchService;

    @GetMapping
    public ResponseEntity<PagedResponse<SessionDto>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String courtId,
            @RequestParam(required = false) Long playerId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        Session.Status s = status != null ? Session.Status.valueOf(status.toUpperCase()) : null;
        var pageable = PageRequest.of(page - 1, limit, Sort.by("date").descending());
        return ResponseEntity.ok(PagedResponse.from(sessionService.list(s, courtId, playerId, pageable)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SessionDto>> create(@Valid @RequestBody CreateSessionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(sessionService.create(req)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionDto>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(sessionService.getById(id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        sessionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/rsvp")
    public ResponseEntity<ApiResponse<Void>> rsvp(
            @PathVariable String id,
            @Valid @RequestBody RsvpRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        ApiResponse.XpGain xp = sessionService.rsvp(id, playerId, req);
        return ResponseEntity.ok(ApiResponse.<Void>builder().xp(xp).build());
    }

    @DeleteMapping("/{id}/rsvp")
    public ResponseEntity<Void> removeRsvp(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        sessionService.removeRsvp(id, playerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/matches")
    public ResponseEntity<ApiResponse<List<MatchDto>>> getMatches(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(matchService.getMatches(id)));
    }

    @PostMapping("/{id}/matches")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<MatchDto>>> generateMatches(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(matchService.generatePairings(id)));
    }

    @PatchMapping("/{sessionId}/matches/{matchId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> recordResult(
            @PathVariable String sessionId,
            @PathVariable String matchId,
            @Valid @RequestBody MatchResultRequest req,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Long currentId = Long.parseLong(userDetails.getUsername());
        ApiResponse.XpGain xp = matchService.recordResult(sessionId, matchId, req, currentId);
        return ResponseEntity.ok(ApiResponse.<Void>builder().xp(xp).build());
    }

    @GetMapping("/{id}/costs")
    public ResponseEntity<ApiResponse<CostDto>> getCosts(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(sessionService.getCosts(id)));
    }

    @PatchMapping("/{id}/costs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CostDto>> updateCosts(
            @PathVariable String id,
            @Valid @RequestBody UpdateCostsRequest req
    ) {
        return ResponseEntity.ok(ApiResponse.ok(sessionService.updateCosts(id, req)));
    }
}
