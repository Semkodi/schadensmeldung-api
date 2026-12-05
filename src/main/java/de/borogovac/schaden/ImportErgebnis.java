package de.borogovac.schaden;

import java.util.List;

// Rückmeldung des Imports: Anzahl gespeicherter Schäden, Anzahl Blöcke und Fehlertexte.
public record ImportErgebnis(int gespeichert, int bloecke, List<String> fehler) {
}
