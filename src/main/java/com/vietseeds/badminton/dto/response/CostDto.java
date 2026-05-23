package com.vietseeds.badminton.dto.response;

public record CostDto(
        int courtFee,
        int shuttleFee,
        int extras,
        int total,
        int perPlayer,
        int shuttlesUsed,
        int shuttleUnitPrice
) {}
