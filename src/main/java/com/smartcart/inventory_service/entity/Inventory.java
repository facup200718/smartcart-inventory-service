package com.smartcart.inventory_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Inventory() {
    }

    public Inventory(UUID productId, int totalQuantity) {
        if (totalQuantity < 0) {
            throw new IllegalArgumentException(
                    "Total quantity cannot be negative"
            );
        }

        this.productId = productId;
        this.totalQuantity = totalQuantity;
        this.reservedQuantity = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public int getAvailableQuantity() {
        return totalQuantity - reservedQuantity;
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Reservation quantity must be greater than zero"
            );
        }

        if (getAvailableQuantity() < quantity) {
            throw new IllegalStateException(
                    "Insufficient available stock"
            );
        }

        reservedQuantity += quantity;
        updatedAt = Instant.now();
    }

    public void confirmReservation(int quantity) {
        if (quantity <= 0 || reservedQuantity < quantity) {
            throw new IllegalStateException(
                    "Invalid reservation quantity"
            );
        }

        reservedQuantity -= quantity;
        totalQuantity -= quantity;
        updatedAt = Instant.now();
    }

    public void releaseReservation(int quantity) {
        if (quantity <= 0 || reservedQuantity < quantity) {
            throw new IllegalStateException(
                    "Invalid reservation quantity"
            );
        }

        reservedQuantity -= quantity;
        updatedAt = Instant.now();
    }

    public UUID getProductId() {
        return productId;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public Long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        totalQuantity += quantity;
        updatedAt = Instant.now();
    }

    public void removeStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (getAvailableQuantity() < quantity) {
            throw new IllegalStateException(
                    "Cannot remove more stock than available"
            );
        }

        totalQuantity -= quantity;
        updatedAt = Instant.now();
    }
}