package com.smartcart.inventory_service.controller;

import com.smartcart.inventory_service.dto.request.UpdateInventoryRequest;
import com.smartcart.inventory_service.dto.response.InventoryResponse;
import com.smartcart.inventory_service.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/{productId}")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse createInventory(
            @PathVariable UUID productId,
            @RequestBody @Valid UpdateInventoryRequest request
    ) {
        return inventoryService.createInventory(
                productId,
                request.quantity()
        );
    }

    @GetMapping("/{productId}")
    public InventoryResponse getInventory(
            @PathVariable UUID productId
    ) {
        return inventoryService.getInventory(productId);
    }

    @PatchMapping("/{productId}/add")
    public InventoryResponse addStock(
            @PathVariable UUID productId,
            @RequestBody @Valid UpdateInventoryRequest request
    ) {
        return inventoryService.addStock(productId, request);
    }

    @PatchMapping("/{productId}/remove")
    public InventoryResponse removeStock(
            @PathVariable UUID productId,
            @RequestBody @Valid UpdateInventoryRequest request
    ) {
        return inventoryService.removeStock(productId, request);
    }
}