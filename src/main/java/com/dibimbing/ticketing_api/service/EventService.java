package com.dibimbing.ticketing_api.service;

import com.dibimbing.ticketing_api.dto.common.PagedResponse;
import com.dibimbing.ticketing_api.dto.event.EventCreateRequest;
import com.dibimbing.ticketing_api.dto.event.EventResponse;
import com.dibimbing.ticketing_api.dto.event.EventUpdateRequest;
import com.dibimbing.ticketing_api.entity.Event;
import com.dibimbing.ticketing_api.entity.enums.EventStatus;
import com.dibimbing.ticketing_api.exception.BadRequestException;
import com.dibimbing.ticketing_api.exception.NotFoundException;
import com.dibimbing.ticketing_api.repository.EventRepository;
import com.dibimbing.ticketing_api.repository.TicketRepository;
import com.dibimbing.ticketing_api.util.PageUtil;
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
public class EventService {

    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;

    public PagedResponse<EventResponse> getAll(String search, String category, EventStatus status, int page, int limit) {
        Pageable pageable = PageRequest.of(Math.max(page - 1, 0), limit, Sort.by(Sort.Direction.DESC, "eventDate"));
        Page<Event> result = status == null
                ? eventRepository.findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCase(defaultValue(search), defaultValue(category), pageable)
                : eventRepository.findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndStatus(defaultValue(search), defaultValue(category), status, pageable);

        return PagedResponse.<EventResponse>builder()
                .items(result.getContent().stream().map(this::toResponse).toList())
                .meta(PageUtil.fromPage(result))
                .build();
    }

    public EventResponse getById(Long id) {
        return toResponse(findEvent(id));
    }

    @Transactional
    public EventResponse create(EventCreateRequest request) {
        if (eventRepository.existsByName(request.getName())) {
            throw new BadRequestException("Event name must be unique");
        }

        Event event = new Event();
        applyRequest(event, request.getName(), request.getDescription(), request.getCategory(), request.getLocation(), request.getEventDate(), request.getCapacity(), request.getTicketPrice());
        event.setStatus(EventStatus.ACTIVE);
        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public EventResponse update(Long id, EventUpdateRequest request) {
        Event event = findEvent(id);

        if (event.getEventDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Event that has started cannot be updated");
        }

        if (eventRepository.existsByNameAndIdNot(request.getName(), id)) {
            throw new BadRequestException("Event name must be unique");
        }

        int booked = ticketRepository.sumBookedQuantityByEventId(id);
        if (request.getCapacity() < booked) {
            throw new BadRequestException("Capacity cannot be lower than booked tickets");
        }

        applyRequest(event, request.getName(), request.getDescription(), request.getCategory(), request.getLocation(), request.getEventDate(), request.getCapacity(), request.getTicketPrice());
        event.setStatus(resolveStatus(request.getEventDate()));
        return toResponse(eventRepository.save(event));
    }

    @Transactional
    public void delete(Long id) {
        Event event = findEvent(id);
        int sold = ticketRepository.sumBookedQuantityByEventId(id);
        if (sold > 0) {
            throw new BadRequestException("Event with sold tickets cannot be deleted");
        }
        eventRepository.delete(event);
    }

    private Event findEvent(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Event not found"));
    }

    private void applyRequest(Event event, String name, String description, String category, String location,
                              LocalDateTime eventDate, Integer capacity, java.math.BigDecimal ticketPrice) {
        event.setName(name);
        event.setDescription(description);
        event.setCategory(category);
        event.setLocation(location);
        event.setEventDate(eventDate);
        event.setCapacity(capacity);
        event.setTicketPrice(ticketPrice);
        event.setStatus(resolveStatus(eventDate));
    }

    private EventStatus resolveStatus(LocalDateTime eventDate) {
        return eventDate.isAfter(LocalDateTime.now()) ? EventStatus.ACTIVE : EventStatus.ONGOING;
    }

    private EventResponse toResponse(Event event) {
        int sold = ticketRepository.sumBookedQuantityByEventId(event.getId());
        return EventResponse.builder()
                .id(event.getId())
                .name(event.getName())
                .description(event.getDescription())
                .category(event.getCategory())
                .location(event.getLocation())
                .eventDate(event.getEventDate())
                .capacity(event.getCapacity())
                .ticketsSold(sold)
                .availableSeats(Math.max(event.getCapacity() - sold, 0))
                .ticketPrice(event.getTicketPrice())
                .status(event.getStatus())
                .createdAt(event.getCreatedAt())
                .updatedAt(event.getUpdatedAt())
                .build();
    }

    private String defaultValue(String value) {
        return value == null ? "" : value;
    }
}
