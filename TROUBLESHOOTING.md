# Troubleshooting Guide

## Dashboard Shows Empty/Loading

### Issue: Dashboard is empty or stuck loading

**Root Causes:**
1. CORS not configured (✅ **FIXED** - restart collector service)
2. Collector service not running
3. MongoDB not running
4. No data in database yet
5. Authentication token expired

### Solutions:

#### 1. Restart Collector Service (Required after CORS fix)

The CORS configuration has been added. You need to restart the collector service:

```powershell
# Stop the current service (Ctrl+C)
# Then restart:
cd collector-service
.\gradlew.bat bootRun
```

#### 2. Verify Services Are Running

**Check Collector Service:**
```powershell
# Test if collector is responding
Invoke-RestMethod -Uri "http://localhost:8080/api/stats/dashboard" -Headers @{Authorization="Bearer YOUR_TOKEN"}
```

**Check MongoDB:**
```powershell
docker ps
# Should show mongo-logs and mongo-metadata containers
```

#### 3. Check Browser Console

1. Open dashboard in browser
2. Press **F12** to open Developer Tools
3. Go to **Console** tab
4. Look for errors (red text)
5. Go to **Network** tab
6. Refresh page and check if API calls are failing

**Common Errors:**
- `CORS policy` error → CORS not configured (restart collector)
- `Network Error` → Collector service not running
- `401 Unauthorized` → Token expired, login again
- `404 Not Found` → Wrong API endpoint

#### 4. Send Test Data

The dashboard will be empty if there's no data. Send test logs:

```powershell
# Run the test script
.\test-api.ps1
```

Or manually:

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

#### 5. Verify Authentication

1. Make sure you're logged in
2. Check if token exists: Open browser console and run:
   ```javascript
   localStorage.getItem('token')
   ```
3. If null, login again at `http://localhost:3000/login`

## Step-by-Step Fix

1. **Stop collector service** (if running): Press `Ctrl+C` in the terminal

2. **Start MongoDB** (if not running):
   ```powershell
   cd docker
   docker-compose -f docker-compose.yml up -d
   ```

3. **Restart Collector Service**:
   ```powershell
   cd collector-service
   .\gradlew.bat bootRun
   ```
   Wait for: `Started CollectorApplication in X.XXX seconds`

4. **Refresh Dashboard**: 
   - Open `http://localhost:3000/dashboard`
   - Press `Ctrl+Shift+R` (hard refresh)
   - Check browser console (F12) for errors

5. **Send Test Data**:
   ```powershell
   .\test-api.ps1
   ```

6. **Check Dashboard Again**: Should now show data

## Still Not Working?

### Check Logs

**Collector Service Logs:**
Look at the terminal where you ran `.\gradlew.bat bootRun` for errors.

**MongoDB Logs:**
```powershell
docker logs mongo-logs
docker logs mongo-metadata
```

### Verify API Endpoints

Test the API directly:

```powershell
# Test login
$creds = @{username="admin"; password="admin123"} | ConvertTo-Json
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/login" -Method Post -Body $creds -ContentType "application/json"
$token = $response.token

# Test stats endpoint
$headers = @{Authorization="Bearer $token"}
Invoke-RestMethod -Uri "http://localhost:8080/api/stats/dashboard" -Headers $headers
```

### Common Issues

| Issue | Solution |
|-------|----------|
| Port 8080 in use | Stop other services or change port in `application.yml` |
| MongoDB connection failed | Check Docker containers are running |
| CORS errors | Restart collector service (CORS now configured) |
| 401 Unauthorized | Login again to get new token |
| Empty dashboard | Send test data using `test-api.ps1` |

## Quick Health Check

Run this to verify everything:

```powershell
# 1. Check MongoDB
docker ps | Select-String "mongo"

# 2. Check Collector Service
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" -Method Post -Body (@{username="admin"; password="admin123"} | ConvertTo-Json) -ContentType "application/json"
    Write-Host "✅ Collector service is running" -ForegroundColor Green
} catch {
    Write-Host "❌ Collector service is NOT running" -ForegroundColor Red
}

# 3. Check Dashboard
try {
    $response = Invoke-WebRequest -Uri "http://localhost:3000" -UseBasicParsing
    Write-Host "✅ Dashboard is running" -ForegroundColor Green
} catch {
    Write-Host "❌ Dashboard is NOT running" -ForegroundColor Red
}
```

