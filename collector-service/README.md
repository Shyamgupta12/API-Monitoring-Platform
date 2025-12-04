# Collector Service

Central service for collecting, storing, and analyzing API logs from microservices.

## Features

- Dual MongoDB setup (Logs DB + Metadata DB)
- JWT authentication
- Automatic alert detection
- Incident management with optimistic locking
- Dashboard statistics API
- RESTful APIs for logs, alerts, and incidents

## Architecture

### Dual MongoDB Setup

- **Logs DB** (`logs_db`): High-volume API logs and rate-limit hits
- **Metadata DB** (`metadata_db`): Users, incidents, alerts, configurations

### Alerting Engine

Automatically detects:
- **High Latency**: API calls > 500ms
- **Errors**: Status codes 5xx
- **Rate Limit Violations**: When rate limit is exceeded

### Concurrency Safety

Issue resolution uses optimistic locking:
- Each incident has a `version` field
- Updates check version before applying
- Prevents race conditions when multiple users resolve simultaneously

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login and get JWT token

### Logs
- `POST /api/logs` - Receive API log (public, no auth)
- `POST /api/logs/rate-limit` - Receive rate limit hit (public)
- `GET /api/logs` - Query logs (with filters)
- `GET /api/logs/slow` - Get slow APIs (>500ms)
- `GET /api/logs/broken` - Get broken APIs (5xx)

### Alerts
- `GET /api/alerts` - Get all alerts
- `GET /api/alerts/unresolved` - Get unresolved alerts

### Incidents
- `GET /api/incidents` - Get incidents (filtered by status)
- `POST /api/incidents/:id/resolve` - Resolve incident (concurrency-safe)
- `GET /api/incidents/:id/history` - Get resolution history

### Statistics
- `GET /api/stats/dashboard` - Get dashboard statistics

## Configuration

See `src/main/resources/application.yml`:

```yaml
spring:
  data:
    mongodb:
      logs:
        uri: mongodb://localhost:27017/logs_db
      metadata:
        uri: mongodb://localhost:27018/metadata_db

jwt:
  secret: your-secret-key
```

## Default Users

Created automatically on first startup:
- `admin` / `admin123` (ADMIN, USER roles)
- `developer` / `dev123` (USER role)

## Performance

- Handles 50+ concurrent log writes
- Async alert processing
- Optimized MongoDB queries with indexes
- Connection pooling for both databases

