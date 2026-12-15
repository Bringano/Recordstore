#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

fail() {
    printf '%s\n' "$1" >&2
    exit 1
}

api_responds() {
    local url=$1 authentication=$2 status
    status=$(curl --noproxy '*' --silent --max-time 3 --output /dev/null --write-out '%{http_code}' "$url") || return 1
    [[ $status == 200 || ($authentication == required && ($status == 401 || $status == 403)) ]]
}

demo_config=services/productservice/docker-compose.demo-seed.yaml
for path in .env docker-compose.yaml "$demo_config"; do
    [[ -f $path ]] || fail "Hittar inte $path. Lägg start-backend.sh i repots rotmapp med .env och demoöverlägget."
done

command -v docker >/dev/null || fail 'Docker saknas. Kontrollera att Docker är tillgängligt i WSL.'
command -v curl >/dev/null || fail 'Installera curl för att kontrollera att API:erna svarar.'

compose=(docker compose --env-file .env -f docker-compose.yaml -f "$demo_config")
# Behåll demodatabasens URL från demoöverlägget och stäng av seeden för denna start.
startup_config='services:
  productservice-api:
    environment:
      SPRING_PROFILES_ACTIVE: default
      SPRING_JPA_SHOW_SQL: "false"'

printf '%s\n' 'Startar de installerade backendtjänsterna med demodatabasen ...'
printf '%s\n' "$startup_config" | "${compose[@]}" -f - up -d --no-build --pull never --wait --wait-timeout 120 ||
    fail 'Backend kunde inte starta. Kontrollera Docker-felet ovan och att demoinstallationen har körts.'

printf '%s\n' 'Väntar på User Service, Orders Service och Product Service ...'
deadline=$((SECONDS + 120))
while ((SECONDS < deadline)); do
    if api_responds 'http://localhost:8081/api/users' required &&
        api_responds 'http://localhost:8082/api/orders' required &&
        api_responds 'http://localhost:8083/api/music-products' public; then
        "${compose[@]}" ps
        printf '\n%s\n' 'Klart. Alla tre backend-API:er svarar.'
        exit 0
    fi
    sleep 2
done

"${compose[@]}" ps
fail 'Alla API:er svarade inte inom två minuter. Kontrollera tjänsternas loggar med docker compose logs.'