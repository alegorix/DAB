package be.ifapme.dab.tp2_springboot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Tp2SpringbootApplication implements CommandLineRunner {

    // Déclaration du logger SLF4J lié à cette classe
    private static final Logger logger = LoggerFactory.getLogger(Tp2SpringbootApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(Tp2SpringbootApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("L'application Spring Boot a démarré avec succès !");
        logger.warn("Attention : ceci est un message de niveau WARN.");
        logger.error("Alerte : ceci est une simulation d'erreur ERROR.");
    }
}
