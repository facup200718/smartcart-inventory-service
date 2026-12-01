package com.smartcart.inventory_service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(
        UUID productId,
        int totalQuantity,
        int reservedQuantity,
        int availableQuantity,
        Instant createdAt,
        Instant updatedAt
) {
}