package com.smartcart.inventory_service.service;

import com.smartcart.inventory_service.dto.request.UpdateInventoryRequest;
import com.smartcart.inventory_service.dto.response.InventoryResponse;
import com.smartcart.inventory_service.entity.Inventory;
import com.smartcart.inventory_service.exception.InventoryNotFoundException;
import com.smartcart.inventory_service.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void createInventoryShouldPersistInventory() {
        UUID productId = UUID.randomUUID();

        when(inventoryRepository.existsById(productId))
                .thenReturn(false);

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response =
                inventoryService.createInventory(productId, 20);

        assertEquals(productId, response.productId());
        assertEquals(20, response.totalQuantity());
        assertEquals(0, response.reservedQuantity());
        assertEquals(20, response.availableQuantity());

        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void createInventoryShouldRejectNegativeQuantity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.createInventory(
                        UUID.randomUUID(), -1
                )
        );

        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void getInventoryShouldReturnExistingInventory() {
        UUID productId = UUID.randomUUID();
        Inventory inventory = new Inventory(productId, 20);

        when(inventoryRepository.findById(productId))
                .thenReturn(Optional.of(inventory));

        InventoryResponse response =
                inventoryService.getInventory(productId);

        assertEquals(20, response.availableQuantity());
    }

    @Test
    void getInventoryShouldThrowWhenInventoryDoesNotExist() {
        UUID productId = UUID.randomUUID();

        when(inventoryRepository.findById(productId))
                .thenReturn(Optional.empty());

        assertThrows(
                InventoryNotFoundException.class,
                () -> inventoryService.getInventory(productId)
        );
    }

    @Test
    void addStockShouldIncreaseTotalQuantity() {
        UUID productId = UUID.randomUUID();
        Inventory inventory = new Inventory(productId, 20);

        when(inventoryRepository.findById(productId))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response = inventoryService.addStock(
                productId,
                new UpdateInventoryRequest(10)
        );

        assertEquals(30, response.totalQuantity());
        assertEquals(30, response.availableQuantity());
    }

    @Test
    void removeStockShouldDecreaseTotalQuantity() {
        UUID productId = UUID.randomUUID();
        Inventory inventory = new Inventory(productId, 20);

        when(inventoryRepository.findById(productId))
                .thenReturn(Optional.of(inventory));

        when(inventoryRepository.save(any(Inventory.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryResponse response = inventoryService.removeStock(
                productId,
                new UpdateInventoryRequest(5)
        );

        assertEquals(15, response.totalQuantity());
        assertEquals(15, response.availableQuantity());
    }

    @Test
    void removeStockShouldRejectInsufficientAvailableStock() {
        UUID productId = UUID.randomUUID();
        Inventory inventory = new Inventory(productId, 5);

        when(inventoryRepository.findById(productId))
                .thenReturn(Optional.of(inventory));

        assertThrows(
                IllegalStateException.class,
                () -> inventoryService.removeStock(
                        productId,
                        new UpdateInventoryRequest(6)
                )
        );

        verify(inventoryRepository, never()).save(any());
    }
}