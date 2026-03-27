package com.dibimbing.ticketing_api.repository;

import com.dibimbing.ticketing_api.entity.Event;
import com.dibimbing.ticketing_api.entity.enums.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
    Optional<Event> findByIdAndStatusNot(Long id, EventStatus status);

    Page<Event> findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCaseAndStatus(
            String name,
            String category,
            EventStatus status,
            Pageable pageable
    );

    Page<Event> findByNameContainingIgnoreCaseAndCategoryContainingIgnoreCase(
            String name,
            String category,
            Pageable pageable
    );

    long countByStatus(EventStatus status);
    long countByEventDateAfter(LocalDateTime dateTime);
}
