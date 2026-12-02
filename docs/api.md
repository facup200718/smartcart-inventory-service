## Stock Reservations

Base path: `/api/v1/inventory/reservations`

### 1. Create Stock Reservation

Creates a stock reservation for an order.

**Endpoint**

`POST /api/v1/inventory/reservations`

**Request body**

```json
{
  "orderId": "11111111-1111-1111-1111-111111111111",
  "items": [
    {
      "productId": "22222222-2222-2222-2222-222222222222",
      "quantity": 2
    }
  ]
}
````

**Success response**

`201 Created`

```
{
  "id": "33333333-3333-3333-3333-333333333333",
  "orderId": "11111111-1111-1111-1111-111111111111",
  "status": "ACTIVE",
  "expiresAt": "2026-12-02T15:00:00Z",
  "items": [
    {
      "productId": "22222222-2222-2222-2222-222222222222",
      "quantity": 2
    }
  ]
}
```

**Business rules**

- An order can have only one reservation.
- All requested products must have inventory records.
- All requested quantities must be available.
- The operation is atomic: either all items are reserved or none are.
- Duplicate product IDs in the request are rejected.
- Reservations expire after 15 minutes.

### **2. Get Stock Reservation**

Retrieves a reservation by its ID.

**Endpoint**

`GET /api/v1/inventory/reservations/{reservationId}`

**Success response**

`200 OK`

Returns the stock reservation representation described above.

### **3. Confirm Stock Reservation**

Confirms an active reservation.

**Endpoint**

`PATCH /api/v1/inventory/reservations/{reservationId}/confirm`

**Success response**

`200 OK`

Returns the updated stock reservation.

**Business rules**

- Only active reservations can be confirmed.
- Confirmation decreases both total inventory quantity and reserved quantity.
- The operation must update the reservation and inventory within the same transaction.

### **4. Release Stock Reservation**

Releases an active reservation.

**Endpoint**

`PATCH /api/v1/inventory/reservations/{reservationId}/release`

**Success response**

`200 OK`

Returns the updated stock reservation.

**Business rules**

- Only active reservations can be released.
- Releasing a reservation decreases reserved quantity.
- Total inventory quantity remains unchanged.
- The operation must update the reservation and inventory within the same transaction.

### **Error Responses**

| HTTP Status     | Description                                                             |
| --------------- | ----------------------------------------------------------------------- |
| 400 Bad Request | Invalid request body or invalid arguments                               |
| 404 Not Found   | Reservation does not exist                                              |
| 409 Conflict    | Insufficient stock, duplicate reservation, or invalid reservation state |

Error response format:

```
{
  "timestamp": "2026-12-02T15:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Insufficient stock for product"
}
```

## Automatic reservation expiration

Stock reservations expire automatically after their configured lifetime.

The default reservation lifetime is 15 minutes.

The Inventory Service periodically checks for reservations that:

- Have status `ACTIVE`.
- Have an `expiresAt` timestamp equal to or earlier than the current time.

When a reservation expires, the service changes its status to `EXPIRED` and releases all associated reserved quantities.

No API request is required to trigger this process.

### Reservation status transitions

| Current status | Operation | Result |
|---|---|---|
| `ACTIVE` | Confirm | `CONFIRMED` |
| `ACTIVE` | Release | `RELEASED` |
| `ACTIVE` | Automatic expiration | `EXPIRED` |

Reservations that are already `CONFIRMED`, `RELEASED`, or `EXPIRED` are not processed again by the expiration scheduler.

### Configuration

The expiration scheduler interval can be configured through the following environment variable:

`RESERVATION_EXPIRATION_INTERVAL_MS`

Default value: `60000` milliseconds (60 seconds).

Example:

`RESERVATION_EXPIRATION_INTERVAL_MS=30000`

This changes the scheduler interval to 30 seconds. It does not change the reservation lifetime.