package com.vietseeds.badminton.service;

import com.vietseeds.badminton.dto.request.LoginRequest;
import com.vietseeds.badminton.dto.response.AuthResponse;
import com.vietseeds.badminton.dto.response.PlayerDto;
import com.vietseeds.badminton.entity.Player;
import com.vietseeds.badminton.exception.AppException;
import com.vietseeds.badminton.repository.PlayerRepository;
import com.vietseeds.badminton.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PlayerRepository playerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest req) {
        Player player = playerRepository.findByEmail(req.email())
                .orElseThrow(() -> new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED",
                        "Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), player.getPassword())) {
            throw new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Invalid email or password");
        }

        String accessToken = jwtUtil.generateAccessToken(player.getId(), player.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(player.getId());

        return new AuthResponse(accessToken, refreshToken, PlayerDto.from(player));
    }

    public Player getPlayerById(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Player not found"));
    }
}
