package com.dibimbing.ticketing_api.service;

import com.dibimbing.ticketing_api.dto.report.EventReportResponse;
import com.dibimbing.ticketing_api.dto.report.ReportSummaryResponse;
import com.dibimbing.ticketing_api.entity.Event;
import com.dibimbing.ticketing_api.entity.enums.EventStatus;
import com.dibimbing.ticketing_api.entity.enums.TicketStatus;
import com.dibimbing.ticketing_api.exception.NotFoundException;
import com.dibimbing.ticketing_api.repository.EventRepository;
import com.dibimbing.ticketing_api.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public ReportSummaryResponse getSummary() {
        BigDecimal totalRevenue = ticketRepository.totalRevenue();
        return ReportSummaryResponse.builder()
                .totalActiveEvents(eventRepository.countByStatus(EventStatus.ACTIVE))
                .totalTicketsSold(ticketRepository.totalTicketsSold())
                .totalRevenue(totalRevenue == null ? BigDecimal.ZERO : totalRevenue)
                .totalCancelledTickets(ticketRepository.countByStatus(TicketStatus.CANCELLED))
                .build();
    }

    public EventReportResponse getEventReport(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found"));

        long sold = ticketRepository.totalBookedByEventId(eventId);
        long cancelled = ticketRepository.totalCancelledByEventId(eventId);
        BigDecimal revenue = event.getTicketPrice().multiply(BigDecimal.valueOf(sold));

        return EventReportResponse.builder()
                .eventId(event.getId())
                .eventName(event.getName())
                .eventDate(event.getEventDate())
                .capacity(event.getCapacity())
                .ticketsSold(sold)
                .ticketsCancelled(cancelled)
                .remainingSeats(event.getCapacity() - sold)
                .revenue(revenue)
                .build();
    }
}
