CREATE TABLE inventory (
    product_id UUID PRIMARY KEY,
    total_quantity INTEGER NOT NULL DEFAULT 0,
    reserved_quantity INTEGER NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_inventory_total_quantity
        CHECK (total_quantity >= 0),

    CONSTRAINT chk_inventory_reserved_quantity
        CHECK (reserved_quantity >= 0),

    CONSTRAINT chk_inventory_reserved_not_exceed_total
        CHECK (reserved_quantity <= total_quantity)
);

CREATE TABLE stock_reservations (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_stock_reservation_status
        CHECK (status IN ('ACTIVE', 'CONFIRMED', 'RELEASED', 'EXPIRED'))
);

CREATE TABLE stock_reservation_items (
    reservation_id UUID NOT NULL,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL,

    CONSTRAINT pk_stock_reservation_items
        PRIMARY KEY (reservation_id, product_id),

    CONSTRAINT fk_reservation_items_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES stock_reservations(id),

    CONSTRAINT fk_reservation_items_inventory
        FOREIGN KEY (product_id)
        REFERENCES inventory(product_id),

    CONSTRAINT chk_reservation_item_quantity
        CHECK (quantity > 0)
);

CREATE INDEX idx_stock_reservations_status_expires_at
    ON stock_reservations(status, expires_at);

CREATE INDEX idx_stock_reservation_items_product_id
    ON stock_reservation_items(product_id);
