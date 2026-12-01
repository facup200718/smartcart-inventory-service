package com.smartcart.inventory_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class StockReservationItemId implements Serializable {

    @Column(name = "reservation_id")
    private UUID reservationId;

    @Column(name = "product_id")
    private UUID productId;

    protected StockReservationItemId() {
    }

    public StockReservationItemId(UUID reservationId, UUID productId) {
        this.reservationId = reservationId;
        this.productId = productId;
    }

    public UUID getReservationId() {
        return reservationId;
    }

    public UUID getProductId() {
        return productId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof StockReservationItemId that)) return false;

        return Objects.equals(reservationId, that.reservationId)
                && Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId, productId);
    }
}