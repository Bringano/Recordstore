#requires -Version 5.1
[CmdletBinding()]
param(
    [ValidateRange(1, 120)]
    [int]$SeedTimeoutMinutes = 15
)

$ErrorActionPreference = 'Stop'
$composeFiles = @('-f', 'docker-compose.yaml', '-f', 'services/productservice/docker-compose.demo-seed.yaml')

function Invoke-DemoCompose {
    param([string[]]$Arguments, [string]$FailureMessage)

    & docker compose @composeFiles @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "$FailureMessage (Docker Compose avslutades med kod $LASTEXITCODE.)"
    }
}

function Test-DemoApi {
    param([string]$Url, [switch]$RequiresAuthentication)

    try {
        $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 3
        return ($response.StatusCode -eq 200)
    } catch {
        if ($RequiresAuthentication -and $_.Exception.Response) {
            return ([int]$_.Exception.Response.StatusCode -in 401, 403)
        }
        return $false
    }
}

Push-Location -LiteralPath $PSScriptRoot
try {
    foreach ($path in @('docker-compose.yaml', 'services/productservice/docker-compose.demo-seed.yaml', '.env')) {
        if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
            throw "Hittar inte $path. Lägg start-demo.ps1 i repots rotmapp med .env och demoöverlägget."
        }
    }
    if (-not (Get-Command docker -CommandType Application -ErrorAction SilentlyContinue)) {
        throw 'Docker saknas. Starta Docker Desktop och kör skriptet igen.'
    }
    Invoke-DemoCompose -Arguments @('config', '--quiet') -FailureMessage 'Compose-konfigurationen gick inte att läsa.'

    Write-Host 'Demodatabasen recordservice_demo tas bort och återskapas. Övriga databaser och datavolymer behålls.'
    if ((Read-Host 'Skriv JA för att fortsätta') -ne 'JA') {
        Write-Host 'Avbrutet.'
        return
    }

    Write-Host 'Stoppar Compose-stacken ...'
    Invoke-DemoCompose -Arguments @('down') -FailureMessage 'Compose-stacken kunde inte stoppas.'

    Write-Host 'Startar produktdatabasen och väntar på MySQL ...'
    Invoke-DemoCompose -Arguments @('up', '-d', '--wait', '--wait-timeout', '120', 'product-db') -FailureMessage 'Produktdatabasen blev inte redo.'

    Write-Host 'Ange MYSQL_ROOT_PASSWORD från .env när MySQL frågar efter lösenordet.'
    $resetSql = 'DROP DATABASE IF EXISTS recordservice_demo; CREATE DATABASE recordservice_demo CHARACTER SET utf8mb4;'
    Invoke-DemoCompose -Arguments @('exec', 'product-db', 'mysql', '-uroot', '-p', "--execute=$resetSql") -FailureMessage 'Demodatabasen kunde inte återställas.'

    Write-Host 'Bygger och startar User Service, Orders Service, Product Service och ActiveMQ ...'
    Invoke-DemoCompose -Arguments @('up', '-d', '--build', '--wait', '--wait-timeout', '120') -FailureMessage 'Compose-stacken kunde inte startas.'

    Write-Host 'Visar Product Service-loggen medan demokatalogen importeras ...'
    $deadline = (Get-Date).AddMinutes($SeedTimeoutMinutes)
    $printedLineCount = 0
    do {
        $log = @(Invoke-DemoCompose -Arguments @('logs', '--no-color', 'productservice-api') -FailureMessage 'Product Service-loggen kunde inte läsas.')
        $log | Select-Object -Skip $printedLineCount | ForEach-Object { Write-Host $_ }
        $printedLineCount = $log.Count

        if ($log | Select-String -SimpleMatch 'Application run failed' -Quiet) {
            throw 'Product Service kunde inte slutföra uppstarten. Kontrollera felmeddelandet ovan.'
        }

        # DemoSeedRunner skriver slutrapporten efter att alla produkter och kampanjer har sparats.
        if ($log | Select-String -SimpleMatch 'Lagerfördelning:' -Quiet) {
            $userReady = Test-DemoApi -Url 'http://localhost:8081/api/users' -RequiresAuthentication
            $ordersReady = Test-DemoApi -Url 'http://localhost:8082/api/orders' -RequiresAuthentication
            $productReady = Test-DemoApi -Url 'http://localhost:8083/api/music-products'
            if ($userReady -and $ordersReady -and $productReady) {
                Invoke-DemoCompose -Arguments @('ps') -FailureMessage 'Statusen för Compose-stacken kunde inte läsas.'
                Write-Host 'Klart. Demokatalogen är importerad och alla tre backend-API:er svarar.'
                return
            }
        }

        Start-Sleep -Seconds 3
    } while ((Get-Date) -lt $deadline)

    throw "Seedningen eller API-kontrollen blev inte klar inom $SeedTimeoutMinutes minuter. Se docker compose logs för aktuell status."
} finally {
    Pop-Location
}