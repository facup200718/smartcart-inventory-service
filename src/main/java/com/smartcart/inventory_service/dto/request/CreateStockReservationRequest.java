package com.smartcart.inventory_service.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateStockReservationRequest(
        @NotNull UUID orderId,
        @NotEmpty List<@Valid ReservationItemRequest> items
) {
}