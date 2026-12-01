package com.smartcart.inventory_service.repository;

import com.smartcart.inventory_service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InventoryRepository
        extends JpaRepository<Inventory, UUID> {
}