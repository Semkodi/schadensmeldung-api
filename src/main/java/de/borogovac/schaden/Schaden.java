package de.borogovac.schaden;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDate;

/** Eine Schadensmeldung, so wie sie in der Datenbank gespeichert wird. */
@Entity
public class Schaden {

    // Primärschlüssel; die Datenbank zählt ihn selbst hoch.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Eigene Kennung je Schaden. unique = true verhindert doppelte Einträge.
    @Column(nullable = false, unique = true, length = 40)
    private String referenz;

    // Das Enum wird als Text gespeichert (z. B. "KFZ"), nicht als Zahl.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Schadensart art;

    @Column(nullable = false, length = 1000)
    private String beschreibung;

    @Column(nullable = false)
    private LocalDate schadensdatum;

    @Column(nullable = false)
    private String kontaktName;

    @Column(nullable = false)
    private String kontaktEmail;

    // Jede neue Meldung beginnt mit dem Status NEU.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.NEU;

    // JPA braucht einen leeren Konstruktor, um Objekte aus der Datenbank zu laden.
    protected Schaden() {
        // wird von JPA benötigt
    }

    // Erzeugt eine neue Meldung aus den geprüften Eingabedaten.
    public Schaden(String referenz, SchadenAnfrage anfrage) {
        this.referenz = referenz;
        this.art = anfrage.art();
        this.beschreibung = anfrage.beschreibung();
        this.schadensdatum = anfrage.schadensdatum();
        this.kontaktName = anfrage.kontaktName();
        this.kontaktEmail = anfrage.kontaktEmail();
    }

    // Ändert den Status nur, wenn der Schritt erlaubt ist.
    public void wechsleStatus(Status ziel) {
        if (!status.darfWechselnZu(ziel)) {
            // Sonst Abbruch mit eigener Fehlermeldung.
            throw new UngueltigerStatusWechsel(status, ziel);
        }
        status = ziel;
    }

    // Getter: nur lesender Zugriff. Daraus entsteht auch die JSON-Antwort.
    public Long getId() { return id; }
    public String getReferenz() { return referenz; }
    public Schadensart getArt() { return art; }
    public String getBeschreibung() { return beschreibung; }
    public LocalDate getSchadensdatum() { return schadensdatum; }
    public String getKontaktName() { return kontaktName; }
    public String getKontaktEmail() { return kontaktEmail; }
    public Status getStatus() { return status; }
}
