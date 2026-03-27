package com.dibimbing.ticketing_api.controller;

import com.dibimbing.ticketing_api.constant.ApiPath;
import com.dibimbing.ticketing_api.dto.common.ApiResponse;
import com.dibimbing.ticketing_api.dto.common.PagedResponse;
import com.dibimbing.ticketing_api.dto.event.EventCreateRequest;
import com.dibimbing.ticketing_api.dto.event.EventResponse;
import com.dibimbing.ticketing_api.dto.event.EventUpdateRequest;
import com.dibimbing.ticketing_api.entity.enums.EventStatus;
import com.dibimbing.ticketing_api.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPath.EVENTS)
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) EventStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.<PagedResponse<EventResponse>>builder()
                .message("Events fetched successfully")
                .data(eventService.getAll(search, category, status, page, limit))
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<EventResponse>builder()
                .message("Event fetched successfully")
                .data(eventService.getById(id))
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EventResponse>> create(@Valid @RequestBody EventCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.<EventResponse>builder()
                .message("Event created successfully")
                .data(eventService.create(request))
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> update(@PathVariable Long id, @Valid @RequestBody EventUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.<EventResponse>builder()
                .message("Event updated successfully")
                .data(eventService.update(id, request))
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.ok(ApiResponse.builder()
                .message("Event deleted successfully")
                .data(null)
                .build());
    }
}
