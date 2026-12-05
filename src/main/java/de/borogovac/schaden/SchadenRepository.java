package de.borogovac.schaden;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Zugriff auf die Datenbank. JpaRepository bringt save, findById, findAll usw. schon mit.
public interface SchadenRepository extends JpaRepository<Schaden, Long> {
    // Spring leitet die Abfrage aus dem Methodennamen ab: alle Schäden mit diesem Status.
    List<Schaden> findByStatus(Status status);
}
