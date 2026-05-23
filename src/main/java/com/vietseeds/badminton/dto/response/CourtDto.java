package com.vietseeds.badminton.dto.response;

import com.vietseeds.badminton.entity.Court;

public record CourtDto(String id, String name, String shortName, String area, Integer price) {

    public static CourtDto from(Court c) {
        return new CourtDto(c.getId(), c.getName(), c.getShortName(), c.getArea(), c.getPrice());
    }
}
