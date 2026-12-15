# Kapselkreis

Kaffeemaschine und Kapseln im Abo, leere Kapseln gehen zurück in den Kreislauf (5 Rappen Bonus pro Stück).
Full-Stack-Prototyp für Modul 245 (React, Spring Boot, relationale Datenbank). Idee und Ziele stammen aus dem Miro-Board.

**Live-URL:** _nach dem Deployment hier eintragen_ · **Miro-Board:** _Link `miro.com/app/board/…` hier eintragen_

## 1 Analyse

### 1.1 Technologie-Stack

| Teil | Wahl | Begründung |
|---|---|---|
| Frontend | Vite + React + React Router | Schnell, einfach, reine SPA. Next.js oder Remix bringen serverseitiges Rendern, das ein Prototyp mit REST-Backend nicht braucht. |
| Backend | Spring Boot 3.5, Java 21 (vorgegeben) | REST, Validierung und JPA sind eingebaut. |
| Datenbank | PostgreSQL in Produktion, H2 (Datei) lokal | Gleiche SQL-Migrationen (Flyway) für beide. Die Tests laufen in der CI gegen beide. |
| Deployment | Docker, Render (PaaS) | Ein Container enthält Backend und gebautes Frontend. `render.yaml` richtet Datenbank und Dienst ein. |

### 1.2 Anforderungen

Funktional:
- F1 Kaffees und Abo-Modelle ansehen, Kaffees nach Stärke filtern (Barista-Tipp pro Kaffee).
- F2 Abo bestellen (Modell, Kaffee, Adresse) und einen Abo-Code erhalten.
- F3 Abo ansehen, ändern (Modell, Kaffee, Adresse), pausieren, kündigen und löschen.
- F4 Kapselrückgabe erfassen: Zähler, Verlauf und Bonus. Mehr zurückgeben als geliefert ist nicht möglich.
- F5 Rückgabequote anzeigen (Ziel aus Miro: mindestens 70 %).
- F6 Admin: Kaffees und Modelle erstellen, ändern, löschen (CRUD), Lieferungen erfassen.

Nicht-funktional:
- N1 Sicherheit: Schreibzugriff auf den Katalog und alle Admin-Funktionen nur mit `X-Admin-Key`. Produktion startet ohne gesetzten Schlüssel nicht. Der Abo-Code ist ein zufälliger UUID, die interne ID wird nie nach aussen gegeben.
- N2 Datenpersistenz: Daten liegen in der Datenbank, Schema nur über Flyway-Migrationen (`ddl-auto=validate`).
- N3 Datenschutz: Ein Kunde kann sein Abo samt Personendaten selbst löschen.
- N4 Bedienbarkeit: Ein Seitenlayout für Handy und Desktop, verständliche Fehlermeldungen.

## 2 Aufbau

### 2.1 Architektur

```mermaid
flowchart LR
  B[Browser<br/>React-SPA] -- "JSON über HTTPS /api" --> S[Spring Boot<br/>REST-API]
  S -- JPA --> D[(PostgreSQL)]
  subgraph "Render (Docker-Container)"
    S
  end
```

Frontend und API laufen unter derselben Adresse, daher braucht es kein CORS. Fehler kommen als `application/problem+json` mit `detail`.

### 2.2 REST-Endpunkte

| Methode | Pfad | Zweck | Zugriff |
|---|---|---|---|
| GET | `/api/plans`, `/api/coffees` (+ `/{id}`) | Katalog lesen | öffentlich |
| POST/PUT/DELETE | `/api/plans`, `/api/coffees` (+ `/{id}`) | Katalog pflegen | Admin-Key |
| POST | `/api/subscriptions` | Abo bestellen | öffentlich |
| GET/PUT/DELETE | `/api/subscriptions/{code}` | Abo lesen, ändern, löschen | Abo-Code |
| POST/GET | `/api/subscriptions/{code}/returns` | Rückgabe erfassen, Verlauf | Abo-Code |
| GET | `/api/stats` | Rückgabequote | öffentlich |
| GET | `/api/admin/subscriptions` | alle Abos | Admin-Key |
| POST | `/api/admin/subscriptions/{code}/deliveries` | Lieferung erfassen | Admin-Key |

### 2.3 Datenmodell

```mermaid
erDiagram
  PLAN ||--o{ SUBSCRIPTION : "wird gewählt in"
  COFFEE ||--o{ SUBSCRIPTION : "wird gewählt in"
  SUBSCRIPTION ||--o{ CAPSULE_RETURN : hat
  PLAN { bigint id PK  string name  int capsules_per_month  decimal monthly_price  boolean machine_included }
  COFFEE { bigint id PK  string name  string origin  int intensity  string flavor_notes  string brew_tip }
  SUBSCRIPTION { bigint id PK  string access_code UK  string customer_name  string email  string address  string status  int delivered_capsules  int returned_capsules  bigint version }
  CAPSULE_RETURN { bigint id PK  int quantity  timestamp returned_at }
```

Die Datenbank erzwingt zusätzlich `returned_capsules between 0 and delivered_capsules`. Das Feld `version` verhindert, dass zwei gleichzeitige Rückgaben das Limit überschreiten.

## 3 Risiken

