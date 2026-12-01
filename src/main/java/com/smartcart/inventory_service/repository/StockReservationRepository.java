package com.smartcart.inventory_service.repository;

import com.smartcart.inventory_service.entity.ReservationStatus;
import com.smartcart.inventory_service.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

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
}