package com.vietseeds.badminton.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VoteRequest(@NotBlank String optionId) {}
