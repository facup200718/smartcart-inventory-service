# Inventory Service API

Base URL: `/api/v1/inventory`

## Create Inventory

`POST /{productId}`

Creates an inventory record for a product.

Request:

```json
{
  "quantity": 20
}
```

Response: `201 Created`.

## Get Inventory

`GET /{productId}`

Returns physical, reserved and available quantities.

Response: `200 OK`.

## Add Stock

`PATCH /{productId}/add`

Adds physical stock.

Request:

```json
{
  "quantity": 10
}
```

Response: `200 OK`.

## Remove Stock

`PATCH /{productId}/remove`

Removes available physical stock.

Request:

```json
{
  "quantity": 5
}
```

Response: `200 OK`.

## Errors

- `400 Bad Request`: invalid quantity or malformed request.
- `404 Not Found`: inventory does not exist.
- `409 Conflict`: duplicate inventory or insufficient stock.
- `500 Internal Server Error`: unexpected failure.
