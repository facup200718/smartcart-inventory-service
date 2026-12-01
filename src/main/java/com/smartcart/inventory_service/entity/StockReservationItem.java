package com.smartcart.inventory_service.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stock_reservation_items")
public class StockReservationItem {

    @EmbeddedId
    private StockReservationItemId id;

    @MapsId("reservationId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false)
    private StockReservation reservation;

    @MapsId("productId")
    @ManyToOne(fetch = FetchType.LAZY)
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
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        this.reservation = reservation;
        this.inventory = inventory;
        this.quantity = quantity;
        this.id = new StockReservationItemId(
                reservation.getId(),
                inventory.getProductId()
        );
    }

    public StockReservationItemId getId() {
        return id;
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