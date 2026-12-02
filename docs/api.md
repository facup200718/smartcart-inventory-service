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