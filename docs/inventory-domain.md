# Inventory Service — Domain Model

## Overview

Inventory Service manages physical stock and stock reservations for SmartCart AI.

## Inventory

Each inventory record represents the stock associated with one product.

- `productId`: Product identifier.
- `totalQuantity`: Physical stock.
- `reservedQuantity`: Stock committed to active reservations.
- `version`: Optimistic locking version.

Available quantity:

`totalQuantity - reservedQuantity`

## StockReservation

Represents a reservation associated with an order.

Reservation statuses:

- `ACTIVE`
- `CONFIRMED`
- `RELEASED`
- `EXPIRED`

Each order can have only one reservation.

## StockReservationItem

Represents a product and its quantity within a reservation.

A reservation can contain multiple products.

## Business rules

- Only positive quantities can be reserved.
- Available stock cannot become negative.
- Confirming a reservation reduces physical and reserved stock.
- Releasing a reservation restores available stock.
- Only ACTIVE reservations can transition to another state.
- All stock modifications must execute transactionally.

## Important implementation note

Entity methods enforce local domain invariants. Transactional consistency, concurrent reservation protection and expiration processing must be implemented in the service layer.

## Reservation expiration

Stock reservations have a limited lifetime. When a reservation is created, the Inventory Service assigns an expiration timestamp (`expiresAt`).

The default reservation lifetime is 15 minutes.

### Reservation lifecycle

A reservation can have one of the following statuses:

- `ACTIVE`: the reservation is holding stock.
- `CONFIRMED`: the reserved stock has been consumed.
- `RELEASED`: the reservation was manually released.
- `EXPIRED`: the reservation expired and its reserved stock was released automatically.

The expiration process only applies to reservations that meet both conditions:

- Their status is `ACTIVE`.
- Their `expiresAt` timestamp is less than or equal to the current time.

### Stock handling

When a reservation expires, the Inventory Service:

1. Changes its status to `EXPIRED`.
2. Releases the reserved quantity for every reservation item.
3. Keeps the total inventory quantity unchanged.

This makes the previously reserved stock available for future reservations without incorrectly increasing or decreasing the actual stock.

### Automatic expiration

A scheduled process periodically searches for expired active reservations and processes them transactionally.

Repeated executions must be safe: once a reservation has been expired, it must not release its stock again.

The expiration process does not modify reservations that are already `CONFIRMED`, `RELEASED`, or `EXPIRED`.