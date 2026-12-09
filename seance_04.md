# Séance 4 : Externalisation de la configuration & Environnements DTAP

**Module :** DAB — Développement d'application back end (56h)

**Durée :** 4 heures (Théorie + Travaux Pratiques)

**Objectifs de la séance :**

* Comprendre pourquoi il est indispensable d'externaliser la configuration hors du code source.

* Connaître le rôle des 4 environnements standards en entreprise : **DTAP** (*Development, Test, Acceptance, Production*).

* Maîtriser les fichiers `application.properties` et `application.yml` dans Spring Boot.

* Injecter des paramètres de configuration dans le code Java (`@Value` et `@ConfigurationProperties`).

* Gérer les **profils Spring** (`spring.profiles.active`) et surcharger des paramètres via variables d'environnement.

## 1. Pourquoi externaliser la configuration ?

En développement web professionnel, une règle d'or s'applique (issue du manifeste *The Twelve-Factor App*) : **séparer strictement le code de la configuration**.

### Les dangers des valeurs codées en dur (*Hardcoding*)

Imaginez que vous écriviez l'adresse de votre base de données ou une clé d'API directement dans une classe Java :

```java
// MAUVAISE PRATIQUE : Configuration codée en dur
String dbUrl = "jdbc:mysql://localhost:3306/catalogue_dev";
String dbPassword = "root";
```

1. **Impossibilité de changer de serveur :** Si vous déployez votre fichier `.jar` sur le serveur de production, il tentera de se connecter à `localhost` avec le mot de passe `root` — il faudra recompiler le code pour chaque serveur.
2. **Faille de sécurité majeure :** Les mots de passe, tokens et clés secrètes se retrouvent en clair dans l'historique Git (accessible à tous les développeurs).
3. **Rigidité :** Pour modifier un simple délai d'expiration (*timeout*) ou un numéro de port, il faut modifier le code source et refaire tout le cycle de build.

> **Analogie PHP (Symfony / Laravel) :** Dans l'écosystème PHP moderne, on ne met jamais les identifiants MySQL dans le code PHP : on utilise un fichier **`.env`** (et des variantes `.env.local`, `.env.prod`) qui reste hors du code métier. Dans Spring Boot, ce rôle est assuré par `application.properties` (ou `application.yml`) combiné aux variables d'environnement système.

## 2. Les environnements DTAP en entreprise

Une application professionnelle n'est jamais déployée directement depuis le PC du développeur vers les utilisateurs finaux. Elle traverse un pipeline de **4 environnements isolés**, désignés par l'acronyme **DTAP** :

| Environnement | Rôle principal | Qui y accède ? | Base de données & Données |
| :--- | :--- | :--- | :--- |
| **D — Development** *(Développement)* | Poste local du développeur (ou serveur de dev partagé). Sert à coder et tester ses modifications en direct. | Les développeurs uniquement. | Base locale (`localhost`), données fictives de test, logs très détaillés (`DEBUG`). |
| **T — Test** *(Tests automatisés / QA)* | Environnement dédié à l'exécution des tests automatisés (intégration, performance) ou aux testeurs QA. | Serveur CI/CD et équipe QA / Testeurs. | Base de test réinitialisée régulièrement avec un jeu de données maîtrisé. |
| **A — Acceptance** *(Recette / Pré-production)* | Copie conforme de la production. Sert à valider les fonctionnalités avant la mise en ligne officielle. | Le client, le Product Owner, les utilisateurs pilotes. | Base de pré-production (données anonymisées proches du réel). |
| **P — Production** *(Production)* | L'application réelle accessible aux utilisateurs finaux. Disponibilité et sécurité critiques. | Les utilisateurs finaux / clients. | Base de données réelle (sauvegardée), mots de passe forts, logs minimalistes (`INFO` / `WARN`). |

*Principe clé :* **C'est exactement le même fichier `.jar` (le même livrable compilé)** qui passe de D $\rightarrow$ T $\rightarrow$ A $\rightarrow$ P. Seule la configuration externe change d'un environnement à l'autre.

## 3. Configuration dans Spring Boot : `.properties` vs `.yml`

Par défaut, Spring Boot lit le fichier situé dans `src/main/resources/application.properties`. Il supporte également le format **YAML** (`application.yml`), très apprécié pour sa lisibilité hiérarchique.

