package com.smartcart.inventory_service.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "stock_reservations")
public class StockReservation {

    @Id
    private UUID id;

    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "reservation",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<StockReservationItem> items = new ArrayList<>();

    protected StockReservation() {
    }

    public StockReservation(UUID orderId, Instant expiresAt) {
        this.id = UUID.randomUUID();
        this.orderId = orderId;
        this.status = ReservationStatus.ACTIVE;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void addItem(Inventory inventory, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        boolean alreadyExists = items.stream()
                .anyMatch(item -> item.getInventory().getProductId()
                        .equals(inventory.getProductId()));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Product already exists in reservation"
            );
        }

        items.add(new StockReservationItem(this, inventory, quantity));
        updatedAt = Instant.now();
    }

    public void confirm() {
        validateActive();
        status = ReservationStatus.CONFIRMED;
        updatedAt = Instant.now();
    }

    public void release() {
        validateActive();
        status = ReservationStatus.RELEASED;
        updatedAt = Instant.now();
    }

    public void expire() {
        validateActive();
        status = ReservationStatus.EXPIRED;
        updatedAt = Instant.now();
    }

    private void validateActive() {
        if (status != ReservationStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only active reservations can change status"
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<StockReservationItem> getItems() {
        return items;
    }
}