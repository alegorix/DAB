package be.ifapme.dab.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import be.ifapme.dab.model.Livre;

@RestController
public class HelloController {

    // Route 1 : renvoie du texte brut
    @GetMapping("/hello")
    public String direBonjour() {
        return "Bienvenue dans le cours DAB avec Spring Boot !";
    }

    // Route 2 : renvoie un objet Java sérialisé automatiquement en JSON par Jackson
    @GetMapping("/livre")
    public Livre getLivre() {
        return new Livre("Clean Code", "Robert C. Martin", 2008);
    }

    // Route 3 (Bonus pour introduire le référentiel) : renvoie une liste JSON
    @GetMapping("/livres")
    public List<Livre> getListeLivres() {
        return List.of(
            new Livre("Clean Code", "Robert C. Martin", 2008),
            new Livre("Design Patterns", "Erich Gamma", 1994),
            new Livre("Spring in Action", "Craig Walls", 2022)
        );
    }

    // Route 4 (Bonus) : récupération d'un paramètre dans l'URL
    @GetMapping("/hello/{prenom}")
    public String direBonjourPersonnalise(@PathVariable String prenom) {
        return "Bonjour " + prenom + " !";
    }
}
