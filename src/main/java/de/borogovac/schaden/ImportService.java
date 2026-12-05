package de.borogovac.schaden;

import jakarta.validation.Validator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Importiert Schäden aus CSV-Text in Blöcken.
 * Jeder Block läuft in einer eigenen Datenbanktransaktion: Scheitert ein Block,
 * bleiben die anderen Blöcke gespeichert.
 *
 * Format (erste Zeile ist die Überschrift, Trennzeichen ist das Semikolon):
 * referenz;art;beschreibung;schadensdatum;name;email
 */
@Service
public class ImportService {

    // So viele Datensätze werden zusammen gespeichert.
    static final int BLOCKGROESSE = 500;

    private final SchadenRepository repository;
    private final Validator validator;
    private final TransactionTemplate transaktion;

    public ImportService(SchadenRepository repository, Validator validator,
                         PlatformTransactionManager transactionManager) {
        this.repository = repository;
        this.validator = validator;
        // TransactionTemplate erlaubt es, Transaktionen selbst pro Block zu starten.
        this.transaktion = new TransactionTemplate(transactionManager);
    }

    // Ablauf: 1. Zeilen lesen und prüfen, 2. blockweise speichern, 3. Ergebnis melden.
    public ImportErgebnis importiere(String csv) {
        List<String> fehler = new ArrayList<>();
        List<Schaden> gueltige = lies(csv, fehler);

        int gespeichert = 0;
        int bloecke = 0;
        // Die Schleife springt in 500er-Schritten durch die Liste.
        for (int start = 0; start < gueltige.size(); start += BLOCKGROESSE) {
            // Der letzte Block kann kleiner sein, deshalb Math.min.
            int ende = Math.min(start + BLOCKGROESSE, gueltige.size());
            // Ausschnitt der Liste von start (einschließlich) bis ende (ausschließlich).
            List<Schaden> block = gueltige.subList(start, ende);
            bloecke++;
            try {
                // Eigene Transaktion: Der Block wird komplett gespeichert oder gar nicht.
                transaktion.executeWithoutResult(s -> repository.saveAllAndFlush(block));
                // Wird nur erreicht, wenn das Speichern geklappt hat.
                gespeichert += block.size();
            } catch (DataIntegrityViolationException e) {
                // Datenbankregel verletzt: Dieser Block ist zurückgerollt, die Schleife läuft weiter.
                fehler.add("Block " + bloecke + " nicht gespeichert (doppelte Referenz?)");
            }
        }
        return new ImportErgebnis(gespeichert, bloecke, fehler);
    }

    // Wandelt den CSV-Text in Objekte um und sammelt fehlerhafte Zeilen.
    private List<Schaden> lies(String csv, List<String> fehler) {
        List<Schaden> ergebnis = new ArrayList<>();
        List<String> zeilen = csv.lines().toList();
        // Beginnt bei 1, weil Zeile 0 die Überschrift ist.
        for (int i = 1; i < zeilen.size(); i++) {
            // Leere Zeilen überspringen.
            if (zeilen.get(i).isBlank()) {
                continue;
            }
            // Zeilennummer so, wie man sie im Editor sieht.
            int nummer = i + 1;
            // Am Semikolon trennen; -1 behält auch leere Felder am Ende.
            String[] feld = zeilen.get(i).split(";", -1);
            // Grundprüfung: genau 6 Felder, Referenz vorhanden und nicht zu lang.
            if (feld.length != 6 || feld[0].isBlank() || feld[0].strip().length() > 40) {
                fehler.add("Zeile " + nummer + ": 6 Felder und eine Referenz (max. 40 Zeichen) nötig");
                continue;
            }
            try {
                // Text in die passenden Typen umwandeln (Enum, Datum).
                SchadenAnfrage anfrage = new SchadenAnfrage(
                        Schadensart.valueOf(feld[1].strip()), feld[2].strip(),
                        LocalDate.parse(feld[3].strip()), feld[4].strip(), feld[5].strip());
                // Dieselben Prüfregeln wie bei der API; leer bedeutet: keine Verstöße.
                if (validator.validate(anfrage).isEmpty()) {
                    ergebnis.add(new Schaden(feld[0].strip(), anfrage));
                } else {
                    fehler.add("Zeile " + nummer + ": Pflichtfeld, E-Mail oder Datum ungültig");
                }
            } catch (IllegalArgumentException | DateTimeParseException e) {
                // valueOf und parse werfen Fehler bei unbekannter Art oder falschem Datum.
                fehler.add("Zeile " + nummer + ": unbekannte Schadensart oder falsches Datum");
            }
        }
        return ergebnis;
    }
}
