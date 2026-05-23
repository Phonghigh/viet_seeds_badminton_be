package com.vietseeds.badminton.dto.response;

public record AuthResponse(String accessToken, String refreshToken, PlayerDto player) {}
