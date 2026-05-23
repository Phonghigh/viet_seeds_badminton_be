package com.vietseeds.badminton.dto.request;

import jakarta.validation.constraints.Min;

public record UpdateCostsRequest(
        @Min(0) Integer shuttlesUsed,
        @Min(0) Integer extras
) {}
