package com.smartcart.inventory_service.dto.response;

import com.smartcart.inventory_service.entity.ReservationStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record StockReservationResponse(
        UUID id,
        UUID orderId,
        ReservationStatus status,
        Instant expiresAt,
        List<StockReservationItemResponse> items
) {
}