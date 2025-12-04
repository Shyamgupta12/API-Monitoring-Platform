# Docker Setup for MongoDB

This directory contains Docker Compose files for running the dual MongoDB setup required by the Collector Service.

## Quick Start

### Option 1: Run both databases together
```bash
docker-compose -f docker-compose.yml up -d
```

### Option 2: Run databases separately
```bash
# Start Logs DB
docker-compose -f mongo-logs.yml up -d

# Start Metadata DB
docker-compose -f mongo-metadata.yml up -d
```

## Database Ports

- **Logs DB**: `localhost:27017` (database: `logs_db`)
- **Metadata DB**: `localhost:27018` (database: `metadata_db`)

## Stop Databases

```bash
# Stop both
docker-compose -f docker-compose.yml down

# Or stop individually
docker-compose -f mongo-logs.yml down
docker-compose -f mongo-metadata.yml down
```

## Data Persistence

Data is persisted in Docker volumes:
- `mongo-logs-data` - Logs database data
- `mongo-metadata-data` - Metadata database data

To remove volumes (and all data):
```bash
docker-compose -f docker-compose.yml down -v
```

