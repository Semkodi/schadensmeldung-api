package de.borogovac.schaden;

// Eigener Fehler, wenn ein Statusschritt nicht erlaubt ist.
public class UngueltigerStatusWechsel extends RuntimeException {
    public UngueltigerStatusWechsel(Status von, Status nach) {
        super("Wechsel von " + von + " nach " + nach + " ist nicht erlaubt");
    }
}
