package com.smartcart.inventory_service.repository;

import com.smartcart.inventory_service.entity.ReservationStatus;
import com.smartcart.inventory_service.entity.StockReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, UUID> {

    Optional<StockReservation> findByOrderId(UUID orderId);

    List<StockReservation> findAllByStatusAndExpiresAtBefore(
            ReservationStatus status,
            Instant expirationTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM StockReservation r
        WHERE r.id = :reservationId
        """)
    Optional<StockReservation> findByIdForUpdate(
            @Param("reservationId") UUID reservationId
    );
}