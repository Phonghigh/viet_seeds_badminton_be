package com.vietseeds.badminton.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record CreatePollRequest(
        @NotBlank String sessionId,
        @NotBlank @Pattern(regexp = "court|time") String type,
        @NotBlank String question,
        Integer xpReward,
        @NotEmpty List<OptionInput> options
) {
    public record OptionInput(String label, String courtId, String timeSlot) {}
}
