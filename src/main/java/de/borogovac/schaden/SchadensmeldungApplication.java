package de.borogovac.schaden;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Startpunkt der Anwendung. @SpringBootApplication schaltet die automatische Konfiguration ein
// und sucht in diesem Paket nach Controllern, Services und Repositories.
@SpringBootApplication
public class SchadensmeldungApplication {
    public static void main(String[] args) {
        // Startet Spring und den eingebauten Webserver.
        SpringApplication.run(SchadensmeldungApplication.class, args);
    }
}
