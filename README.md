# schadensmeldung-api

**Prototyp** (Einsatz beim Makler geplant): eine REST-API zum Erfassen von Versicherungsschäden mit Java 21 und Spring Boot.
Die Idee stammt vom Schadensmelder einer Makler-Website. Noch ist die API dort **nicht** im Einsatz; vorher fehlen unter anderem Anmeldung, Rechte und HTTPS.

## Funktionen

- Schäden anlegen, auflisten, nach Status filtern
- Eingaben prüfen (Pflichtfelder, E-Mail, Datum nicht in der Zukunft)
- Status nur Schritt für Schritt: NEU, IN_BEARBEITUNG, ERLEDIGT
- CSV-Import in 500er-Blöcken, jeder Block in eigener Transaktion

## Starten

Benötigt Java 21.

```
./mvnw spring-boot:run
./mvnw test
```

Die API läuft dann nur lokal auf http://127.0.0.1:8080. Es gibt keine Anmeldung.

## Beispiele

| Methode | Pfad | Zweck |
|---|---|---|
| POST | /api/schaeden | neue Meldung (JSON) |
| GET | /api/schaeden?status=NEU | Liste |
| GET | /api/schaeden/1 | eine Meldung |
| PATCH | /api/schaeden/1/status?ziel=IN_BEARBEITUNG | Status ändern |
| POST | /api/schaeden/import | CSV (Content-Type text/csv), siehe `beispiele/schaeden.csv` |

```
curl -H "Content-Type: text/csv; charset=utf-8" --data-binary @beispiele/schaeden.csv http://127.0.0.1:8080/api/schaeden/import
```

## Aufbau

Eine ausführliche Beschreibung steht in der [ANLEITUNG.md](ANLEITUNG.md).

Controller (HTTP) → Service (Regeln) → Repository (Datenbank H2).

## Grenzen

- Das CSV-Format ist einfach gehalten: kein Semikolon innerhalb eines Feldes.
- Keine Anmeldung und keine Rechte.
