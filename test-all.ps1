# ══════════════════════════════════════════════════════════════════════
# Hospital Platform Master Test & Health Checker
# ══════════════════════════════════════════════════════════════════════

Write-Host "====================================================" -ForegroundColor Cyan
Write-Host "     HOSPITAL PLATFORM TEST SUITE CHECKER" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan

$root = Get-Location

# 1. RUN MAVEN UNIT & INTEGRATION TESTS
$services = @("discovery-service", "auth-service", "crud-service")

foreach ($service in $services) {
    Write-Host "`n[1/2] Running Maven Test Suite for $service..." -ForegroundColor Yellow
    Set-Location "$root\$service"

    $testOutput = & mvn clean test
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ $service tests passed cleanly (BUILD SUCCESS)" -ForegroundColor Green
    } else {
        Write-Host "✗ $service test suite failed!" -ForegroundColor Red
    }
}

Set-Location $root

# 2. RUN LIVE CONTAINER HEALTH CHECKS
Write-Host "`n[2/2] Checking Live Running Services in Docker..." -ForegroundColor Yellow

$endpoints = @(
    @{ Name = "Eureka Discovery"; Url = "http://localhost:8761/" },
    @{ Name = "Auth JWKS Keys";    Url = "http://localhost:8081/.well-known/jwks.json" },
    @{ Name = "Auth Swagger UI";   Url = "http://localhost:8081/swagger-ui.html" },
    @{ Name = "CRUD Swagger UI";   Url = "http://localhost:8082/swagger-ui.html" }
)

foreach ($ep in $endpoints) {
    try {
        $resp = Invoke-WebRequest -Uri $ep.Url -UseBasicParsing -TimeoutSec 5
        if ($resp.StatusCode -eq 200) {
            Write-Host "✓ $($ep.Name) is UP (HTTP 200 OK)" -ForegroundColor Green
        } else {
            Write-Host "⚠ $($ep.Name) returned HTTP $($resp.StatusCode)" -ForegroundColor Yellow
        }
    } catch {
        Write-Host "✗ $($ep.Name) is unreachable! ($($_.Exception.Message))" -ForegroundColor Red
    }
}

Write-Host "`n====================================================" -ForegroundColor Cyan
Write-Host "               TESTING COMPLETE" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan