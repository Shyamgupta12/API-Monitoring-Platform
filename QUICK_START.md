# Quick Start Guide

## Important: Windows PowerShell Commands

In **Windows PowerShell**, use `.\gradlew.bat` (with backslash and `.bat` extension), NOT `./gradlew`

## Step-by-Step Setup

### 1. Start MongoDB (Docker)

**First, make sure Docker Desktop is running!**

```powershell
cd docker
docker-compose -f docker-compose.yml up -d
```

Verify containers are running:
```powershell
docker ps
```

### 2. Run Collector Service

```powershell
cd collector-service
.\gradlew.bat bootRun
```

**Note**: The first run will download Gradle (if needed) and dependencies. This may take a few minutes.

The service will start on `http://localhost:8080`

### 3. Run Dashboard (in a new terminal)

```powershell
cd dashboard-frontend
npm install
npm run dev
```

The dashboard will be available at `http://localhost:3000`

### 4. Login

Visit `http://localhost:3000/login`
- Username: `admin`
- Password: `admin123`

## Common Commands

### Gradle Commands (Windows PowerShell)

```powershell
# Build the project
.\gradlew.bat build

# Run the application
.\gradlew.bat bootRun

# Clean build
.\gradlew.bat clean build

# Run tests
.\gradlew.bat test
```

### Docker Commands

```powershell
# Start MongoDB containers
docker-compose -f docker-compose.yml up -d

# Stop containers
docker-compose -f docker-compose.yml down

# View logs
docker-compose -f docker-compose.yml logs

# Check container status
docker ps
```

## Troubleshooting

### "Gradle not found" or "./gradlew not recognized"

✅ **Solution**: Use `.\gradlew.bat` instead of `./gradlew` in PowerShell

### "Docker daemon not running"

✅ **Solution**: Start Docker Desktop application first

### "Port already in use"

✅ **Solution**: 
- Check if MongoDB is already running: `docker ps`
- Check if collector service is already running on port 8080
- Stop existing containers: `docker-compose -f docker-compose.yml down`

### "Cannot connect to MongoDB"

✅ **Solution**:
1. Verify Docker containers are running: `docker ps`
2. Check MongoDB logs: `docker logs mongo-logs` and `docker logs mongo-metadata`
3. Verify ports 27017 and 27018 are not blocked by firewall

## Testing

After everything is running, test the API:

```powershell
# Run the test script
.\test-api.ps1
```

Or manually send a test log:

```powershell
$log = @{
    serviceName = "test-service"
    endpoint = "/api/test"
    method = "GET"
    requestSize = 100
    responseSize = 500
    statusCode = 200
    timestamp = (Get-Date -Format "yyyy-MM-ddTHH:mm:ssZ")
    latency = 150
    requestId = [guid]::NewGuid().ToString()
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/logs" -Method Post -Body $log -ContentType "application/json"
```

## Next Steps

1. Check the dashboard at `http://localhost:3000`
2. Send some test logs using `test-api.ps1`
3. View logs, alerts, and incidents in the dashboard
4. Try resolving an incident to test concurrency safety

