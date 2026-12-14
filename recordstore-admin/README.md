# Recordstore – butiksadmin

Adminpanel i React, TypeScript och Vite. Lagerregistreringen använder User Service för admininloggning och Product Service för katalog och lager. Product Service läser `DISCOGS_TOKEN` i sin egen miljö.

## Lokal utveckling

Använd Node.js 22 eller senare. Kör följande i projektmappen.

```sh
npm ci
npm run dev
```

Öppna http://localhost:3000. Som standard vidarebefordrar Vite inloggningen till port 8081 och produktanropen till port 8083. Kopiera vid behov `.env.example` till `.env.local` för att byta adresser.

`npm run build` typkontrollerar koden och bygger till `dist/`. `npm run preview` förhandsgranskar bygget lokalt med samma API-proxy. Vid driftsättning behöver webbservern vidarebefordra samma API-sökvägar till tjänsterna.

## Registrera skivor

Ange ett Discogs Release ID eller en länk, eller sök på artist eller album och filtrera på format, region och utgivningsår. Välj rätt utgåva med hjälp av år, format och katalognummer. En befintlig utgåva återanvänds i katalogen. Om utgåvan är ny i katalogen importerar Product Service metadata vid registreringen.

Fyll i antal, skick och försäljningspris per exemplar. Priset måste vara större än noll. För nya exemplar sätter Product Service både skivans och omslagets skick till `NEW`. För begagnade exemplar väljer du båda skicken. Mint är högsta valbara skick. Om svaret på lagerregistreringen uteblir, kontrollera lagersaldot innan du registrerar exemplaren igen.

| Metod | Sökväg | Användning |
| --- | --- | --- |
| POST | `/api/auth/login` | Loggar in med ett administratörskonto. |
| GET | `/api/discogs/releases` | Söker utgåvor med `artist`, `album`, `format`, `country`, `year` och `page`. Ange minst artist eller album. |
| GET | `/api/discogs/releases/{releaseId}` | Förhandsvisar den valda utgåvan. |
| GET | `/api/music-products` | Läser katalogen för att hitta en produkt med valt `discogsReleaseId`. |
| POST | `/api/music-products` | Importerar en Discogs-utgåva och returnerar produktens ID. |
| POST | `/api/music-products/{productId}/stock` | Registrerar exemplar som redan finns på plats. `price` är försäljningspris. Lyckat svar är HTTP 201 utan svarskropp. |
| GET | `/api/music-products/{id}` | Hämtar produktinformation. |
| GET | `/api/music-products/{id}/stock` | Hämtar lagersaldo per variant. |

JWT skickas som `Authorization: Bearer <token>` och sparas i Reacts minne under sessionen. En omladdning kräver ny inloggning.
