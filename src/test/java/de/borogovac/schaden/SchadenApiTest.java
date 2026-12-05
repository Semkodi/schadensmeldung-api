package de.borogovac.schaden;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Startet die ganze Anwendung mit einer Datenbank im Arbeitsspeicher.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test")
@AutoConfigureMockMvc
class SchadenApiTest {

    @Autowired SchadenService service;
    @Autowired ImportService importService;
    @Autowired SchadenRepository repository;
    @Autowired MockMvc mvc;

    // Vor jedem Test die Tabelle leeren, damit Tests sich nicht beeinflussen.
    @BeforeEach
    void leeren() {
        repository.deleteAll();
    }

    // Gültige Beispieldaten für die Tests.
    private SchadenAnfrage beispiel() {
        return new SchadenAnfrage(Schadensart.KFZ, "Steinschlag in der Scheibe",
                LocalDate.of(2026, 11, 3), "Erika Beispiel", "erika@example.com");
    }

    // Erzeugt CSV-Text mit beliebig vielen Zeilen.
    private String csv(int anzahl) {
        StringBuilder text = new StringBuilder("referenz;art;beschreibung;schadensdatum;name;email\n");
        for (int i = 0; i < anzahl; i++) {
            text.append("R-").append(i).append(";HAUSRAT;Wasserschaden;2026-11-01;Max Muster;max@example.com\n");
        }
        return text.toString();
    }

    // Prüft: Ein Schritt darf nicht übersprungen werden.
    @Test
    void statusDarfNurSchrittFuerSchrittWechseln() {
        Long id = service.anlegen(beispiel()).getId();

        assertThrows(UngueltigerStatusWechsel.class, () -> service.aendereStatus(id, Status.ERLEDIGT));
        service.aendereStatus(id, Status.IN_BEARBEITUNG);

        assertEquals(Status.IN_BEARBEITUNG, service.finde(id).getStatus());
    }

    // 1201 Zeilen ergeben 3 Blöcke (500 + 500 + 201).
    @Test
    void importTeiltInBloecke() {
        ImportErgebnis ergebnis = importService.importiere(csv(1201));

        assertEquals(3, ergebnis.bloecke());
        assertEquals(1201, ergebnis.gespeichert());
        assertEquals(1201, repository.count());
    }

    // Block 2 scheitert, Block 1 (500) und Block 3 (100) bleiben gespeichert.
    @Test
    void fehlerhafterBlockWirdZurueckgerolltDieAnderenBleiben() {
        // Zeile im zweiten Block bekommt eine Referenz, die es schon im ersten gibt
        String text = csv(1100).replace("R-700;", "R-1;");

        ImportErgebnis ergebnis = importService.importiere(text);

        assertEquals(600, ergebnis.gespeichert());
        assertEquals(600, repository.count());
        assertEquals(1, ergebnis.fehler().size());
    }

    // Zwei falsche Zeilen werden gemeldet, die richtige wird gespeichert.
    @Test
    void ungueltigeZeilenWerdenGemeldet() {
        String text = csv(1) + "R-x;RAUMSCHIFF;kaputt;2026-11-01;Max;max@example.com\n"
                + "R-y;KFZ;kaputt;2026-11-01;Max;keine-mail\n";

        ImportErgebnis ergebnis = importService.importiere(text);

        assertEquals(1, ergebnis.gespeichert());
        assertEquals(2, ergebnis.fehler().size());
    }

    // Fehlende Pflichtfelder ergeben HTTP 400.
    @Test
    void apiLehntUnvollstaendigeMeldungAb() throws Exception {
        mvc.perform(post("/api/schaeden").contentType(MediaType.APPLICATION_JSON).content("{\"art\":\"KFZ\"}"))
                .andExpect(status().isBadRequest());
    }

    // Anlegen ergibt 201, eine unbekannte ID 404.
    @Test
    void apiLegtAnUndMeldetUnbekannteId() throws Exception {
        String json = """
                {"art":"HAFTPFLICHT","beschreibung":"Vase umgestoßen","schadensdatum":"2026-11-02",
                 "kontaktName":"Erika Beispiel","kontaktEmail":"erika@example.com"}""";
        mvc.perform(post("/api/schaeden").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEU"));
        mvc.perform(get("/api/schaeden/999999")).andExpect(status().isNotFound());
    }
}
