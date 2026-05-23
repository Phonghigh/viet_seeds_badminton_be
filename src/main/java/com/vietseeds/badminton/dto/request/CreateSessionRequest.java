package com.vietseeds.badminton.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateSessionRequest(
        @NotBlank String title,
        @NotNull LocalDate date,
        @NotNull LocalTime startTime,
        LocalTime endTime,
        @NotBlank String courtId,
        @Positive Integer capacity
) {}
