# PowerShell script to test API Monitoring Platform
# Make sure the collector service is running on localhost:8080

$COLLECTOR_URL = "http://localhost:8080"

Write-Host "Testing API Monitoring Platform..."
Write-Host "Sending test logs to $COLLECTOR_URL"

# Send a normal API log
$normalLog = @{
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

Invoke-RestMethod -Uri "$COLLECTOR_URL/api/logs" -Method Post -Body $normalLog -ContentType "application/json"
Write-Host "Normal log sent"

# Send slow API log
$slowLog = @{
    serviceName = "test-service"
    endpoint = "/api/slow"
    method = "GET"
    requestSize = 100
    responseSize = 500
    statusCode = 200
    timestamp = (Get-Date -Format "yyyy-MM-ddTHH:mm:ssZ")
    latency = 750
    requestId = [guid]::NewGuid().ToString()
} | ConvertTo-Json

Invoke-RestMethod -Uri "$COLLECTOR_URL/api/logs" -Method Post -Body $slowLog -ContentType "application/json"
Write-Host "Slow log sent"

# Send broken API log
$brokenLog = @{
    serviceName = "test-service"
    endpoint = "/api/broken"
    method = "GET"
    requestSize = 100
    responseSize = 200
    statusCode = 500
    timestamp = (Get-Date -Format "yyyy-MM-ddTHH:mm:ssZ")
    latency = 200
    requestId = [guid]::NewGuid().ToString()
} | ConvertTo-Json

Invoke-RestMethod -Uri "$COLLECTOR_URL/api/logs" -Method Post -Body $brokenLog -ContentType "application/json"
Write-Host "Broken log sent"

# Send rate limit hit
$rateLimitLog = @{
    serviceName = "test-service"
    endpoint = "/api/test"
    timestamp = (Get-Date -Format "yyyy-MM-ddTHH:mm:ssZ")
    limit = 100
    currentCount = 101
} | ConvertTo-Json

Invoke-RestMethod -Uri "$COLLECTOR_URL/api/logs/rate-limit" -Method Post -Body $rateLimitLog -ContentType "application/json"
Write-Host "Rate limit log sent"

Write-Host "`nTest logs sent! Check the dashboard at http://localhost:3000"

