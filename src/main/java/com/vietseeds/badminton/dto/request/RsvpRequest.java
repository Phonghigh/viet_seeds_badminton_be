package com.vietseeds.badminton.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RsvpRequest(
        @NotBlank
        @Pattern(regexp = "going|maybe|not_going", message = "status must be going, maybe, or not_going")
        String status
) {}
