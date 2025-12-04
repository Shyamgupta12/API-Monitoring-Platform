# API Tracking Client

A reusable Spring Boot library for tracking API requests and sending logs to the Collector Service.

## Features

- Automatic API request/response tracking
- Built-in rate limiter (configurable per service)
- Non-blocking log transmission
- Thread-safe implementation
- Easy integration with any Spring Boot microservice

## Usage

### 1. Add to Your Project

Copy the source code or add as a dependency.

### 2. Configuration

Add to your `application.yml`:

```yaml
monitoring:
  service-name: orders-service
  collector-url: http://localhost:8080
  rate-limit:
    service: orders-service
    limit: 120  # requests per second
```

### 3. Enable Tracking

The interceptor is automatically registered. No additional code needed!

## How It Works

1. **Request Interception**: `ApiTrackingInterceptor` intercepts all HTTP requests
2. **Metadata Capture**: Captures endpoint, method, request size, timestamp
3. **Response Capture**: Captures status code, response size, calculates latency
4. **Rate Limiting**: Checks rate limit (default: 100 req/sec)
5. **Log Transmission**: Sends log to Collector Service asynchronously

## Rate Limiter

- **Default**: 100 requests/second per service
- **Configurable**: Via YAML configuration
- **Behavior**: If limit exceeded, request continues normally but rate-limit-hit event is logged

## Tracked Data

- Service name
- Endpoint
- HTTP method
- Request size (bytes)
- Response size (bytes)
- Status code
- Timestamp
- Latency (milliseconds)
- Request ID (UUID)

## Excluded Paths

By default, the following paths are excluded:
- `/actuator/**`
- `/error`
- `/favicon.ico`

To customize, modify `WebConfig.kt`.

## Example

```kotlin
@RestController
@RequestMapping("/api/orders")
class OrderController {
    
    @GetMapping
    fun getOrders(): List<Order> {
        // This request is automatically tracked!
        return orderService.findAll()
    }
}
```

The tracking happens automatically - no code changes needed in your controllers!

