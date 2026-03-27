package com.dibimbing.ticketing_api.controller;

import com.dibimbing.ticketing_api.constant.ApiPath;
import com.dibimbing.ticketing_api.dto.common.ApiResponse;
import com.dibimbing.ticketing_api.dto.common.PagedResponse;
import com.dibimbing.ticketing_api.dto.ticket.TicketCreateRequest;
import com.dibimbing.ticketing_api.dto.ticket.TicketResponse;
import com.dibimbing.ticketing_api.security.CustomUserDetails;
import com.dibimbing.ticketing_api.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPath.TICKETS)
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<TicketResponse>>> getAll(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.<PagedResponse<TicketResponse>>builder()
                .message("Tickets fetched successfully")
                .data(ticketService.getAll(user, page, limit))
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TicketResponse>> create(
            @Valid @RequestBody TicketCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity.ok(ApiResponse.<TicketResponse>builder()
                .message("Ticket booked successfully")
                .data(ticketService.create(request, user))
                .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponse>> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity.ok(ApiResponse.<TicketResponse>builder()
                .message("Ticket fetched successfully")
                .data(ticketService.getById(id, user))
                .build());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponse>> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity.ok(ApiResponse.<TicketResponse>builder()
                .message("Ticket cancelled successfully")
                .data(ticketService.cancel(id, user))
                .build());
    }
}
