package de.borogovac.schaden;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Nimmt HTTP-Anfragen an. Alle Pfade beginnen mit /api/schaeden.
@RestController
@RequestMapping("/api/schaeden")
public class SchadenController {

    private final SchadenService service;
    private final ImportService importService;

    public SchadenController(SchadenService service, ImportService importService) {
        this.service = service;
        this.importService = importService;
    }

    // POST: neue Meldung. @Valid prüft die Regeln, Antwort ist 201 Created.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Schaden anlegen(@Valid @RequestBody SchadenAnfrage anfrage) {
        return service.anlegen(anfrage);
    }

    // GET: Liste, optional gefiltert mit ?status=NEU.
    @GetMapping
    public List<Schaden> liste(@RequestParam(required = false) Status status) {
        return service.liste(status);
    }

    // GET: eine Meldung; {id} kommt aus der Adresse.
    @GetMapping("/{id}")
    public Schaden finde(@PathVariable Long id) {
        return service.finde(id);
    }

    // PATCH: nur den Status ändern, z. B. ?ziel=IN_BEARBEITUNG.
    @PatchMapping("/{id}/status")
    public Schaden aendereStatus(@PathVariable Long id, @RequestParam Status ziel) {
        return service.aendereStatus(id, ziel);
    }

    // POST: CSV-Text im Anfragekörper importieren.
    @PostMapping(value = "/import", consumes = "text/csv")
    public ImportErgebnis importiere(@RequestBody String csv) {
        return importService.importiere(csv);
    }
}
