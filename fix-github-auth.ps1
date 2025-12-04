# Script to fix GitHub authentication issues
Write-Host "Fixing GitHub Authentication..." -ForegroundColor Cyan
Write-Host ""

# Method 1: Clear Windows Credential Manager
Write-Host "Step 1: Clearing cached GitHub credentials..." -ForegroundColor Yellow
cmdkey /list | Select-String "github" | ForEach-Object {
    $line = $_.Line
    if ($line -match "Target: (.*)") {
        $target = $matches[1]
        Write-Host "Removing: $target" -ForegroundColor Gray
        cmdkey /delete:$target 2>$null
    }
}

Write-Host "✓ Credentials cleared" -ForegroundColor Green
Write-Host ""

# Method 2: Update remote URL with username (optional)
Write-Host "Step 2: Current remote URL:" -ForegroundColor Yellow
git remote -v
Write-Host ""

Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "1. You'll be prompted for credentials when you push" -ForegroundColor White
Write-Host "2. Username: Shyamgupta12" -ForegroundColor White
Write-Host "3. Password: Use a Personal Access Token (NOT your GitHub password)" -ForegroundColor White
Write-Host ""
Write-Host "To create a Personal Access Token:" -ForegroundColor Yellow
Write-Host "  1. Go to: https://github.com/settings/tokens" -ForegroundColor Gray
Write-Host "  2. Click 'Generate new token (classic)'" -ForegroundColor Gray
Write-Host "  3. Name: 'API Monitoring Platform'" -ForegroundColor Gray
Write-Host "  4. Select scope: 'repo' (all repo permissions)" -ForegroundColor Gray
Write-Host "  5. Click Generate token" -ForegroundColor Gray
Write-Host "  6. Copy the token and use it as password when pushing" -ForegroundColor Gray
Write-Host ""
Write-Host "Then run: git push -u origin main" -ForegroundColor Green

