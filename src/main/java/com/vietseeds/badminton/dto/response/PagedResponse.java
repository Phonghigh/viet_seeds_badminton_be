package com.vietseeds.badminton.dto.response;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Builder
public class PagedResponse<T> {

    private List<T> data;
    private Meta meta;

    public static <T> PagedResponse<T> from(Page<T> page) {
        return PagedResponse.<T>builder()
                .data(page.getContent())
                .meta(new Meta(page.getTotalElements(), page.getNumber() + 1, page.getSize()))
                .build();
    }

    public record Meta(long total, int page, int limit) {}
}
