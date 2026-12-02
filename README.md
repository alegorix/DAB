# Module DAB : Développement d'application back end
**Formation :** Développeur Web Back End (X77) — IFAPME / SFPME  
**Volume horaire :** 56 heures (2e année — Spécialisation)  
**Évaluation :** 120 points au total (**50 pts** d'évaluation journalière + **70 pts** d'examen final)

---

## 1. Objectifs du cours
L'objectif de ce module est de vous faire passer de la programmation orientée objet « classique » (vue en LPO/AT1) au développement d'applications back end robustes, maintenables et prêtes pour la production, selon les standards attendus en entreprise.

À l'issue des 56 heures, vous serez capables de :
* **Gérer un projet Java professionnel** et ses dépendances à l'aide d'un outil de build (**Maven**).
* **Concevoir et structurer une application back end** avec un framework d'entreprise (**Spring Boot**) en appliquant les bonnes pratiques (architecture en couches, inversion de contrôle).
* **Exposer et consommer des API REST** (format JSON, verbes HTTP, documentation OpenAPI/Swagger).
* **Interagir avec une base de données relationnelle** (MySQL) de manière performante et sécurisée via un framework.
* **Développer des traitements automatisés (Batch)** s'exécutant sans intervention humaine.
* **Garantir la qualité du code** grâce aux tests unitaires automatisés (**JUnit**).
* **Empaqueter et déployer** une application (JAR exécutable) à travers différents environnements (**DTAP**) et comprendre les bases du **CI/CD**.

---

## 2. Positionnement dans votre parcours (2e année)
Ce module constitue le cœur technique de votre spécialisation :
* **Prérequis mobilisés :** Bases de données relationnelles (LDB) et Programmation Orientée Objet en Java (LPO / AT1).
* **En parallèle :** Le module **AT2** (Atelier développement d'application back end — 36h) vous permettra de mettre en pratique ces notions sur des cas concrets complets.
* **Modules suivants :** 
  * **SAB** (Sécurisation d'application back end — 32h) : approfondissement de Spring Security, OWASP Top 10, RBAC et chiffrement.
  * **AAB** (Architecture avancée — 12h) : programmation asynchrone, conteneurisation (Docker), load balancers.

---

## 3. Programme détaillé (14 séances de 4h)

### Partie I : Outillage et fondations du framework
* **Séance 1 — Gestion de projet & Build avec Maven :** Convention over configuration, fichier `pom.xml`, coordonnées GAV, cycle de vie (`compile`, `test`, `package`), gestion des dépendances.
* **Séance 2 — Découverte de Spring Boot :** Écosystème Java/Jakarta EE vs Spring Boot, *Starters*, serveur web embarqué (Tomcat), système de logs (SLF4J).
* **Séance 3 — Architecture en couches & Design Patterns :** Architecture 3-tiers, découpage `Controller / Service / Repository`, Inversion de Contrôle (IoC), Injection de Dépendances (DI), Singleton, Factory, Proxy.
* **Séance 4 — Configuration & Environnements DTAP :** Externalisation de la configuration (`application.properties` / `.yml`), profils d'exécution (Développement, Test, Acceptation, Production).

### Partie II : Webservices, API REST et Données
* **Séance 5 — Fondamentaux des API REST :** Architecture orientée services (SOA), protocole HTTP (verbes `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, codes de statut), sérialisation JSON avec Jackson, tests sous **Postman**.
* **Séance 6 — API REST complète & Documentation :** Validation des données (DTO), gestion des erreurs HTTP, contrats d'interface (**OpenAPI / Swagger** vs WSDL).
* **Séance 7 — Persistance des données (Partie 1) :** Pools de connexions, pattern *Repository*, accès aux données MySQL via `JdbcTemplate`.
* **Séance 8 — Persistance des données (Partie 2) :** Introduction aux ORM (JPA / Hibernate), `JpaRepository`, gestion des transactions.
* **Séance 9 — Consommation d'API & Traitements Batch :** Appeler un service externe depuis le back end (`RestClient`), création de tâches planifiées automatiques (`@Scheduled`).

### Partie III : Qualité, Packaging et Déploiement
* **Séance 10 — Tests unitaires avec JUnit :** Pyramide des tests, écriture de tests unitaires, assertions et *Mocking* (Mockito), exécution via Maven.
* **Séance 11 — Tests d'intégration & Évaluation intermédiaire :** Tests de contrôleurs (`MockMvc`), bonnes pratiques de validation et sécurité de base.
* **Séance 12 — Livrables Java & Packaging :** Différences entre **JAR** (librairie vs *Fat JAR* exécutable), **WAR** et **EAR**, inspection du `MANIFEST.MF`, exécution en ligne de commande (`java -jar`).
* **Séance 13 — Versioning & Introduction au CI/CD :** Rappels Git, principes d'Intégration Continue (CI) et de Déploiement Continu (CD), automatisation du build et des tests.
* **Séance 14 — Synthèse & Préparation à l'examen :** Révision globale et mise en situation d'examen blanc.

---

## 4. Boîte à outils du développeur
Voici les outils que nous utiliserons tout au long du module :
* **Langage :** Java (JDK 17 ou 21 LTS)
* **Build & Dépendances :** Apache Maven
* **Framework :** Spring Boot
* **IDE :** Eclipse IDE for Enterprise Java / IntelliJ IDEA / VS Code
* **Base de données :** MySQL + client SQL (MySQL Workbench / DBeaver / phpMyAdmin)
* **Tests d'API :** Postman
* **Versioning :** Git (GitHub / GitLab)

---

## 5. Modalités d'évaluation (120 points)

| Type d'évaluation | Points | Modalités |
| :--- | :---: | :--- |
| **Évaluation Journalière (EJ)** | **50 pts** | Répartie sur 2 évaluations pratiques en classe (autour des séances 7 et 11) portant sur la création d'API REST, l'accès aux données et les tests unitaires. |
| **Examen final (EX)** | **70 pts** | Épreuve pratique sur machine (développement d'une API Spring Boot + création du livrable JAR) complétée par des questions théoriques et d'analyse. |
| **TOTAL** | **120 pts** | Seuil de réussite fixé selon le règlement général IFAPME. |

---

## 6. Règles de fonctionnement & Veille technologique
* **Méthodologie :** Chaque séance alterne une phase de découverte théorique et une mise en pratique directe sur votre poste.
* **Autonomie et documentation :** Apprendre à lire la documentation officielle (Spring, Maven, Javadoc) fait partie intégrante des compétences évaluées.
* **Code propre :** L'indentation, le nommage explicite des classes/méthodes et le respect de l'architecture en couches seront systématiquement évalués lors des travaux pratiques et de l'examen.
