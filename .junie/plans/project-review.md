---
sessionId: session-261123-183755-gvhs
---

# Genomgång av Projektet

## Vad som är Bra ✅

### 1. Multi-stage Dockerfile för Garage (`garage/Dockerfile`)

- Bra användning av multi-stage build — kopierar bara binärfilen från `dxflrs/garage:v2.5.0` till en lättviktig
  Alpine-bas.
- Hanterar Windows-radbrytningar (`\r`) automatiskt med `sed`, vilket är ett vanligt problem på Windows.
- Tydliga kommentarer på svenska som förklarar varje steg.

### 2. Init-skriptet (`garage/init-garage.sh`)

- Använder `set -e` för att stoppa vid fel.
- Väntar på att Garage RPC-porten (3901) är tillgänglig innan den fortsätter.
- Detekterar om det är en ny installation genom att kolla layout-versionen — undviker onödig omkonfigurering vid
  omstart.
- Skapar layout, API-nyckel, bucket och kopplar ihop dem automatiskt.
- Avslutar med `wait` för att hålla containern igång.

### 3. S3-konfiguration (`S3Config.java`)

- Ren och tydlig konfiguration av både `S3Client` och `S3Presigner` som separata beans.
- Använder `pathStyleAccessEnabled(true)` vilket är nödvändigt för Garage (som inte stöder virtual-hosted styles).
- Endpoint, region och credentials hämtas från `application.properties`.

### 4. S3Service (`S3Service.java`)

- Presigned URLs för upload och download — bra mönster för direkt upload till S3 från klienten.
- CORS konfigureras automatiskt vid start via `@PostConstruct`.
- Tydliga metoder för `listFiles`, `generatePresignedUploadUrl` och `generatePresignedDownloadUrl`.

### 5. Security-konfiguration (`SecurityConfig.java`)

- Bra hantering av SPA-vänligt 401-svar för `/api/**`-endpointar istället för redirect.
- OpenID Connect-integration med Google är väl implementerad med `oidcUserService()`.
- CSRF-hantering i frontend (`files.jte`) med meta-tagger och `apiRequest`-wrapper är genomtänkt.

### 6. Frontend (`files.jte`)

- `apiRequest`-wrapper hanterar CSRF-token automatiskt för icke-GET-metoder.
- Hanterar 401/403 genom att ladda om sidan (vilket redirectar till login).
- Använder `redirect: 'manual'` för att undvika CORS-problem vid OAuth-redirects.

### 7. docker-compose.yaml

- Enkel och tydlig konfiguration av PostgreSQL och Garage.
- Garage-konfigurationen mountas som volume (`garage.toml`), vilket gör det enkelt att ändra konfiguration.

---

## Problem och Konstigheter ⚠️

### KRITISKA — Säkerhetsrisker

#### 1. Hemliga nycklar i `application.properties` (Kritisk!)

**Fil:** `src/main/resources/application.properties` (rad 9–14)

```
spring.security.oauth2.client.registration.github.client-id=c6f73866092e281e2152
spring.security.oauth2.client.registration.github.client-secret=ac09e064553b6df7cd17e68735ed1477375d2ea0
s3.access-key=GK7a76b746b10c77c41f4eeef3
s3.secret-key=29d9f42261050416d1046ef1c3a39aa59ec07589b9cac756b4e409732a1be3e0
```

**Problem:** Alla hemliga nycklar (GitHub client-secret, S3 access key och secret key) ligger i klartext i källkoden.
Detta är en allvarlig säkerhetsrisk:

- Nycklarna hamnar i version control (git).
- Vem som helst som har tillgång till koden kan använda dessa nycklar.
- GitHub client-secret är offentligt synlig i filen.

**Förslag:** Använd environment variables eller en `.env`-fil som är `.gitignore`:d. Lägg till `application.properties`
i `.gitignore` eller använd Spring Profiles med `application-local.properties`.

#### 2. Hemliga nycklar i `garage.toml` (Kritisk!)

**Fil:** `garage/garage.toml` (rad 9, 26–27)

