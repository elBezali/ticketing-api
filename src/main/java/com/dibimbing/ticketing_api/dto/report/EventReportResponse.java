package com.dibimbing.ticketing_api.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class EventReportResponse {
    private Long eventId;
    private String eventName;
    private LocalDateTime eventDate;
    private Integer capacity;
    private long ticketsSold;
    private long ticketsCancelled;
    private long remainingSeats;
    private BigDecimal revenue;
}
