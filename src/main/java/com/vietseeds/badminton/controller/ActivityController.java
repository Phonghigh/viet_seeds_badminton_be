package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.response.ActivityItemDto;
import com.vietseeds.badminton.dto.response.PagedResponse;
import com.vietseeds.badminton.entity.ActivityItem;
import com.vietseeds.badminton.repository.ActivityItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityItemRepository activityItemRepository;

    @GetMapping
    public ResponseEntity<PagedResponse<ActivityItemDto>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String sessionId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        var pageable = PageRequest.of(page - 1, limit, Sort.by("createdAt").descending());
        Page<ActivityItemDto> result;

        if (type != null && sessionId != null) {
            result = activityItemRepository
                    .findBySessionId(sessionId, pageable)
                    .map(ActivityItemDto::from);
        } else if (type != null) {
            ActivityItem.Type t = ActivityItem.Type.valueOf(type.toUpperCase());
            result = activityItemRepository.findByType(t, pageable).map(ActivityItemDto::from);
        } else if (sessionId != null) {
            result = activityItemRepository.findBySessionId(sessionId, pageable).map(ActivityItemDto::from);
        } else {
            result = activityItemRepository.findAll(pageable).map(ActivityItemDto::from);
        }

        return ResponseEntity.ok(PagedResponse.from(result));
    }
}
