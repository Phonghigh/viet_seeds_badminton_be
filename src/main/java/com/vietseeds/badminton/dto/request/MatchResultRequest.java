package com.vietseeds.badminton.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MatchResultRequest(
        @NotNull @Min(0) Integer score1,
        @NotNull @Min(0) Integer score2
) {}
