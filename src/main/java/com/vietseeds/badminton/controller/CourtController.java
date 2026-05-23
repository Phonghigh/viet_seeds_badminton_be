package com.vietseeds.badminton.controller;

import com.vietseeds.badminton.dto.response.ApiResponse;
import com.vietseeds.badminton.dto.response.CourtDto;
import com.vietseeds.badminton.entity.Court;
import com.vietseeds.badminton.service.CourtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/courts")
@RequiredArgsConstructor
public class CourtController {

    private final CourtService courtService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CourtDto>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(courtService.listAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourtDto>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(courtService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CourtDto>> create(@RequestBody Map<String, Object> body) {
        Court court = Court.builder()
                .id((String) body.get("id"))
                .name((String) body.get("name"))
                .shortName((String) body.get("shortName"))
                .area((String) body.get("area"))
                .price((Integer) body.get("price"))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(courtService.create(court)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CourtDto>> update(
            @PathVariable String id,
            @RequestBody Map<String, Object> body
    ) {
        return ResponseEntity.ok(ApiResponse.ok(courtService.update(
                id,
                (String) body.get("name"),
                (String) body.get("shortName"),
                (String) body.get("area"),
                body.get("price") != null ? (Integer) body.get("price") : null
        )));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        courtService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
