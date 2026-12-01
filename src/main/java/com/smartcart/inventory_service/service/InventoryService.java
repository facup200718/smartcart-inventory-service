package com.smartcart.inventory_service.service;

import com.smartcart.inventory_service.dto.request.UpdateInventoryRequest;
import com.smartcart.inventory_service.dto.response.InventoryResponse;
import com.smartcart.inventory_service.entity.Inventory;
import com.smartcart.inventory_service.exception.InventoryNotFoundException;
import com.smartcart.inventory_service.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public InventoryResponse createInventory(UUID productId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }

        if (inventoryRepository.existsById(productId)) {
            throw new IllegalStateException(
                    "Inventory already exists for product: " + productId
            );
        }

        Inventory inventory = new Inventory(productId, quantity);

        return toResponse(inventoryRepository.save(inventory));
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(UUID productId) {
        return toResponse(findInventory(productId));
    }

    public InventoryResponse addStock(
            UUID productId,
            UpdateInventoryRequest request
    ) {
        Inventory inventory = findInventory(productId);
        inventory.addStock(request.quantity());

        return toResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponse removeStock(
            UUID productId,
            UpdateInventoryRequest request
    ) {
        Inventory inventory = findInventory(productId);
        inventory.removeStock(request.quantity());

        return toResponse(inventoryRepository.save(inventory));
    }

    private Inventory findInventory(UUID productId) {
        return inventoryRepository.findById(productId)
                .orElseThrow(() -> new InventoryNotFoundException(productId));
    }

    private InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getProductId(),
                inventory.getTotalQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }
}