### Comparaison des deux syntaxes

**Format `application.properties` (clé = valeur) :**
```properties
server.port=8081
spring.application.name=catalogue-api

app.boutique.nom=Librairie IFAPME
app.boutique.tva=21.0
app.boutique.maintenance=false
```

**Format équivalent `application.yml` (indentation par 2 espaces) :**
```yaml
server:
  port: 8081
spring:
  application:
    name: catalogue-api

app:
  boutique:
    nom: Librairie IFAPME
    tva: 21.0
    maintenance: false
```

*(Note : Ne jamais mélanger tabulations et espaces dans un fichier `.yml`, sous peine d'erreur de parsing au démarrage).*

## 4. Lire la configuration dans le code Java

### Méthode 1 : L'annotation `@Value` (pour des paramètres isolés)

Permet d'injecter directement une propriété dans un attribut d'un Bean (`@Service`, `@RestController`, `@Component`) :

```java
@Service
public class TarifService {

    @Value("${app.boutique.tva}")
    private double tauxTva;

    // Syntaxe avec valeur par défaut si la propriété est absente (:valeur)
    @Value("${app.boutique.devise:EUR}")
    private String devise;

    public double calculerPrixTtc(double prixHt) {
        return prixHt * (1 + tauxTva / 100);
    }
}
```

### Méthode 2 : `@ConfigurationProperties` (pour regrouper un bloc cohérent)

Lorsqu'un module possède 5 ou 10 paramètres préfixés par `app.boutique.*`, il est plus propre de les mapper sur une classe Java dédiée :

```java
@Component
@ConfigurationProperties(prefix = "app.boutique")
public class BoutiqueProperties {
    private String nom;
    private double tva;
    private boolean maintenance;

    // Getters et Setters obligatoires pour l'injection
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public double getTva() { return tva; }
    public void setTva(double tva) { this.tva = tva; }

    public boolean isMaintenance() { return maintenance; }
    public void setMaintenance(boolean maintenance) { this.maintenance = maintenance; }
}
```

## 5. Les Profils Spring et la priorité des configurations

Pour gérer les environnements **DTAP**, Spring Boot utilise le mécanisme des **Profils** :

1. Le fichier **`application.properties`** contient la configuration commune à tous les environnements.
2. On crée des fichiers spécifiques par environnement selon la convention **`application-{profil}.properties`** :
   * `application-dev.properties` (Développement)
   * `application-test.properties` (Test)
   * `application-acc.properties` (Acceptation)
   * `application-prod.properties` (Production)
3. On active le profil souhaité via la propriété **`spring.profiles.active=dev`** (ou en ligne de commande au lancement du JAR).

### Ordre de priorité (Qui gagne si une propriété est définie deux fois ?)

Spring Boot applique une hiérarchie stricte (du plus prioritaire au moins prioritaire) :

1. **Arguments de ligne de commande** (`java -jar app.jar --server.port=9090 --spring.profiles.active=prod`)
2. **Variables d'environnement du système d'exploitation** (ex. : `SERVER_PORT=9090` ou `SPRING_PROFILES_ACTIVE=prod`) — *standard utilisé avec Docker et en production pour les mots de passe.*
3. **Fichier spécifique au profil** (`application-prod.properties`)
4. **Fichier par défaut** (`application.properties`)

## 6. Travaux Pratiques (TP)

### TP 1 : Externaliser les paramètres métier d'une API (1h00)

**Objectif :** Supprimer les valeurs codées en dur d'un service en les déplaçant dans `application.properties` et les injecter via `@Value` et `@ConfigurationProperties`.

1. **Préparation du projet :**
   * Repartez de votre projet `tp3-architecture` (avec `Livre`, `LivreRepository`, `LivreService`, `LivreController`) ou créez un nouveau projet `tp4-configuration` avec la dépendance **`Spring Web`**.
2. **Configuration de base :**
   * Ouvrez `src/main/resources/application.properties`.
   * Changez le port par défaut du serveur Tomcat pour **`8085`** (`server.port=8085`).
   * Ajoutez les propriétés métier suivantes :
     ```properties
     app.bibliotheque.nom=Bibliothèque Centrale IFAPME
     app.bibliotheque.max-emprunts=3
     app.bibliotheque.message-accueil=Bienvenue sur le portail de réservation !
     ```
3. **Injection avec `@Value` :**
   * Dans `LivreController` (ou un nouveau `InfoController`), injectez `app.bibliotheque.nom` et `app.bibliotheque.message-accueil` avec `@Value`.
   * Créez un endpoint `@GetMapping("/infos")` qui retourne une `Map<String, Object>` contenant le nom de la bibliothèque, le message d'accueil et le nombre maximum d'emprunts autorisés.
4. **Regroupement avec `@ConfigurationProperties` :**
   * Créez un package `be.ifapme.dab.config` et une classe `BibliothequeConfig` annotée avec `@Component` et `@ConfigurationProperties(prefix = "app.bibliotheque")`.
   * Déclarez les 3 attributs (`nom`, `maxEmprunts`, `messageAccueil`) avec leurs getters/setters *(note : Spring convertit automatiquement le kebab-case `max-emprunts` en camelCase `maxEmprunts`)*.
   * Injectez `BibliothequeConfig` par constructeur dans votre contrôleur et utilisez-le pour alimenter `/infos`.
5. **Validation :**
   * Démarrez l'application et vérifiez dans les logs que Tomcat démarre bien sur le port **8085**.
   * Testez `http://localhost:8085/infos` dans votre navigateur.

### TP 2 : Mise en place des profils DTAP (`dev` vs `prod`) (1h00)

**Objectif :** Simuler le passage d'une même application de l'environnement de Développement à l'environnement de Production sans modifier une seule ligne de code Java.

1. **Création des fichiers de profils :**
   * Dans `src/main/resources/`, créez deux nouveaux fichiers :
     * **`application-dev.properties`**
     * **`application-prod.properties`**
2. **Paramétrage différencié :**
   * Dans **`application.properties`** (socle commun), activez par défaut le profil de développement :
     ```properties
     spring.profiles.active=dev
     app.bibliotheque.max-emprunts=3
     ```
   * Dans **`application-dev.properties`**, configurez l'environnement local :
     ```properties
     server.port=8085
     app.bibliotheque.nom=Bibliothèque IFAPME [MODE DÉVELOPPEMENT]
     app.bibliotheque.message-accueil=Environnement de test local - Debug activé
     logging.level.be.ifapme.dab=DEBUG
     ```
   * Dans **`application-prod.properties`**, configurez l'environnement de production :
     ```properties
     server.port=8090
     app.bibliotheque.nom=Bibliothèque Officielle IFAPME
     app.bibliotheque.message-accueil=Service en production - Haute disponibilité
     logging.level.be.ifapme.dab=WARN
     ```
3. **Test en mode `dev` :**
   * Lancez l'application depuis Eclipse. Vérifiez dans les logs la ligne : `The following 1 profile is active: "dev"`.
   * Appelez `http://localhost:8085/infos` et observez la réponse.
4. **Basculement en mode `prod` sans recompiler :**
   * Générez le JAR exécutable avec Maven (`mvn clean package`).
   * Ouvrez un terminal dans le dossier `target/` et lancez l'application en surchargeant le profil actif en ligne de commande :
     ```bash
     java -jar tp4-configuration-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
     ```
   * *Observation :* Le serveur démarre cette fois sur le port **8090** avec le profil `"prod"`, et l'appel à `http://localhost:8090/infos` affiche immédiatement les paramètres de production !

## 7. Synthèse des points clés à retenir (Examen)

* **Externalisation :** Ne jamais coder en dur les URLs, ports, identifiants ou règles configurables dans les classes Java.
* **DTAP :** *Development* (dev local), *Test* (tests QA/CI), *Acceptance* (recette client/pré-prod), *Production* (utilisateurs finaux). Un seul livrable compilé traverse les 4 environnements.
* **`@Value` vs `@ConfigurationProperties` :** `@Value("${cle:defaut}")` injecte une valeur unique ; `@ConfigurationProperties(prefix = "...")` lie tout un groupe de propriétés à une classe Java typée.
* **Profils Spring :** Fichiers `application-{profil}.properties` activés via `spring.profiles.active`.
* **Priorité :** Les arguments CLI (`--cle=valeur`) et variables d'environnement système écrasent toujours les valeurs des fichiers `.properties` empaquetés dans le JAR.
