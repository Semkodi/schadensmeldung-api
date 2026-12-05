package de.borogovac.schaden;

// Die drei Bearbeitungsstände einer Meldung. Die Reihenfolge ist wichtig.
public enum Status {
    NEU, IN_BEARBEITUNG, ERLEDIGT;

    /** Erlaubt ist nur der nächste Schritt: NEU -> IN_BEARBEITUNG -> ERLEDIGT. */
    public boolean darfWechselnZu(Status ziel) {
        // ordinal() ist die Position in der Liste (NEU = 0, IN_BEARBEITUNG = 1, ERLEDIGT = 2).
        return ziel.ordinal() == ordinal() + 1;
    }
}
