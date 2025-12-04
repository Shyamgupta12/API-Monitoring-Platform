# API Monitoring & Observability Platform

A comprehensive end-to-end solution for monitoring, tracking, and observing API performance across microservices.

## Architecture Overview

```
┌─────────────────┐         ┌──────────────────┐         ┌─────────────────┐
│  Microservices  │────────▶│  Tracking Client │────────▶│  Collector      │
│  (Spring Boot)  │         │  (Interceptor)   │         │  Service        │
└─────────────────┘         └──────────────────┘         └─────────────────┘
                                                                    │
                                                                    ▼
                            ┌──────────────────────────────────────────────┐
                            │         Dual MongoDB Setup                   │
                            │  ┌──────────────┐  ┌──────────────────┐    │
                            │  │   Logs DB    │  │  Metadata DB     │    │
                            │  │              │  │                  │    │
                            │  │ • API Logs   │  │ • Users          │    │
                            │  │ • Rate Limit │  │ • Rate Config    │    │
                            │  │   Hits       │  │ • Incidents      │    │
                            │  │              │  │ • Alerts         │    │
                            │  │              │  │ • Resolutions    │    │
                            │  └──────────────┘  └──────────────────┘    │
                            └──────────────────────────────────────────────┘
                                                                    │
                                                                    ▼
                            ┌──────────────────────────────────────────────┐
                            │      Next.js Dashboard (Frontend)            │
                            │  • Login (JWT)                               │
                            │  • Dashboard Overview                        │
                            │  • Logs Explorer                             │
                            │  • Alerts Viewer                             │
                            │  • Issue Resolution                          │
                            └──────────────────────────────────────────────┘
```

## Technology Stack

### Backend
- **Spring Boot** (Kotlin)
- **JWT Authentication**
- **Dual MongoDB** (Logs DB + Metadata DB)
- **REST APIs**

### Frontend
- **Next.js** (TypeScript)
- **TailwindCSS**
- **JWT-based authentication**

## Project Structure

```
root/
├── api-tracking-client/     # Reusable tracking library
├── collector-service/       # Central collector with dual MongoDB
├── dashboard-frontend/       # Next.js dashboard
├── docker/                  # Docker compose for MongoDB
│   ├── mongo-logs.yml
│   └── mongo-metadata.yml
└── README.md
```

## Database Schemas

### Logs DB Collections

#### `api_logs`
```kotlin
{
  _id: ObjectId,
  serviceName: String,
  endpoint: String,
  method: String,
  requestSize: Long,
  responseSize: Long,
  statusCode: Int,
  timestamp: Instant,
  latency: Long,  // milliseconds
  requestId: String
}
```

#### `rate_limit_hits`
```kotlin
{
  _id: ObjectId,
  serviceName: String,
  endpoint: String,
  timestamp: Instant,
  limit: Int,
  currentCount: Int
}
```

### Metadata DB Collections

#### `users`
```kotlin
{
  _id: ObjectId,
  username: String,
  password: String (hashed),
  email: String,
  roles: List<String>
}
```

#### `rate_limit_configs`
```kotlin
{
  _id: ObjectId,
  serviceName: String,
  limit: Int,  // requests per second
  updatedAt: Instant,
  updatedBy: String
}
```

#### `incidents`
```kotlin
{
  _id: ObjectId,
  serviceName: String,
  endpoint: String,
  incidentType: String,  // "SLOW" or "BROKEN"
  detectedAt: Instant,
  resolvedAt: Instant?,
  resolvedBy: String?,
  status: String,  // "OPEN" or "RESOLVED"
  version: Long  // for optimistic locking
}
```

#### `alerts`
```kotlin
{
  _id: ObjectId,
  serviceName: String,
  endpoint: String,
  alertType: String,  // "HIGH_LATENCY", "ERROR", "RATE_LIMIT"
  severity: String,  // "LOW", "MEDIUM", "HIGH"
  detectedAt: Instant,
  resolvedAt: Instant?,
  metadata: Map<String, Any>
}
```

#### `resolution_audit`
```kotlin
{
  _id: ObjectId,
  incidentId: ObjectId,
  resolvedBy: String,
  resolvedAt: Instant,
  previousStatus: String,
  newStatus: String
}
```

## Flow Explanation

### 1. API Request Tracking Flow

1. **Microservice receives request**
   - API Tracking Client interceptor intercepts the request
   - Starts timer for latency calculation
   - Captures request metadata (size, endpoint, method, service name)