Eintrittswahrscheinlichkeit (W) und Schwere (S) von 1 (tief) bis 3 (hoch). Prio = W × S.
**Verantwortlich und Termin müsst ihr noch eintragen** (Bewertungskriterium HZ 1c, Stufe 3).

| # | Risiko (aus Miro) | W | S | Prio | Auswirkung | Massnahme | Verantwortlich | Bis |
|---|---|---|---|---|---|---|---|---|
| R1 | Niemand schickt Kapseln zurück | 3 | 3 | 9 | Hauptziel (70 %) verfehlt, Geschäftsidee trägt nicht | Bonus pro Kapsel, Rückgabe in der App mit einem Klick, Quote sichtbar | _Name_ | _Datum_ |
| R2 | Rückgabe ist zu aufwendig | 2 | 3 | 6 | Kunden geben auf | Rückgabe im Prototyp testen (Nutzerfeedback), im Konzept Abholung bei Lieferung prüfen | _Name_ | _Datum_ |
| R3 | Warum bei uns kaufen? Es gibt ähnliche Modelle | 3 | 2 | 6 | Kein Wachstum (Ziel 10–20 % pro Jahr) | Alleinstellung Kreislauf und Barista-Tipps, Vergleich mit Nespresso-Rücknahme im PoC | _Name_ | _Datum_ |
| R4 | Zu teuer für Kunden | 2 | 2 | 4 | Kaum Abschlüsse | Preise mit Ersparnis-Ziel (20 %) rechnen, günstiges Einsteigermodell | _Name_ | _Datum_ |
| R5 | Zu wenig Kaffeesorten | 2 | 1 | 2 | Weniger Auswahl | Katalog per Admin pflegbar, Sorten ohne Codeänderung ergänzen | _Name_ | _Datum_ |
| R6 | Technisch: Gratis-Hosting schläft ein, Datenbank läuft nach 30 Tagen ab | 3 | 2 | 6 | Demo startet langsam oder Daten weg | Demo kurz vorher aufwecken, Seed-Daten per Migration wiederherstellbar, Lokalstart per Docker Compose als Rückfall | _Name_ | _Datum_ |
| R7 | Technisch: Kapselzähler wird bei gleichzeitigen Rückgaben falsch | 1 | 2 | 2 | Falsche Quote | Optimistic Locking und Datenbank-Check (umgesetzt) | _Name_ | erledigt |

## 4 Entwicklung und Tests

Lokal starten:

```bash
docker compose up --build        # App mit PostgreSQL unter http://localhost:8080 (Admin-Key: demo-admin)
# oder getrennt:
cd backend && mvn spring-boot:run   # API auf :8080, H2-Datei in backend/data
cd frontend && npm install && npm run dev   # Oberfläche auf :5173, leitet /api weiter
```

Tests:

| Ebene | Anzahl | Befehl | Inhalt |
|---|---|---|---|
| Backend (MockMvc, volle Spring-App) | 15 | `cd backend && mvn verify` | Katalog, Bestellung, Validierung, Ändern, Kündigen, Rückgabe, Limit, Löschen, Admin-Schutz, CRUD, Lieferung |
| Frontend (Vitest) | 8 | `cd frontend && npm test` | Anzeige, Filter, Bestellung, Rückgabe, Fehlermeldungen, Admin-Login |
| Klick-Test (Playwright) | 1 Ablauf | `docker compose up -d`, dann `cd e2e && npm i && node smoke.mjs` | Bestellen bis Admin mit Screenshots in `e2e/screenshots` |

Die GitHub Action `.github/workflows/ci.yml` führt Backend-Tests gegen H2 und PostgreSQL, Frontend-Tests und den Klick-Test aus.

### Testergebnisse

_Hier nach dem ersten CI-Lauf eintragen: Status (grün/rot), Screenshots aus `e2e/screenshots`, Schlussfolgerung._

Stand bei der Übergabe: Frontend-Tests 8 von 8 bestanden, Frontend-Build erfolgreich. Backend-Tests, Docker-Build und Klick-Test wurden in der Erstellungsumgebung **nicht** ausgeführt (Maven Central war gesperrt). Bitte zuerst `mvn verify` laufen lassen und Fehler beheben.

### Deployment (Render)

1. Repository auf GitHub pushen.
2. In Render: New → Blueprint → Repository wählen (`render.yaml` wird gelesen).
3. Der Admin-Key wird generiert und steht unter Environment des Dienstes.

Grenzen des Gratis-Tarifs: Der Dienst schläft nach 15 Minuten ein (erster Aufruf dauert etwa eine Minute), die Gratis-Datenbank läuft nach 30 Tagen ab ([Render-Doku](https://render.com/docs/free)).

## 5 Takeaways

_Hier eigene Takeaways eintragen._

## Quellen
- [Render: Deploy for Free](https://render.com/docs/free)
- [BAFU: Aluminiumverpackungen](https://www.bafu.admin.ch/de/aluminiumverpackungen) (Recycling spart bis zu 95 % Energie)
- [Swiss Recycle: Faktenblatt Nespresso](https://swissrecycle.ch/fileadmin/user_upload/pdfs/Faktenblaetter/Kaffeekapseln/FB_Nespresso_final.pdf)
