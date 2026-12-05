package de.borogovac.schaden;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Die Geschäftslogik. Der Controller ruft nur diese Klasse auf. */
@Service
public class SchadenService {

    private final SchadenRepository repository;

    // Spring übergibt das Repository automatisch (Dependency Injection).
    public SchadenService(SchadenRepository repository) {
        this.repository = repository;
    }

    // Neue Meldung speichern; UUID erzeugt eine eindeutige Referenz.
    @Transactional
    public Schaden anlegen(SchadenAnfrage anfrage) {
        return repository.save(new Schaden(UUID.randomUUID().toString(), anfrage));
    }

    // Ohne Filter alle Schäden, sonst nur die mit dem gewünschten Status.
    @Transactional(readOnly = true)
    public List<Schaden> liste(Status status) {
        return status == null ? repository.findAll() : repository.findByStatus(status);
    }

    // Einen Schaden suchen oder einen Fehler werfen, wenn es ihn nicht gibt.
    @Transactional(readOnly = true)
    public Schaden finde(Long id) {
        return repository.findById(id).orElseThrow(() -> new SchadenNichtGefunden(id));
    }

    // Innerhalb der Transaktion speichert JPA die Änderung am Objekt automatisch.
    @Transactional
    public Schaden aendereStatus(Long id, Status ziel) {
        Schaden schaden = finde(id);
        schaden.wechsleStatus(ziel);
        return schaden;
    }
}
