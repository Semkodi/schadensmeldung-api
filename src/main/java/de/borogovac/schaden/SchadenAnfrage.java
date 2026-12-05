package de.borogovac.schaden;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Eingabedaten für eine neue Meldung. Die Regeln stehen direkt an den Feldern. */
public record SchadenAnfrage(
        // Pflichtfeld.
        @NotNull Schadensart art,
        // Nicht leer und höchstens 1000 Zeichen.
        @NotBlank @Size(max = 1000) String beschreibung,
        // Pflichtfeld; das Datum darf nicht in der Zukunft liegen.
        @NotNull @PastOrPresent LocalDate schadensdatum,
        // Name darf nicht leer sein.
        @NotBlank @Size(max = 255) String kontaktName,
        // Muss wie eine E-Mail-Adresse aussehen.
        @NotBlank @Email @Size(max = 255) String kontaktEmail) {
}
