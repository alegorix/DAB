# Séance 2 : Découverte du framework Spring Boot

**Module :** DAB — Développement d'application back end (56h)

**Durée :** 4 heures (Théorie + Travaux Pratiques)

**Objectifs de la séance :**

* Comprendre l'évolution de Jakarta EE (ex-J2EE) vers Spring Boot.

* Générer un projet via *Spring Initializr* (`start.spring.io`) et l'importer dans l'IDE.

* Comprendre le rôle des *Starters* Spring Boot et de l'auto-configuration.

* Utiliser un système de journalisation professionnel (**SLF4J**) à la place de `System.out`.

* Démarrer un serveur web intégré (Tomcat) et exposer un premier endpoint REST retournant du JSON (sérialisation automatique via Jackson).

## 1. De Java EE (Jakarta EE) à Spring Boot

Historiquement, développer une application web back end en Java nécessitait de suivre la spécification **J2EE** (devenue **Jakarta EE**). Cela impliquait :

1. D'installer et configurer manuellement un serveur d'applications externe (Apache Tomcat, WildFly, GlassFish).

2. De rédiger de lourds fichiers de configuration XML (comme `web.xml`).

3. De rassembler manuellement des dizaines de librairies compatibles entre elles.

4. D'empaqueter l'application sous forme de fichier `.war` et de le déployer sur le serveur.

### La philosophie Spring Boot

**Spring Boot** repose sur le principe de *Convention over Configuration* appliqué au développement web :

* **Serveur web embarqué :** L'application contient directement son propre serveur (Apache Tomcat par défaut). Elle se lance comme une simple application Java (`java -jar`).

* **Auto-configuration :** Spring Boot analyse les dépendances présentes dans votre `pom.xml` et configure automatiquement l'application avec des paramètres par défaut intelligents.

* **Les *Starters* :** Au lieu d'ajouter manuellement 15 librairies une par une, on ajoute un seul *starter* (ex. : `spring-boot-starter-web`) qui regroupe toutes les dépendances nécessaires dans des versions garanties compatibles entre elles.

> **Analogie avec l'écosystème PHP :** Si Java pur équivaut à du PHP natif sans framework, **Spring Boot** est l'équivalent de **Symfony** ou **Laravel** : il embarque son serveur de développement, gère le routage, l'injection de dépendances et la sérialisation JSON dès l'installation.

## 2. Anatomie d'un projet Spring Boot

### A. Le `pom.xml` et l'héritage `spring-boot-starter-parent`

Un projet Spring Boot hérite d'un POM parent officiel qui gère à votre place les versions de centaines de librairies et la configuration de compilation :

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.4.0</version>
    <relativePath/>
</parent>
```

### B. Le point d'entrée : `@SpringBootApplication`

La classe principale générée contient la méthode `main` qui démarre le conteneur Spring et le serveur web :

```java
@SpringBootApplication
public class MonApplication {
    public static void main(String[] args) {
        SpringApplication.run(MonApplication.class, args);
    }
}
```

*Règle fondamentale :* Spring Boot scanne automatiquement toutes les classes situées dans le **même package** que la classe `@SpringBootApplication` ainsi que dans tous ses **sous-packages**. Une classe placée en dehors de cette hiérarchie sera ignorée par Spring.

## 3. Journalisation professionnelle : SLF4J vs `System.out`

En entreprise, l'utilisation de `System.out.println()` est proscrite en production pour plusieurs raisons :

* **Absence de niveaux de gravité :** Impossible de filtrer les messages de débogage des erreurs critiques.

* **Manque de contexte :** Pas d'horodatage précis, ni d'indication de la classe ou du thread exécuté.

* **Performances et redirection :** `System.out` est synchrone (ralentit l'application) et écrit uniquement dans la console, alors qu'un logger permet d'écrire dans des fichiers rotatifs ou d'envoyer des alertes.

Spring Boot intègre nativement la façade **SLF4J** (*Simple Logging Facade for Java*) couplée au moteur **Logback**.

### Les 5 niveaux de logs (du plus détaillé au plus critique)

1. `TRACE` : Détail extrêmement fin (pas à pas technique).

2. `DEBUG` : Informations utiles aux développeurs lors du diagnostic.

3. `INFO` : Événements normaux du cycle de vie (démarrage, connexion réussie). *Niveau par défaut.*

4. `WARN` : Situation anormale mais non bloquante (ex. : fichier de config optionnel absent).

5. `ERROR` : Erreur grave empêchant le bon déroulement d'une opération.

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Déclaration dans la classe
private static final Logger logger = LoggerFactory.getLogger(MaClasse.class);

// Utilisation
logger.info("Démarrage du traitement pour l'utilisateur {}", userId);
logger.error("Impossible de joindre la base de données", exception);
```

## 4. Travaux Pratiques (TP)

### TP 1 : Initialisation via Spring Initializr et Logging SLF4J (1h00)

**Objectif :** Générer un projet Spring Boot standard, l'importer dans Eclipse, exécuter une action au démarrage et utiliser le logger SLF4J.