```
rpc_secret = "ca4191aa1c56ab8bdd1d085dc6898f87e35a500aa6d66e909073ca6d2772fb37"
admin_token = "wXKG9Bco1z9r5aA9385Y2fOy5OfeyM0rtb8/RJNP9Is="#
metrics_token = "01RE6GPwmSeu0yXf80ZksUzTfbRNFh+FCJ3EnPXgIoE="#
```

**Problem:** Garage RPC-secret, admin-token och metrics-token ligger i klartext. Dessa borde genereras dynamiskt eller
läsas från environment variables.

#### 3. Data lagras i `/tmp` i Garage

**Fil:** `garage/garage.toml` (rad 1–2)

```
metadata_dir = "/tmp/meta"
data_dir = "/tmp/data"
```

**Problem:** All data lagras i `/tmp` inne i containern. Det betyder att:

- All data försvinner när containern stoppas/startas om.
- Det finns ingen persistent lagring kopplad till Garage.
- För en demo är detta acceptabelt, men det bör dokumenteras.

**Förslag:** Om persistent lagring önskas, lägg till volumes i `docker-compose.yaml` för Garage-data.

---

### VIKTIGA — Arkitektur och Design

#### 4. Ingen `.gitignore` för känsliga filer

**Problem:** Det finns ingen `.gitignore`-fil som exkluderar `application.properties` eller `garage.toml`. Alla hemliga
nycklar hamnar i git-historiken.

**Förslag:** Skapa en `.gitignore` som exkluderar:

- `application-local.properties`
- `garage/garage.toml` (eller använd environment variables)
- `target/`
- `*.iml`
- `.idea/`

#### 5. Bucket-name är hardcodad

**Fil:** `S3Service.java` (rad 24)

```
private static final String BUCKET_NAME = "my-bucket";
```

**Problem:** Bucket-namnet är hardcodat istället för att hämtas från konfiguration. Det gör det svårt att ändra utan att
kompilera om.

**Förslag:** Lägg till `s3.bucket-name` i `application.properties` och använd `@Value` för att hämta det.

#### 6. CORS tillåter alla origin

**Fil:** `S3Service.java` (rad 38)

```
.allowedOrigins("*")
```

**Problem:** CORS tillåter alla domäner att göra förfrågningar till S3-bucketen. För en demo är detta acceptabelt, men
för produktion bör detta begränsas.

#### 7. Inget healthcheck för Garage i docker-compose

**Fil:** `docker-compose.yaml` (rad 22–26)

Healthcheck är kommenterad bort:

```
#    healthcheck:
#      test: [ "CMD", "garage", "status" ]
#      interval: 10s
#      timeout: 5s
#      retries: 5
```

**Problem:** Utan healthcheck vet Spring Boot inte när Garage är redo att ta emot förfrågningar. Detta kan leda till att
applikationen startar innan Garage är klar.

**Förslag:** Aktivera healthcheck eller använd `depends_on` med condition.

#### 8. `s3.access-key` verkar klippas

**Fil:** `application.properties` (rad 13)

```
s3.access-key=GK7a76b746b10c77c41f4eeef3
```

**Problem:** Access-nyckeln ser kort ut (24 tecken). Garage genererar vanligtvis längre nycklar. Det kan vara att
nyckeln klippts vid kopiering, eller att `init-garage.sh` skriptet inte hämtar hela nyckeln korrekt.

I `init-garage.sh` (rad 40):

```
KEY_ID=$(garage key list | grep "my-admin-key" | awk '{print $1}')
```

Detta ser korrekt ut, men verifiera att nyckeln i `application.properties` matchar den som faktiskt skapades i Garage.

---

### MINDRE — Kodkvalitet

#### 9. Testklassen är tom

**Fil:** `src/test/java/org/example/spring26/devicelink/DeviceLinkTest.java`

**Problem:** Testklassen har inga testmetoder. Den startar en PostgreSQL-container via Testcontainers men gör inget.

