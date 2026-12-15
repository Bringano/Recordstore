    $composeFiles = @('--env-file', '.env', '-f', 'docker-compose.yaml', '-f', $demoConfig)
    # Behåll demodatabasens URL från demoöverlägget och stäng av seeden för denna start.
    $startupConfig = @'
services:
  productservice-api:
    environment:
      SPRING_PROFILES_ACTIVE: default
      SPRING_JPA_SHOW_SQL: "false"
'@

    Write-Host 'Startar de installerade backendtjänsterna med demodatabasen ...'
    $startupConfig | & docker compose @composeFiles -f - up -d --no-build --pull never --wait --wait-timeout 120
    if ($LASTEXITCODE -ne 0) {
        throw 'Backend kunde inte starta. Kontrollera Docker-felet ovan och att demoinstallationen har körts.'
    }

    Write-Host 'Väntar på User Service, Orders Service och Product Service ...'
    $deadline = (Get-Date).AddMinutes(2)
    do {
        if ((Test-BackendApi -Url 'http://localhost:8081/api/users' -RequiresAuthentication) -and
            (Test-BackendApi -Url 'http://localhost:8082/api/orders' -RequiresAuthentication) -and
            (Test-BackendApi -Url 'http://localhost:8083/api/music-products')) {
            & docker compose @composeFiles ps
            if ($LASTEXITCODE -ne 0) {
                throw 'Statusen för Compose-stacken kunde inte läsas.'
            }
            Write-Host 'Klart. Alla tre backend-API:er svarar.'
            return
        }
        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $deadline)

    & docker compose @composeFiles ps
    throw 'Alla API:er svarade inte inom två minuter. Kontrollera tjänsternas loggar med docker compose logs.'
} finally {
    Pop-Location
}