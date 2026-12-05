# Anleitung: So ist die Schadensmeldung-API aufgebaut

## Die Idee

Ausgangspunkt war der Schadensmelder einer Makler-Website, in dem man einen Schaden in vier Schritten meldet.
Dieser Prototyp bildet die Serverseite dazu mit Java ab; der Einsatz beim Makler ist geplant. Zusätzlich kommt ein CSV-Import in Blöcken dazu.

## Voraussetzungen

- Java 21 (JDK)
- Ein Editor mit Java-Unterstützung, zum Beispiel IntelliJ IDEA
- Maven muss nicht installiert sein, der Wrapper `mvnw` liegt bei

## Aufbau Schritt für Schritt

| Schritt | Datei | Was passiert |
|---|---|---|
| 1 | `pom.xml` | Spring Boot mit Web, Validation, Data JPA, H2 und Test einbinden |
| 2 | `SchadensmeldungApplication` | Startpunkt der Anwendung |
| 3 | `Schadensart`, `Status` | Feste Werte als Enum, mit der Regel für Statuswechsel |
| 4 | `Schaden` | Die Datenbanktabelle als Java-Klasse |
| 5 | `SchadenAnfrage` | Eingabedaten mit Prüfregeln |
| 6 | `SchadenRepository` | Zugriff auf die Datenbank |
| 7 | `SchadenService` | Regeln: anlegen, suchen, Status ändern |
| 8 | `SchadenController` | Die Adressen der REST-API |
| 9 | `FehlerBehandlung` und eigene Fehlerklassen | Passende Antworten: 404 und 409 |
| 10 | `ImportService`, `ImportErgebnis` | CSV lesen, prüfen und blockweise speichern |
| 11 | `SchadenApiTest` | Sechs Tests für Regeln, Import und API |

## Der Weg einer Anfrage

```
POST /api/schaeden
  -> SchadenController   nimmt das JSON an und prüft es (@Valid)
  -> SchadenService      erzeugt eine Referenz und das Objekt
  -> SchadenRepository   speichert in der Datenbank
  <- Antwort 201 mit der gespeicherten Meldung
```

## Der Import in Blöcken

1. Jede Zeile wird gelesen und geprüft. Fehlerhafte Zeilen werden mit Zeilennummer gemeldet.
2. Die gültigen Datensätze werden in Blöcke zu 500 geteilt.
3. Jeder Block läuft in einer eigenen Transaktion.
4. Verletzt ein Block eine Datenbankregel (doppelte Referenz), wird nur dieser Block zurückgerollt.

Beispiel aus dem Test: 1100 Zeilen, im zweiten Block steht eine doppelte Referenz.
Block 1 (500) und Block 3 (100) bleiben gespeichert, also 600 Datensätze.

## Testen und starten (Windows PowerShell)

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

In einem zweiten Terminal:

```powershell
curl.exe -H "Content-Type: text/csv; charset=utf-8" --data-binary "@beispiele/schaeden.csv" http://127.0.0.1:8080/api/schaeden/import
Invoke-RestMethod http://127.0.0.1:8080/api/schaeden | Format-Table
Invoke-RestMethod -Method Patch "http://127.0.0.1:8080/api/schaeden/1/status?ziel=IN_BEARBEITUNG"
```

## Typische Stolpersteine

| Problem | Lösung |
|---|---|
| `Failed setting boot class path` | `JAVA_HOME` zeigt auf eine defekte Installation. Auf ein funktionierendes JDK 21 setzen. |
| Warnungen `Null type safety` in VS Code | Nur Editor-Hinweise. Einstellung `java.compile.nullAnalysis.mode` auf `disabled`. |
| `KÃ¼che` statt `Küche` | Anzeige in Windows PowerShell 5.1. Im Browser stimmt die Darstellung. |
| 409 beim Statuswechsel | Gewollt: Ein Schritt darf nicht übersprungen werden. |
| Zweiter Import meldet doppelte Referenz | Gewollt. Zum Zurücksetzen die API stoppen und den Ordner `daten` löschen. |

## Nächste Ideen

- Anmeldung und Rollen
- Eine kleine React-Oberfläche für das Formular
- PostgreSQL statt H2
