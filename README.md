# SmartCart Inventory Service

## Reservation expiration

Stock reservations have a default lifetime of 15 minutes.

The service automatically expires reservations whose status is `ACTIVE` and whose expiration timestamp has passed. When this happens, the reserved stock is released and becomes available again.

The expiration scheduler runs every 60 seconds by default.

### Configuration

| Environment variable | Default | Description |
|---|---:|---|
| `RESERVATION_EXPIRATION_INTERVAL_MS` | `60000` | Interval between expiration checks, in milliseconds |

Example:

```bash
RESERVATION_EXPIRATION_INTERVAL_MS=30000
```

This configures the scheduler to check for expired reservations every 30 seconds.