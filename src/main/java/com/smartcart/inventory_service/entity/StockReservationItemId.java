package com.smartcart.inventory_service.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class StockReservationItemId implements Serializable {

    private UUID reservation;
    private UUID inventory;

    public StockReservationItemId() {
    }

    public StockReservationItemId(UUID reservation, UUID inventory) {
        this.reservation = reservation;
        this.inventory = inventory;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof StockReservationItemId that)) {
            return false;
        }

        return Objects.equals(reservation, that.reservation)
                && Objects.equals(inventory, that.inventory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservation, inventory);
    }
}