package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.request.LoginRequest;
import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.AuthResponse;
import com.vietseeds.badminton.dto.response.PlayerDto;
import com.vietseeds.badminton.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(authService.login(req)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<PlayerDto>> me(@AuthenticationPrincipal UserDetails userDetails) {
        Long playerId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(PlayerDto.from(authService.getPlayerById(playerId))));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        // stateless — client discards token
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
