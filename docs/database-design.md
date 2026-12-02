# Inventory Service — Database Design

## Overview

Inventory Service uses PostgreSQL to manage product inventory and stock reservations.

## Tables

### inventory

Stores the physical and reserved quantities for each product.

| Column | Type | Description |
|---|---|---|
| product_id | UUID | Product identifier and primary key |
| total_quantity | INTEGER | Physical stock quantity |
| reserved_quantity | INTEGER | Quantity currently reserved |
| version | BIGINT | Optimistic locking version |
| created_at | TIMESTAMPTZ | Creation timestamp |
| updated_at | TIMESTAMPTZ | Last update timestamp |

Available stock is calculated as:

`total_quantity - reserved_quantity`

### stock_reservations

Stores reservations associated with orders.

| Column | Type | Description |
|---|---|---|
| id | UUID | Reservation identifier |
| order_id | UUID | Associated order identifier |
| status | VARCHAR(20) | Reservation status |
| expires_at | TIMESTAMPTZ | Reservation expiration |
| created_at | TIMESTAMPTZ | Creation timestamp |
| updated_at | TIMESTAMPTZ | Last update timestamp |

The order identifier is unique to prevent multiple reservations for the same order.

### stock_reservation_items

Stores the products and quantities belonging to each reservation.

| Column | Type | Description |
|---|---|---|
| reservation_id | UUID | Reservation identifier |
| product_id | UUID | Product identifier |
| quantity | INTEGER | Reserved quantity |

The primary key is composed of `reservation_id` and `product_id`.

## Constraints

- Stock quantities cannot be negative.
- Reserved quantity cannot exceed physical quantity.
- Reservation item quantities must be greater than zero.
- Reservation statuses are restricted to ACTIVE, CONFIRMED, RELEASED and EXPIRED.
- Each order can have only one reservation.

## Stock lifecycle

- Creating a reservation increases reserved quantity.
- Confirming a reservation decreases both physical and reserved quantities.
- Releasing a reservation decreases reserved quantity.
- Expiring a reservation releases its reserved quantity.

All stock-changing operations must be transactional.

## Reservation expiration and stock consistency

The `stock_reservations` table stores the reservation status and expiration timestamp.

Relevant columns:

| Column | Purpose |
|---|---|
| `status` | Current reservation lifecycle status |
| `expires_at` | Timestamp after which an active reservation can expire |
| `updated_at` | Last reservation modification timestamp |

An index on `(status, expires_at)` supports the scheduled expiration query by allowing the service to efficiently locate active reservations whose expiration timestamp has passed.

### Expiration transaction

The expiration process runs inside a database transaction.

For each expired reservation:

1. The reservation is locked before processing.
2. Its reservation items are retrieved.
3. The reserved quantity is released from each associated inventory record.
4. The reservation status is changed to `EXPIRED`.

The inventory update only decreases `reserved_quantity`. It does not modify `total_quantity`.

This preserves the inventory invariant:

`0 <= reserved_quantity <= total_quantity`

The process must be idempotent: only `ACTIVE` reservations can be expired, preventing repeated executions from releasing the same stock more than once.