

    workspace
    work
    record-service-demo-seed
    start-demo.sh

printf '\n%s\n' 'Stoppar Compose-stacken ...'
"${compose[@]}" down || fail 'Compose-stacken kunde inte stoppas.'

printf '\n%s\n' 'Startar produktdatabasen och väntar på MySQL ...'
"${compose[@]}" up -d --wait --wait-timeout 120 product-db || fail 'Produktdatabasen blev inte redo.'

printf '\n%s\n' 'Ange MYSQL_ROOT_PASSWORD från .env när MySQL frågar efter lösenordet.'
reset_sql='DROP DATABASE IF EXISTS recordservice_demo; CREATE DATABASE recordservice_demo CHARACTER SET utf8mb4;'
"${compose[@]}" exec product-db mysql -uroot -p --execute="$reset_sql" || fail 'Demodatabasen kunde inte återställas.'

printf '\n%s\n' 'Bygger och startar User Service, Orders Service, Product Service och ActiveMQ ...'
"${compose[@]}" up -d --build --wait --wait-timeout 120 || fail 'Compose-stacken kunde inte startas.'

printf '\n%s\n' 'Visar Product Service-loggen medan demokatalogen importeras ...'
deadline=$((SECONDS + 15 * 60))
printed_lines=0
while ((SECONDS < deadline)); do
    logs=$("${compose[@]}" logs --no-color productservice-api) || fail 'Product Service-loggen kunde inte läsas.'
    mapfile -t lines <<< "$logs"
    for ((line = printed_lines; line < ${#lines[@]}; line++)); do
        printf '%s\n' "${lines[line]}"
    done
    printed_lines=${#lines[@]}

    if [[ $logs == *'Application run failed'* ]]; then
        fail 'Product Service kunde inte slutföra uppstarten. Kontrollera felmeddelandet ovan.'
    fi

    # DemoSeedRunner skriver slutrapporten efter att produkter och kampanjer har sparats.
    if [[ $logs == *'Lagerfördelning:'* ]] &&
        api_responds 'http://localhost:8081/api/users' required &&
        api_responds 'http://localhost:8082/api/orders' required &&
        api_responds 'http://localhost:8083/api/music-products' public; then
        "${compose[@]}" ps || fail 'Statusen för Compose-stacken kunde inte läsas.'
        printf '\n%s\n' 'Klart. Demokatalogen är importerad och alla tre backend-API:er svarar.'
        exit 0
    fi

    sleep 3
done

fail 'Seedningen eller API-kontrollen blev inte klar inom 15 minuter. Se docker compose logs för aktuell status.'