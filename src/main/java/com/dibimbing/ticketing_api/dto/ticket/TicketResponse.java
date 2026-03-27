package com.dibimbing.ticketing_api.dto.ticket;

import com.dibimbing.ticketing_api.entity.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class TicketResponse {
    private Long id;
    private String ticketCode;
    private Long eventId;
    private String eventName;
    private Long userId;
    private String userName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private TicketStatus status;
    private LocalDateTime bookedAt;
    private LocalDateTime cancelledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
