package com.dibimbing.ticketing_api.dto.event;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class EventUpdateRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotBlank
    @Size(max = 100)
    private String category;

    @NotBlank
    @Size(max = 150)
    private String location;

    @NotNull
    @Future
    private LocalDateTime eventDate;

    @NotNull
    @Min(1)
    private Integer capacity;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal ticketPrice;
}