1. **Génération sur Spring Initializr :**

   * Ouvrez votre navigateur sur [start.spring.io](https://start.spring.io).

   * Paramétrez le formulaire :

     * **Project :** Maven

     * **Language :** Java

     * **Spring Boot :** `3.4.x` (version stable sans suffixe `SNAPSHOT`)

     * **Group :** `be.ifapme.dab`

     * **Artifact :** `tp2-springboot`

     * **Packaging :** Jar

     * **Java :** `17` (ou `21` selon votre installation)

   * Cliquez sur **GENERATE** pour télécharger l'archive `.zip`, puis extrayez-la dans votre dossier de travail.

2. **Importation dans Eclipse :**

   * Menu **File** $\rightarrow$ **Import...** $\rightarrow$ **Maven** $\rightarrow$ **Existing Maven Projects** $\rightarrow$ **Next**.

   * Cliquez sur **Browse...**, sélectionnez le dossier `tp2-springboot` dézippé et cliquez sur **Finish**.

3. **Premier lancement :**

   * Ouvrez `src/main/java/be/ifapme/dab/Tp2SpringbootApplication.java`.

   * Lancez-la (*Clic droit* $\rightarrow$ **Run As** $\rightarrow$ **Java Application**).

   * *Observation :* La bannière Spring apparaît dans la console, puis le programme s'arrête aussitôt (car aucun serveur web n'est encore activé).

4. **Exécution au démarrage et Logs :**

   * Modifiez `Tp2SpringbootApplication` pour qu'elle implémente l'interface `CommandLineRunner` (redéfinissez la méthode `public void run(String... args)`).

   * Déclarez un `Logger` SLF4J (`org.slf4j.Logger`).

   * Dans la méthode `run`, écrivez trois messages de log différents : `logger.info(...)`, `logger.warn(...)` et `logger.error(...)`.

   * Relancez l'application et observez le format des lignes affichées dans la console (date, heure, niveau de log, PID, nom du thread, nom de la classe).

### TP 2 : Serveur web intégré et premier Endpoint JSON (1h00)

**Objectif :** Activer le serveur web Tomcat embarqué et exposer vos premières routes HTTP retournant du texte et du JSON.

1. **Ajout du starter Web :**

   * Ouvrez le fichier `pom.xml`.

   * Dans la section `<dependencies>`, remplacez `spring-boot-starter` par **`spring-boot-starter-web`** :

     ```xml
     <dependency>
         <groupId>org.springframework.boot</groupId>
         <artifactId>spring-boot-starter-web</artifactId>
     </dependency>
     ```

   * Sauvegardez (`Ctrl + S` / `Cmd + S`) et mettez à jour Maven dans Eclipse (*Clic droit sur le projet* $\rightarrow$ **Maven** $\rightarrow$ **Update Project...**).

2. **Démarrage du serveur Tomcat :**

   * Relancez `Tp2SpringbootApplication`.

   * Repérez la ligne de log : `Tomcat started on port 8080 (http)`.

   * *Note importante :* L'application reste active en permanence en attente de requêtes HTTP. Pour l'arrêter avant de relancer une nouvelle version, cliquez sur le bouton carré rouge **Terminate** dans la console d'Eclipse.

3. **Création d'un contrôleur REST (`HelloController`) :**

   * Créez un sous-package **`be.ifapme.dab.controller`** *(attention : il doit impérativement être à l'intérieur de `be.ifapme.dab`)*.

   * Créez une classe `HelloController` annotée avec **`@RestController`**.

   * Ajoutez une méthode publique retournant une `String` et annotée avec **`@GetMapping("/hello")`** :

     ```java
     package be.ifapme.dab.controller;

     import org.springframework.web.bind.annotation.GetMapping;
     import org.springframework.web.bind.annotation.RestController;

     @RestController
     public class HelloController {

         @GetMapping("/hello")
         public String direBonjour() {
             return "Bienvenue dans le cours DAB avec Spring Boot !";
         }
     }
     ```

   * Redémarrez l'application et ouvrez votre navigateur à l'adresse : [http://localhost:8080/hello](http://localhost:8080/hello).

4. **Sérialisation automatique d'un objet Java en JSON :**

   * Créez un sous-package **`be.ifapme.dab.model`** et créez-y une classe `Livre` (attributs privés `titre`, `auteur`, `annee`, avec un constructeur et les **getters/setters publics**).

   * Dans `HelloController`, ajoutez une seconde méthode annotée avec **`@GetMapping("/livre")`** qui instancie un objet `Livre` et le retourne directement (`public Livre getLivre()`).

   * Redémarrez l'application et visitez [http://localhost:8080/livre](http://localhost:8080/livre).

   * *Observation :* Spring Boot utilise automatiquement la librairie intégrée **Jackson** pour sérialiser l'objet Java en JSON grâce à ses getters.

## 5. Synthèse des points clés à retenir (Examen)

* **Spring Initializr (`start.spring.io`)** : Générateur officiel de squelettes de projets Spring Boot.

* **Starters** : Dépendances agrégées (ex. : `spring-boot-starter-web` embarque Tomcat, Spring MVC et Jackson).

* **SLF4J** : Façade de logging standard remplaçant `System.out` avec gestion des niveaux (`TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`).

* **`@RestController` et `@GetMapping`** : Annotations permettant d'exposer une route HTTP GET.

* **Jackson** : Librairie intégrée assurant automatiquement la sérialisation (Objet Java $\rightarrow$ JSON) et la désérialisation (JSON $\rightarrow$ Objet Java).
