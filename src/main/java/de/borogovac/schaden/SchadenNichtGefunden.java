package de.borogovac.schaden;

// Eigener Fehler, wenn es zu einer ID keinen Datensatz gibt.
public class SchadenNichtGefunden extends RuntimeException {
    public SchadenNichtGefunden(Long id) {
        super("Kein Schaden mit der ID " + id);
    }
}
