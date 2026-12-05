package de.borogovac.schaden;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Übersetzt eigene Fehler in passende HTTP-Antworten. */
@RestControllerAdvice
public class FehlerBehandlung {

    // Unbekannte ID ergibt HTTP 404.
    @ExceptionHandler(SchadenNichtGefunden.class)
    public ProblemDetail nichtGefunden(SchadenNichtGefunden e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // Verbotener Statuswechsel ergibt HTTP 409 (Konflikt).
    @ExceptionHandler(UngueltigerStatusWechsel.class)
    public ProblemDetail falscherWechsel(UngueltigerStatusWechsel e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
