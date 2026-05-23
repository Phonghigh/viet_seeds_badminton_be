package com.vietseeds.badminton.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private T data;
    private XpGain xp;
    private ErrorPayload error;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder().data(data).build();
    }

    public static <T> ApiResponse<T> ok(T data, XpGain xp) {
        return ApiResponse.<T>builder().data(data).xp(xp).build();
    }

    public static <T> ApiResponse<T> error(String code, String message, String field) {
        return ApiResponse.<T>builder()
                .error(new ErrorPayload(code, message, field))
                .build();
    }

    public record ErrorPayload(String code, String message, String field) {}

    public record XpGain(int earned, int newTotal, int newLevel, boolean leveledUp) {}
}
