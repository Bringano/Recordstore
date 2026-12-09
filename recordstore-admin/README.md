# Recordstore – butiksadmin

Adminpanel i React, TypeScript och Vite. Kör User Service och Product Service från det befintliga backendprojektet enligt deras konfiguration. Product Service läser `DISCOGS_TOKEN` i sin egen miljö. Frontend behöver ett befintligt administratörskonto från User Service.

## Lokal utveckling

Använd Node.js 22 eller senare. Kör följande i projektmappen.

```sh
npm ci
npm run dev
```

Öppna http://localhost:3000. Som standard vidarebefordrar Vite inloggningen till port 8081 och produktanropen till port 8083, så att webbläsaren kan använda samma ursprung för app och API. Kopiera vid behov `.env.example` till `.env.local` för att byta adresser.

`npm run build` typkontrollerar koden och bygger till `dist/`. `npm run preview` förhandsgranskar bygget lokalt med samma API-proxy. Vid driftsättning behöver webbservern vidarebefordra samma två API-sökvägar till tjänsterna.

## API

| Metod | Sökväg | Användning |
| --- | --- | --- |
| POST | `/api/auth/login` | Skickar e-postadress och lösenord. Läser `token` ur svaret. |
| POST | `/api/music-products` | Importerar en Discogs-utgåva. Fältnamnet `discogsReleasId` följer Java-DTO:n. |
| GET | `/api/music-products/{id}` | Hämtar produktinformation via butikens produkt-ID. |
| GET | `/api/music-products/{id}/stock` | Hämtar rader med antal, reservationer, pris och skick. |

JWT skickas som `Authorization: Bearer <token>` till Product Service och sparas i Reacts minne under sessionen. En omladdning kräver ny inloggning. Backend avgör behörigheten för skyddade anrop.

Den bifogade Product Service kan returnera ett generiskt HTTP 500 både för dubbletter och för misslyckade Discogs-anrop. Panelen visar ett specifikt dubblettmeddelande när API:t svarar med HTTP 409 eller lämnar en igenkännbar feltext. För generiska svar anges båda möjliga orsakerna. Meddelandet kan göras entydigt om Product Service senare returnerar separata felkoder.

Produkt-API:t returnerar inga omslagsbilder. Produktkortet visar därför en vinylillustration och en länk till utgåvan på Discogs.
