package com.dibimbing.ticketing_api.dto.report;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@AllArgsConstructor
public class ReportSummaryResponse {
    private long totalActiveEvents;
    private long totalTicketsSold;
    private BigDecimal totalRevenue;
    private long totalCancelledTickets;
}
