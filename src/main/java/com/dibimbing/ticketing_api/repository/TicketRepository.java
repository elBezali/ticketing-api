package com.dibimbing.ticketing_api.repository;

import com.dibimbing.ticketing_api.entity.Ticket;
import com.dibimbing.ticketing_api.entity.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @EntityGraph(attributePaths = {"event", "user"})
    @Query("select t from Ticket t")
    Page<Ticket> findAllWithDetails(Pageable pageable);

    @EntityGraph(attributePaths = {"event", "user"})
    @Query("select t from Ticket t where t.id = :id")
    Optional<Ticket> findByIdWithDetails(@Param("id") Long id);

    Page<Ticket> findByUserId(Long userId, Pageable pageable);

    @Query("select coalesce(sum(t.quantity), 0) from Ticket t where t.event.id = :eventId and t.status = 'BOOKED'")
    int sumBookedQuantityByEventId(@Param("eventId") Long eventId);

    @Query("select coalesce(sum(t.quantity), 0) from Ticket t where t.status = 'BOOKED'")
    long totalTicketsSold();

    @Query("select coalesce(sum(t.totalPrice), 0) from Ticket t where t.status = 'BOOKED'")
    BigDecimal totalRevenue();

    long countByStatus(TicketStatus status);

    @Query("select coalesce(sum(t.quantity), 0) from Ticket t where t.event.id = :eventId and t.status = 'CANCELLED'")
    long totalCancelledByEventId(@Param("eventId") Long eventId);

    @Query("select coalesce(sum(t.quantity), 0) from Ticket t where t.event.id = :eventId and t.status = 'BOOKED'")
    long totalBookedByEventId(@Param("eventId") Long eventId);

    List<Ticket> findByEventId(Long eventId);
}