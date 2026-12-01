package com.smartcart.inventory_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_reservation_items")
@IdClass(StockReservationItemId.class)
public class StockReservationItem {

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private StockReservation reservation;

    @Id
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Inventory inventory;

    @Column(nullable = false)
    private int quantity;

    protected StockReservationItem() {
    }

    public StockReservationItem(
            StockReservation reservation,
            Inventory inventory,
            int quantity
    ) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        this.reservation = reservation;
        this.inventory = inventory;
        this.quantity = quantity;
    }

    public StockReservation getReservation() {
        return reservation;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public int getQuantity() {
        return quantity;
    }
}