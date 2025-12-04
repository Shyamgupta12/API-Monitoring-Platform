# Setup Guide

## Prerequisites

- JDK 17 or higher
- Node.js 18 or higher
- Docker and Docker Compose
- Gradle (or use Gradle Wrapper)

## Step-by-Step Setup

### 1. Start MongoDB Databases

```bash
cd docker
docker-compose -f docker-compose.yml up -d
```

Verify both databases are running:
```bash
docker ps
```

You should see:
- `mongo-logs` on port 27017
- `mongo-metadata` on port 27018

### 2. Build and Run Collector Service

```bash
cd collector-service
./gradlew build
./gradlew bootRun
```

The collector service will start on `http://localhost:8080`

Default users are automatically created:
- Username: `admin` / Password: `admin123`
- Username: `developer` / Password: `dev123`

### 3. Build API Tracking Client

```bash
cd api-tracking-client
./gradlew build
```

To use the tracking client in your microservice, add it as a dependency or copy the source code.

### 4. Run Dashboard Frontend

```bash
cd dashboard-frontend
npm install
npm run dev
```

The dashboard will be available at `http://localhost:3000`

### 5. Test the System

1. Login to the dashboard at `http://localhost:3000/login`
2. Use credentials: `admin` / `admin123`
3. You should see the dashboard (initially empty as no logs have been sent)

## Using the API Tracking Client in Your Microservice

### Option 1: Add as Dependency (if published)

```kotlin
dependencies {
    implementation("com.monitoring:api-tracking-client:1.0.0")
}
```

### Option 2: Copy Source Code

1. Copy the `api-tracking-client` source code into your project
2. Configure in `application.yml`:

```yaml
monitoring:
  service-name: your-service-name
  collector-url: http://localhost:8080
  rate-limit:
    service: your-service-name
    limit: 100
```

3. The interceptor will automatically track all API requests

### Example Microservice Configuration

```kotlin
@SpringBootApplication
@Import(ApiTrackingInterceptor::class)
class YourMicroserviceApplication

fun main(args: Array<String>) {
    runApplication<YourMicroserviceApplication>(*args)
}
```

## Configuration

### Collector Service

Edit `collector-service/src/main/resources/application.yml`:

```yaml
spring:
  data:
    mongodb:
      logs:
        uri: mongodb://localhost:27017/logs_db
      metadata:
        uri: mongodb://localhost:27018/metadata_db

server:
  port: 8080

jwt:
  secret: your-secret-key-here
```

### Dashboard Frontend

Create `.env.local` in `dashboard-frontend/`:

```
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## Troubleshooting

### MongoDB Connection Issues

1. Verify Docker containers are running: `docker ps`
2. Check MongoDB logs: `docker logs mongo-logs` or `docker logs mongo-metadata`
3. Test connection: `mongosh mongodb://localhost:27017`

### Collector Service Won't Start

1. Check if MongoDB is running
2. Verify port 8080 is not in use
3. Check application logs for errors

### Dashboard Can't Connect to API

1. Verify collector service is running on port 8080
2. Check CORS settings (if needed)
3. Verify `NEXT_PUBLIC_API_URL` in `.env.local`

## Performance Testing

To test with 50 concurrent log writes:

```bash
# Use a tool like Apache Bench or write a simple script
ab -n 50 -c 50 -p log.json -T application/json http://localhost:8080/api/logs
```

## Production Deployment

1. Use environment variables for sensitive configuration
2. Set up proper MongoDB replica sets for high availability
3. Configure JWT secret securely
4. Enable HTTPS
5. Set up proper logging and monitoring
6. Configure rate limits appropriately for your use case

