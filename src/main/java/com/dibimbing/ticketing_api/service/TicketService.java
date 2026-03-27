package com.dibimbing.ticketing_api.service;

import com.dibimbing.ticketing_api.dto.common.PagedResponse;
import com.dibimbing.ticketing_api.dto.ticket.TicketCreateRequest;
import com.dibimbing.ticketing_api.dto.ticket.TicketResponse;
import com.dibimbing.ticketing_api.entity.Event;
import com.dibimbing.ticketing_api.entity.Ticket;
import com.dibimbing.ticketing_api.entity.User;
import com.dibimbing.ticketing_api.entity.enums.EventStatus;
import com.dibimbing.ticketing_api.entity.enums.TicketStatus;
import com.dibimbing.ticketing_api.exception.BadRequestException;
import com.dibimbing.ticketing_api.exception.ForbiddenException;
import com.dibimbing.ticketing_api.exception.NotFoundException;
import com.dibimbing.ticketing_api.repository.EventRepository;
import com.dibimbing.ticketing_api.repository.TicketRepository;
import com.dibimbing.ticketing_api.repository.UserRepository;
import com.dibimbing.ticketing_api.security.CustomUserDetails;
import com.dibimbing.ticketing_api.util.PageUtil;
import com.dibimbing.ticketing_api.util.TicketCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public PagedResponse<TicketResponse> getAll(CustomUserDetails currentUser, int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "bookedAt"));
        boolean admin = currentUser.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        Page<Ticket> result = admin ? ticketRepository.findAllWithDetails(pageable) : ticketRepository.findByUserId(currentUser.getId(), pageable);
        return PagedResponse.<TicketResponse>builder()
                .items(result.getContent().stream().map(this::toResponse).toList())
                .meta(PageUtil.fromPage(result))
                .build();
    }

    public TicketResponse getById(Long id, CustomUserDetails currentUser) {
        Ticket ticket = findTicket(id);
        validateOwnership(ticket, currentUser);
        return toResponse(ticket);
    }

    @Transactional
    public TicketResponse create(TicketCreateRequest request, CustomUserDetails currentUser) {
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new NotFoundException("Event not found"));

        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new BadRequestException("Only active events can be booked");
        }

        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Past event cannot be booked");
        }

        int booked = ticketRepository.sumBookedQuantityByEventId(event.getId());
        int available = event.getCapacity() - booked;
        if (request.getQuantity() > available) {
            throw new BadRequestException("Event capacity is not enough for this booking");
        }

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Ticket ticket = new Ticket();
        ticket.setTicketCode(TicketCodeGenerator.generate());
        ticket.setEvent(event);
        ticket.setUser(user);
        ticket.setQuantity(request.getQuantity());
        ticket.setUnitPrice(event.getTicketPrice());
        ticket.setTotalPrice(event.getTicketPrice().multiply(java.math.BigDecimal.valueOf(request.getQuantity())));
        ticket.setStatus(TicketStatus.BOOKED);
        ticket.setBookedAt(LocalDateTime.now());
        return toResponse(ticketRepository.save(ticket));
    }

    @Transactional
    public TicketResponse cancel(Long id, CustomUserDetails currentUser) {
        Ticket ticket = findTicket(id);
        validateOwnership(ticket, currentUser);

        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new BadRequestException("Ticket already cancelled");
        }

        if (ticket.getEvent().getEventDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Ticket for event that has started cannot be cancelled");
        }

        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setCancelledAt(LocalDateTime.now());
        return toResponse(ticketRepository.save(ticket));
    }

    private Ticket findTicket(Long id) {
        return ticketRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
    }

    private void validateOwnership(Ticket ticket, CustomUserDetails currentUser) {
        boolean admin = currentUser.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!admin && !ticket.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only access your own ticket");
        }
    }

    private TicketResponse toResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .ticketCode(ticket.getTicketCode())
                .eventId(ticket.getEvent().getId())
                .eventName(ticket.getEvent().getName())
                .userId(ticket.getUser().getId())
                .userName(ticket.getUser().getFullName())
                .quantity(ticket.getQuantity())
                .unitPrice(ticket.getUnitPrice())
                .totalPrice(ticket.getTotalPrice())
                .status(ticket.getStatus())
                .bookedAt(ticket.getBookedAt())
                .cancelledAt(ticket.getCancelledAt())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .build();
    }
}
