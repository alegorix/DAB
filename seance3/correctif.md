# Corrigés & Code Pas-à-Pas : TP de la Séance 3

**Module :** DAB — Développement d'application back end

**Thème :** Architecture 3-tiers (`Controller` $\rightarrow$ `Service` $\rightarrow$ `Repository`), Inversion de Contrôle (IoC), Injection de Dépendances par constructeur et vérification du Pattern Singleton.

## 1. Structure complète du projet `tp3-architecture`

Avant de coder, vérifiez que votre arborescence dans `src/main/java` respecte bien la hiérarchie des sous-packages sous le package racine `be.ifapme.dab` :

```text
tp3-architecture/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── be/ifapme/dab/
                ├── Tp3ArchitectureApplication.java    <-- Point d'entrée Spring Boot
                ├── model/
                │   └── Livre.java                     <-- Entité / Modèle de données
                ├── repository/
                │   └── LivreRepository.java           <-- Couche Accès aux données (@Repository)
                ├── service/
                │   └── LivreService.java              <-- Couche Logique métier (@Service)
                └── controller/
                    └── LivreController.java           <-- Couche Présentation REST (@RestController)
```

## 2. Configuration Maven (`pom.xml`)

Générez le projet sur [start.spring.io](https://start.spring.io) avec **Maven**, **Java 17** (ou 21), `Group: be.ifapme.dab`, `Artifact: tp3-architecture` et l'unique dépendance **Spring Web** (`spring-boot-starter-web`).

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" 
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.4.0</version>
        <relativePath/>
    </parent>
    
    <groupId>be.ifapme.dab</groupId>
    <artifactId>tp3-architecture</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>tp3-architecture</name>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## 3. Code complet des classes (TP 1 + TP 2 intégrés)

### Étape 1 : La classe principale (`Tp3ArchitectureApplication.java`)

*Emplacement :* `src/main/java/be/ifapme/dab/Tp3ArchitectureApplication.java`

```java
package be.ifapme.dab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Tp3ArchitectureApplication {

    public static void main(String[] args) {
        SpringApplication.run(Tp3ArchitectureApplication.class, args);
    }
}
```

### Étape 2 : Le Modèle (`Livre.java`)

*Emplacement :* `src/main/java/be/ifapme/dab/model/Livre.java`

*Points d'attention :* Ne pas oublier le constructeur vide par défaut (utile pour la désérialisation JSON) ainsi que tous les **getters et setters publics** indispensables à Jackson.

```java
package be.ifapme.dab.model;

public class Livre {

    private Long id;
    private String titre;
    private String auteur;
    private int annee;
    private boolean disponible;

    // Constructeur vide
    public Livre() {
    }

    // Constructeur complet
    public Livre(Long id, String titre, String auteur, int annee, boolean disponible) {
        this.id = id;
        this.titre = titre;
        this.auteur = auteur;
        this.annee = annee;
        this.disponible = disponible;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
}
```

### Étape 3 : La couche Accès aux données (`LivreRepository.java`)

*Emplacement :* `src/main/java/be/ifapme/dab/repository/LivreRepository.java`

*Rôle :* Simule une base de données en mémoire. L'annotation `@Repository` indique à Spring d'instancier cette classe au démarrage et de la placer dans son conteneur IoC.

```java
package be.ifapme.dab.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import be.ifapme.dab.model.Livre;

@Repository
public class LivreRepository {

    private final List<Livre> baseDeDonneesLivres = new ArrayList<>();

    public LivreRepository() {
        // Initialisation d'un jeu de données simulé
        baseDeDonneesLivres.add(new Livre(1L, "Clean Code", "Robert C. Martin", 2008, true));
        baseDeDonneesLivres.add(new Livre(2L, "Design Patterns", "Erich Gamma", 1994, false));
        baseDeDonneesLivres.add(new Livre(3L, "Spring in Action", "Craig Walls", 2022, true));
        baseDeDonneesLivres.add(new Livre(4L, "Effective Java", "Joshua Bloch", 2018, true));
    }

    public List<Livre> findAll() {
        return baseDeDonneesLivres;
    }

    public Optional<Livre> findById(Long id) {
        return baseDeDonneesLivres.stream()
                .filter(livre -> livre.getId().equals(id))
                .findFirst();
    }
}
```

### Étape 4 : La couche Métier (`LivreService.java`)

*Emplacement :* `src/main/java/be/ifapme/dab/service/LivreService.java`

*Rôle :* Contient la logique métier (filtrage des livres disponibles, gestion du cas où un ID n'existe pas). Reçoit `LivreRepository` par **injection par constructeur**. Inclut les logs SLF4J du **TP 2** pour prouver le comportement Singleton.

```java
package be.ifapme.dab.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import be.ifapme.dab.model.Livre;
import be.ifapme.dab.repository.LivreRepository;

@Service
public class LivreService {

    private static final Logger logger = LoggerFactory.getLogger(LivreService.class);

    // Dépendance déclarée en 'final' et injectée par constructeur
    private final LivreRepository livreRepository;

    public LivreService(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
        // Trace TP 2 : s'affiche UNE SEULE FOIS au démarrage de l'application (Singleton)
        logger.info(">>> [IoC] Création de l'unique instance de LivreService (hashCode: {})", this.hashCode());
    }

    public List<Livre> listerTousLesLivres() {
        return livreRepository.findAll();
    }

    public List<Livre> listerLivresDisponibles() {
        // Règle métier : ne conserver que les livres dont disponible == true
        return livreRepository.findAll().stream()
                .filter(Livre::isDisponible)
                .toList();
    }

    public Livre trouverLivreParId(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aucun livre trouvé avec l'identifiant : " + id));
    }
}
```

### Étape 5 : La couche Présentation (`LivreController.java`)

*Emplacement :* `src/main/java/be/ifapme/dab/controller/LivreController.java`

*Rôle :* Expose les endpoints HTTP REST et délègue tout le travail à `LivreService`.

```java
package be.ifapme.dab.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import be.ifapme.dab.model.Livre;
import be.ifapme.dab.service.LivreService;

@RestController
public class LivreController {

    private static final Logger logger = LoggerFactory.getLogger(LivreController.class);

    private final LivreService livreService;

    // Injection par constructeur : Spring fournit automatiquement le Bean LivreService
    public LivreController(LivreService livreService) {
        this.livreService = livreService;
        logger.info(">>> [IoC] Création de l'unique instance de LivreController (hashCode: {})", this.hashCode());
    }

    @GetMapping("/livres")
    public List<Livre> getTousLesLivres() {
        logger.info("Requête GET /livres traitée par LivreService hashCode: {}", livreService.hashCode());
        return livreService.listerTousLesLivres();
    }

    @GetMapping("/livres/disponibles")
    public List<Livre> getLivresDisponibles() {
        logger.info("Requête GET /livres/disponibles traitée par LivreService hashCode: {}", livreService.hashCode());
        return livreService.listerLivresDisponibles();
    }

    @GetMapping("/livres/{id}")
    public Livre getLivreParId(@PathVariable Long id) {
        logger.info("Requête GET /livres/{} traitée par LivreService hashCode: {}", id, livreService.hashCode());
        return livreService.trouverLivreParId(id);
    }
}
```

## 4. Scénario de test et validation en classe

1. **Démarrer l'application** dans Eclipse (*Clic droit sur `Tp3ArchitectureApplication` $\rightarrow$ Run As $\rightarrow$ Java Application*).
2. **Observer la console au démarrage :**
   * Repérer les deux lignes `>>> [IoC] Création de l'unique instance de...` avec leurs numéros `hashCode` respectifs.
3. **Tester les 3 routes dans le navigateur :**
   * `http://localhost:8080/livres` $\rightarrow$ Retourne les **4 livres** en JSON (y compris *Design Patterns* qui a `"disponible": false`).
   * `http://localhost:8080/livres/disponibles` $\rightarrow$ Retourne uniquement les **3 livres disponibles** (*Design Patterns* est filtré par le `Service`).
   * `http://localhost:8080/livres/1` $\rightarrow$ Retourne uniquement le livre *Clean Code*.
4. **Vérifier le Pattern Singleton (TP 2) :**
   * Actualiser plusieurs fois les pages dans le navigateur et observer la console Eclipse : le numéro `hashCode` de `LivreService` reste **strictement identique** à chaque requête, prouvant que Spring réutilise l'instance unique créée au démarrage.
5. **Test d'erreur pédagogique :**
   * Commenter `// @Service` dans `LivreService.java`, relancer l'application et lire l'erreur explicite de Spring (`required a bean of type 'be.ifapme.dab.service.LivreService' that could not be found`), puis décommenter `@Service`.
