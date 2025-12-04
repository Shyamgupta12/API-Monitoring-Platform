# Test script to verify login functionality
# Make sure the collector service is running

$COLLECTOR_URL = "http://localhost:8080"

Write-Host "Testing Login Functionality..." -ForegroundColor Cyan
Write-Host ""

# Test 1: Health check
Write-Host "1. Testing health endpoint..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "$COLLECTOR_URL/api/health" -Method Get
    Write-Host "   ✅ Health check passed" -ForegroundColor Green
    Write-Host "   Status: $($health.status)" -ForegroundColor Gray
    Write-Host "   Users in database: $($health.users)" -ForegroundColor Gray
    Write-Host "   Message: $($health.message)" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "   ❌ Health check failed" -ForegroundColor Red
    Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "   Make sure the collector service is running!" -ForegroundColor Red
    exit 1
}

# Test 2: Login with admin credentials
Write-Host "2. Testing login with admin/admin123..." -ForegroundColor Yellow
try {
    $creds = @{
        username = "admin"
        password = "admin123"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "$COLLECTOR_URL/api/auth/login" -Method Post -Body $creds -ContentType "application/json"
    Write-Host "   ✅ Login successful!" -ForegroundColor Green
    Write-Host "   Username: $($response.username)" -ForegroundColor Gray
    Write-Host "   Roles: $($response.roles -join ', ')" -ForegroundColor Gray
    Write-Host "   Token received: $($response.token.Substring(0, 20))..." -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "   ❌ Login failed" -ForegroundColor Red
    Write-Host "   Status Code: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $responseBody = $reader.ReadToEnd()
        Write-Host "   Response: $responseBody" -ForegroundColor Red
    }
    Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
}

# Test 3: Login with developer credentials
Write-Host "3. Testing login with developer/dev123..." -ForegroundColor Yellow
try {
    $creds = @{
        username = "developer"
        password = "dev123"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "$COLLECTOR_URL/api/auth/login" -Method Post -Body $creds -ContentType "application/json"
    Write-Host "   ✅ Login successful!" -ForegroundColor Green
    Write-Host "   Username: $($response.username)" -ForegroundColor Gray
    Write-Host "   Roles: $($response.roles -join ', ')" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "   ❌ Login failed" -ForegroundColor Red
    Write-Host "   Error: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
}

# Test 4: Login with wrong credentials
Write-Host "4. Testing login with wrong credentials..." -ForegroundColor Yellow
try {
    $creds = @{
        username = "admin"
        password = "wrongpassword"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "$COLLECTOR_URL/api/auth/login" -Method Post -Body $creds -ContentType "application/json"
    Write-Host "   ⚠️  Login should have failed but didn't!" -ForegroundColor Yellow
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 401) {
        Write-Host "   ✅ Correctly rejected invalid credentials" -ForegroundColor Green
    } else {
        Write-Host "   ❌ Unexpected error: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "Test completed!" -ForegroundColor Cyan

