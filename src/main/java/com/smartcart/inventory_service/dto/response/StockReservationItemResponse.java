package com.smartcart.inventory_service.dto.response;

import java.util.UUID;

public record StockReservationItemResponse(
        UUID productId,
        int quantity
) {
}