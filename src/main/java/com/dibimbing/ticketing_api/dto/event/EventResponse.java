package com.dibimbing.ticketing_api.dto.event;

import com.dibimbing.ticketing_api.entity.enums.EventStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class EventResponse {
    private Long id;
    private String name;
    private String description;
    private String category;
    private String location;
    private LocalDateTime eventDate;
    private Integer capacity;
    private Integer ticketsSold;
    private Integer availableSeats;
    private BigDecimal ticketPrice;
    private EventStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
