package com.smartcart.inventory_service.repository;

import com.smartcart.inventory_service.entity.StockReservationItem;
import com.smartcart.inventory_service.entity.StockReservationItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StockReservationItemRepository
        extends JpaRepository<StockReservationItem, StockReservationItemId> {

    boolean existsByInventory_ProductId(UUID productId);
}