2. **Request processing**
   - Request continues to actual controller
   - Response is captured (size, status code)

3. **Log transmission**
   - Interceptor calculates latency
   - Sends log to Collector Service via REST API
   - Rate limiter checks if limit exceeded (default: 100 req/sec)
   - If exceeded: logs rate-limit-hit event, but request continues normally

### 2. Collector Service Flow

1. **Receives log from Tracking Client**
   - Validates log data
   - Stores in Logs DB (`api_logs` collection)

2. **Alert Detection**
   - Checks if latency > 500ms → creates "HIGH_LATENCY" alert
   - Checks if status code is 5xx → creates "ERROR" alert
   - Checks if rate limit exceeded → creates "RATE_LIMIT" alert
   - Stores alerts in Metadata DB

3. **Incident Management**
   - Creates/updates incidents for slow/broken APIs
   - Stores in Metadata DB with optimistic locking support

### 3. Dashboard Flow

1. **Authentication**
   - User logs in → receives JWT token
   - Token stored in localStorage/cookies
   - All API calls include JWT in Authorization header

2. **Data Fetching**
   - Dashboard fetches logs, alerts, incidents from Collector Service
   - Real-time updates via polling or WebSocket (optional)

3. **Issue Resolution**
   - Developer clicks "Resolve" on an incident
   - Optimistic locking ensures concurrency safety
   - Resolution audit log created

## Dual MongoDB Setup

The Collector Service uses **two separate MongoDB databases**:

1. **Logs DB** (`logs_db`)
   - High-volume writes (API logs)
   - Read-heavy for analytics
   - Separate connection pool

2. **Metadata DB** (`metadata_db`)
   - Lower volume, transactional writes
   - User accounts, configurations, incidents
   - Separate connection pool

### Implementation Details

- Two `MongoTemplate` beans configured with different database names
- Two `MongoTransactionManager` beans for transactional operations
- Separate repositories for each database
- Independent connection strings in `application.yml`

## Rate Limiter Implementation

### Default Behavior
- **Default limit**: 100 requests/second per service
- **Configurable** via YAML:
  ```yaml
  monitoring:
    rateLimit:
      service: orders
      limit: 120
  ```

### Behavior on Limit Exceeded
1. Request **continues normally** (not blocked)
2. Rate-limit-hit event is logged to Collector
3. Alert is created in Metadata DB
4. No impact on actual API functionality

### Implementation
- Uses token bucket algorithm
- Per-service rate limiting
- Thread-safe implementation

## Concurrency Safety

Issue resolution uses **optimistic locking**:

1. Each incident has a `version` field
2. On update, version is checked
3. If version mismatch → update fails (someone else resolved it)
4. Frontend retries with fresh data

Alternative: MongoDB atomic operators (`$set`, `$inc`) for simpler cases.

## Getting Started

### Prerequisites
- JDK 17+
- Node.js 18+
- Docker & Docker Compose
- MongoDB (or use Docker setup)

### Setup

1. **Start MongoDB instances**
   ```bash
   cd docker
   docker-compose -f mongo-logs.yml up -d
   docker-compose -f mongo-metadata.yml up -d
   ```

2. **Build API Tracking Client**
   ```bash
   cd api-tracking-client
   ./gradlew build
   ```

3. **Run Collector Service**
   ```bash
   cd collector-service
   ./gradlew bootRun
   ```

4. **Run Dashboard**
   ```bash
   cd dashboard-frontend
   npm install
   npm run dev
   ```

### Configuration

Update `application.yml` in collector-service with MongoDB connection strings:
```yaml
spring:
  data:
    mongodb:
      logs:
        uri: mongodb://localhost:27017/logs_db
      metadata:
        uri: mongodb://localhost:27018/metadata_db
```

## API Endpoints

### Collector Service

- `POST /api/logs` - Receive API log from tracking client
- `POST /api/logs/rate-limit` - Log rate limit hit
- `GET /api/logs` - Query logs (with filters)
- `GET /api/alerts` - Get alerts
- `GET /api/incidents` - Get incidents
- `POST /api/incidents/:id/resolve` - Resolve incident
- `POST /api/auth/login` - Login
- `GET /api/stats/dashboard` - Dashboard statistics

## Performance Requirements

- Handles **50 concurrent log writes** without failure
- Optimized MongoDB indexes for query performance
- Connection pooling for both databases
- Async log processing where possible

## License

MIT

