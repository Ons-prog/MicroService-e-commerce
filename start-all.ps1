
# Lancement des microservices
$root = $PSScriptRoot

function Start-Microservice($name, $port = $null, $configClient = $false) {

    $title = $name
    $springArgs = @()

    if ($configClient) {
        $springArgs += "--spring.config.import=configserver:http://localhost:8888"
    }

    if ($port) {
        $title = "$name - $port"
        $springArgs += "--server.port=$port"
    }

    $command = "`$host.UI.RawUI.WindowTitle='$title'; cd '$root\$name'; .\mvnw.cmd spring-boot:run"

    if ($springArgs.Count -gt 0) {
        $command += ' "-Dspring-boot.run.arguments=' + ($springArgs -join ' ') + '"'
    }

    Write-Host "Lancement de $title..."

    Start-Process powershell -ArgumentList "-NoExit -Command `"$($command.Replace('"', '\"'))`""
}

function Wait-Port($port) {
    Write-Host "Attente du port $port..."

    while (-not (Test-NetConnection localhost -Port $port -InformationLevel Quiet -WarningAction SilentlyContinue)) {
        Start-Sleep -Seconds 2
    }
}

# Verification du mot de passe MySQL
if (-not $env:DB_PASSWORD) {
    Write-Host "La variable DB_PASSWORD est absente." -ForegroundColor Red
    exit 1
}

# 1. Configuration
Start-Microservice "config-service"
Wait-Port 8888

# 2. Decouverte
Start-Microservice "discovery-service"
Wait-Port 8761

# 3. Inventory - Instance 1
Start-Microservice "inventory-service" 8082 $true
Wait-Port 8082

# 4. Inventory - Instance 2
Start-Microservice "inventory-service" 8182 $true

# 5. Customer
Start-Microservice "customer-service" 8083 $true

# 6. Order
Start-Microservice "order-service" 8081 $true

Write-Host "Lancement des microservices effectue."
Write-Host "Eureka : http://localhost:8761"
