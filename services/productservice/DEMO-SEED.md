# Demokatalog för Recordstore

Seeden använder de 100 unika Discogs-release-ID:n i `src/main/resources/demo-seed/discogs-ids.txt`. Profilsättningen `demo-seed` kör den vid start av Product Service. Den separata databasen `recordservice_demo` används för att hålla demodata åtskild från den vanliga produktdatabasen.

## Kör med Docker Compose

Kör kommandona från repots rotmapp. Använd projektets vanliga lokala `.env` med `MYSQL_ROOT_PASSWORD`, `ADMIN_PASSWORD`, `JWT_SECRET` och `DISCOGS_TOKEN`.

Om databasen `recordservice_demo` saknas, starta produktdatabasen och öppna MySQL. Ange utvecklingsdatabasens lösenord när MySQL frågar.

```powershell
docker compose up -d product-db
docker compose exec product-db mysql -uroot -p
```

```sql
CREATE DATABASE IF NOT EXISTS recordservice_demo CHARACTER SET utf8mb4;
EXIT;
```

Stoppa en eventuell Product Service som körs direkt i IntelliJ så att port `8083` är ledig. Stoppa sedan Compose-stacken och starta den med båda konfigurationsfilerna. Kör `down` utan `-v` för att behålla databasvolymerna.

```powershell
docker compose down
docker compose -f docker-compose.yaml -f services/productservice/docker-compose.demo-seed.yaml up -d --build
docker compose -f docker-compose.yaml -f services/productservice/docker-compose.demo-seed.yaml ps
docker compose -f docker-compose.yaml -f services/productservice/docker-compose.demo-seed.yaml logs -f productservice-api
```

Compose startar User Service, Orders Service, Product Service, databaserna och ActiveMQ i samma nätverk. Orders Service når Product Service på `http://productservice-api:8083` inifrån Compose. Från Windows används `localhost` på port `8081` för User Service, `8082` för Orders Service och `8083` för Product Service.

Första importen tar minst två minuter med standardintervallet 1,2 sekunder per Discogs-anrop. Tillfälliga HTTP-fel och nätverksfel får upp till tre försök. Seeden respekterar `Retry-After` när Discogs svarar med den headern. Den loggar misslyckade release-ID:n och skapar kampanjer när katalogen är komplett.

När importen är klar, avsluta loggvisningen med `Ctrl+C` och kontrollera att produkt-API:t returnerar demokatalogen.

```powershell
Invoke-RestMethod http://localhost:8083/api/music-products
```

## Kör Product Service direkt på Windows

Skapa schemat enligt stegen ovan. Stoppa den befintliga Product Service-instansen om den använder samma port. Konfigurera `DISCOGS_TOKEN`, `JWT_SECRET`, `SPRING_DATASOURCE_USERNAME` och `SPRING_DATASOURCE_PASSWORD` i miljön. Profilens standardadress för databasen är `jdbc:mysql://127.0.0.1:3308/recordservice_demo`.

```powershell
cd services/productservice
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo-seed"
```

## Kör igen eller återställ

Starta om Product Service med samma profil för att återuppta en avbruten import. Produkt, albuminformation och lagerposter sparas tillsammans per release. Redan importerade produkter återanvänds och deras lager behålls. Befintliga kampanjer kontrolleras mot seedens produkturval. Efter en lyckad import kan kundfronten och adminpanelen använda Product Service på sin vanliga adress.

För en helt ny demo, stoppa Product Service och kör följande i utvecklingsdatabasens MySQL-klient. Kommandona gäller enbart demoschemat och tar bort dess innehåll.

```sql
DROP DATABASE IF EXISTS recordservice_demo;
CREATE DATABASE recordservice_demo CHARACTER SET utf8mb4;
```

Starta Product Service med samma demokommando igen. För att byta tillbaka till ordinarie produktdata, kör `docker compose up -d productservice-api` från rotmappen.

## Hur katalogen sätts ihop

- Med 100 utgåvor får 60 produkter enbart nya exemplar, 25 enbart begagnade och 15 både nya och begagnade. Nya lagerposter får 100 exemplar och begagnade lagerposter får ett exemplar.
- Nypriserna är 139 kr för CD och 250 kr för vinyl. Kassetter med Discogs-egenskapen `Limited Edition` får 300 kr. Övriga kassetter får 180 kr som dokumenterat standardpris. Okända format får 139 kr.
- Begagnatpris beräknas från nypriset. Grundrabatten är 5 %. Varje skicksteg för skivan lägger till fem procentenheter och varje skicksteg för omslaget två. Prisfunktionen avrundar till hela kronor och har 1 kr som lägsta pris.
- Förpackningsuppgifter från Discogs används när de kan identifieras och passar produktens medietyp. Vid ofullständiga uppgifter används en giltig standardförpackning eller ett tomt fält. Seeden loggar standardval och saknade verifierade specialegenskaper.
- Album delas mellan utgåvor med samma Discogs-master-ID. När Discogs saknar master-ID följer seeden Product Services vanliga importlogik. Album med tom information får en identifierbar demotext.
- Mellandags REA och Lagerrensning får tio olika produkter vardera. Personalens favoriter får tio produkter med 0 % rabatt. Alla tre kampanjer gäller från 15 till 31 december 2026, inklusive båda dagarna. Product Service tillämpar den befintliga kampanjprislogiken.