**Förslag:** Antingen lägg till testmetoder eller ta bort filen om den inte används.

#### 10. Package-namn i testklass

**Fil:** `src/test/java/org/example/spring26/devicelink/DeviceLinkTest.java`

**Problem:** Package heter `devicelink` men det finns ingen `devicelink`-mapp i `src/main`. Det ser ut som en rest från
ett annat projekt.

#### 11. `System.err.println` i S3Service

**Fil:** `S3Service.java` (rad 45)

```
System.err.println("Could not set CORS: " + e.getMessage());
```

**Problem:** Använder `System.err` istället för en logger. Resten av projektet använder SLF4J-loggare konsekvent.

**Förslag:** Byt till `log.error()` med en SLF4J-logger.

#### 12. Felaktig variabelnamn

**Fil:** `S3Service.java` (rad 62)

```
.putObjectRequest(objectRequst -> objectRequst
```

**Problem:** `objectRequst` är ett stavfel — bör vara `objectRequest`.

#### 13. `oidcUserServiceLight()` används aldrig

**Fil:** `SecurityConfig.java` (rad 90–100)

**Problem:** Metoden är markerad som "Alternative implementation" men används aldrig. Den kan vara bra som referens, men
överväg att ta bort den eller dokumentera varför den finns.

#### 14. `/signup`-länk leder ingenstans

**Fil:** `index.jte` (rad 57)

```
<a href="/signup" class="button">Sign Up</a>
```

**Problem:** Det finns ingen `/signup`-endpoint i någon controller. Länken kommer att ge 404.

#### 15. OAuth2-konfiguration för Google saknas

**Fil:** `application.properties`

**Problem:** Endast GitHub OAuth2-konfiguration finns (`client-id` och `client-secret`). Men `SecurityConfig` och
`HomeController` refererar till OpenID Connect (OIDC) som vanligtvis används med Google. Det finns ingen
Google-konfiguration i properties-filen.

Om Google OIDC ska användas, lägg till:

```
spring.security.oauth2.client.registration.google.client-id=...
spring.security.oauth2.client.registration.google.client-secret=...
spring.security.oauth2.client.registration.google.provider=google
spring.security.oauth2.client.registration.google.scope=openid,profile,email
```

#### 16. `HELP.md` och `LINKS.md` i rotmappen

**Problem:** `LINKS.md` innehåller känsliga länkar till Google Console och OAuth-godkännanden. Överväg att inte
inkludera denna fil i version control eller ta bort känsliga länkar.

---

## Sammanfattning

| Prioritet | Antal | Beskrivning                          |
|-----------|-------|--------------------------------------|
| Kritisk   | 3     | Hemliga nycklar i klartext i källkod |
| Viktig    | 5     | Arkitektur- och designproblem        |
| Mindre    | 8     | Kodkvalitet, stavfel, oanvänd kod    |

Projektet har en solid grund med bra mönster för S3-integration, presigned URLs, och OAuth2/OIDC-hantering. De största
problemen är säkerhetsrelaterade — alla hemliga nycklar bör flyttas till environment variables eller en `.env`-fil som
inte hamnar i version control.

# Delivery Steps

### Step 1: Genomgång av hela projektet

En komplett genomgång av projektet har genomförts. Alla filer har granskats och en detaljerad rapport har producerats
med:

- **9 bra saker** som projektet gör väl (multi-stage Dockerfile, init-skript, S3-konfiguration, presigned URLs,
  SPA-vänlig security, CSRF-hantering, etc.)
- **3 kritiska problem** — hemliga nycklar i klartext i `application.properties` och `garage.toml`, samt data i `/tmp`
- **5 viktiga problem** — saknad `.gitignore`, hardcodad bucket-name, öppen CORS, inaktiverat healthcheck, och
  potentiellt klippt access-key
- **8 mindre problem** — tom testklass, felaktigt package-namn, `System.err` istället för logger, stavfel, oanvänd kod,
  dödlänk till `/signup`, saknad Google OAuth2-konfiguration, och känsliga länkar i `LINKS.md`
