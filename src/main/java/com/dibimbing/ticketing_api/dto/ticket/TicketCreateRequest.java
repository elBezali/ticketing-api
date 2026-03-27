package com.dibimbing.ticketing_api.dto.ticket;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketCreateRequest {

    @NotNull
    private Long eventId;

    @NotNull
    @Min(1)
    private Integer quantity;
}
