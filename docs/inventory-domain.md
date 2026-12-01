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
