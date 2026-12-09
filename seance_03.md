# Séance 3 : Architecture en couches, Inversion de Contrôle (IoC) & Design Patterns

**Module :** DAB — Développement d'application back end (56h)

**Durée :** 4 heures (Théorie + Travaux Pratiques)

**Objectifs de la séance :**

* Comprendre l'architecture 3-tiers et le découpage en couches d'une application back end (`Controller`, `Service`, `Repository`, `Model`).

* Maîtriser les concepts d'**Inversion de Contrôle (IoC)** et d'**Injection de Dépendances (DI)**.

* Comprendre le fonctionnement du conteneur Spring (les *Beans* et les stéréotypes `@Component`, `@Service`, `@Repository`).

* Identifier et comprendre les Design Patterns fondamentaux mis en œuvre par Spring : **Singleton**, **Factory** et **Proxy**.

* Refactoriser une application pour séparer la logique métier de l'exposition HTTP et de l'accès aux données.

## 1. Pourquoi découper une application en couches ?

À la Séance 2, notre `HelloController` contenait directement les données en dur (`List.of(...)`) et les renvoyait au client. Dans une application d'entreprise, tout mettre dans le contrôleur mène rapidement à un code impossible à maintenir, à tester ou à faire évoluer.

### L'architecture en couches (Layered Architecture)

Par convention en entreprise, une application Spring Boot s'organise en **4 responsabilités distinctes** (en plus du modèle de données) :

```
[ Client HTTP (Navigateur / Postman / Frontend) ]
                       │
                       ▼  (Requête HTTP / JSON)
┌────────────────────────────────────────────────┐
│ 1. Couche Présentation (@RestController)       │  --> Reçoit la requête, valide les entrées, renvoie la réponse HTTP.
└────────────────────────────────────────────────┘
                       │  (Appelle)
                       ▼
┌────────────────────────────────────────────────┐
│ 2. Couche Métier (@Service)                    │  --> Contient les règles de gestion, calculs, logique métier.
└────────────────────────────────────────────────┘
                       │  (Appelle)
                       ▼
┌────────────────────────────────────────────────┐
│ 3. Couche Accès aux Données (@Repository)      │  --> Communique avec la base de données (SQL, CRUD).
└────────────────────────────────────────────────┘
                       │  (Lit / Écrit)
                       ▼
               [ Base de Données ]


```

* **Model / Entity (`be.ifapme.dab.model`) :** Les objets Java qui représentent les données manipulées (ex. : `Livre`, `Utilisateur`).

* **Règle d'or de dépendance :** Chaque couche ne parle qu'à la couche immédiatement inférieure. Un `Controller` ne doit **jamais** accéder directement au `Repository` sans passer par le `Service` (même pour un simple `findAll`).

## 2. Inversion de Contrôle (IoC) et Injection de Dépendances (DI)

### Le problème du couplage fort (`new`)

En Java classique, si `LivreController` a besoin de `LivreService`, on écrit :

```
public class LivreController {
    // Couplage fort : le contrôleur crée et gère lui-même son service
    private LivreService livreService = new LivreService();
}

```

*Problèmes :* Si `LivreService` a lui-même besoin d'un `LivreRepository` qui a besoin d'une connexion MySQL, chaque classe doit savoir comment construire toute la chaîne. De plus, il devient impossible de remplacer `LivreService` par un faux objet (*Mock*) lors des tests unitaires.

### La solution Spring : le Conteneur IoC

**L'Inversion de Contrôle (IoC)** consiste à déléguer la création et le cycle de vie des objets au framework (**le Conteneur Spring**). Les objets gérés par Spring s'appellent des **Beans**.

**L'Injection de Dépendances (DI)** est la manière dont Spring fournit automatiquement ces *Beans* aux classes qui en ont besoin.

> **Analogie PHP (Symfony / Laravel) :** C'est exactement le principe du **Service Container** et de l'**Autowiring**. Au lieu d'instancier vos services avec `new`, vous les déclarez en paramètres du constructeur de votre classe et le framework les injecte automatiquement.

### Les 3 manières d'injecter une dépendance en Spring

1. **Injection par constructeur *(Recommandée en entreprise)* :**

   ```
   @RestController
   public class LivreController {
       private final LivreService livreService;
   
       // Spring injecte automatiquement le Bean LivreService au démarrage
       public LivreController(LivreService livreService) {
           this.livreService = livreService;
       }
   }
   
   ```

   *(Avantages : l'attribut peut être `final`, la classe est garantie valide dès son instanciation, et elle est très facile à tester sans Spring).*

2. **Injection par attribut (`@Autowired` sur le champ) *(Déconseillée)* :**

   ```
   @Autowired
   private LivreService livreService;
   
   ```

   *(Cache les dépendances de la classe et complique les tests unitaires).*

3. **Injection par Setter :** Utilisée uniquement pour des dépendances optionnelles.

### Les annotations de stéréotypes (Comment déclarer un Bean ?)

Pour que Spring sache quelles classes il doit instancier au démarrage, on les annote avec un stéréotype sémantique :

* **`@Component`** : Annotation générique pour tout composant géré par Spring.

* **`@Service`** : Spécialisation de `@Component` pour la couche métier.

* **`@Repository`** : Spécialisation de `@Component` pour la couche d'accès aux données (ajoute la traduction automatique des exceptions SQL).

* **`@RestController`** : Spécialisation de `@Component` pour les contrôleurs web REST.

## 3. Les Design Patterns fondamentaux sous le capot de Spring

Le référentiel demande d'identifier les patrons de conception (*Design Patterns*) utilisés nativement par un framework back end :

1. **Le Pattern Singleton (Portée par défaut des Beans) :**

   * *Principe :* Garantir qu'une classe n'a qu'**une seule et unique instance** partagée dans toute l'application.

   * *Dans Spring :* Par défaut, tous les `@Service`, `@Repository` et `@RestController` sont des **Singletons**. Si 1 000 utilisateurs appellent `/livres` en même temps, Spring ne crée pas 1 000 instances de `LivreService` : il réutilise l'unique instance créée au démarrage (économie massive de mémoire).

   * *Conséquence importante :* Un service Spring doit être **stateless** (sans état) — on ne stocke jamais de données propres à un utilisateur dans un attribut d'un `@Service`.

2. **Le Pattern Factory (Fabrique) :**

   * *Principe :* Déléguer la création d'objets complexes à une classe spécialisée sans exposer la logique d'instanciation.

   * *Dans Spring :* L'interface `BeanFactory` / `ApplicationContext` de Spring est une gigantesque usine à objets qui lit vos annotations et fabrique les Beans à la demande.

3. **Le Pattern Proxy (Mandataire) :**

   * *Principe :* Envelopper un objet réel dans un objet intermédiaire (*Proxy*) qui intercepte les appels de méthodes pour ajouter un comportement avant ou après (sécurité, gestion des transactions, cache, logs).

   * *Dans Spring :* Lorsque vous utiliserez `@Transactional` ou `@Secured`, Spring ne vous injectera pas votre vraie classe, mais un **Proxy** généré dynamiquement autour d'elle.

## 4. Travaux Pratiques (TP)

### TP 1 : Refactoring en architecture 3-tiers avec Injection de Dépendances (1h15)

**Objectif :** Reprendre la gestion des livres de la Séance 2 et la structurer proprement en 4 packages (`model`, `repository`, `service`, `controller`) en utilisant l'injection par constructeur.

1. **Création du projet :**

   * Créez un nouveau projet Spring Boot sur [start.spring.io](https://start.spring.io) (`Artifact` : `tp3-architecture`, dépendance : **`Spring Web`**) et importez-le dans Eclipse (ou repartez de votre projet `tp2-springboot`).

2. **Couche Modèle (`be.ifapme.dab.model`) :**

   * Créez la classe `Livre` avec les attributs : `Long id`, `String titre`, `String auteur`, `int annee`, `boolean disponible` (constructeurs, getters et setters).

3. **Couche Accès aux données (`be.ifapme.dab.repository`) :**

   * Créez une classe `LivreRepository` annotée avec **`@Repository`**.

   * Simulez une base de données en mémoire avec une `List<Livre>` initialisée dans le constructeur avec 4 livres (dont au moins un avec `disponible = false`).

   * Implémentez deux méthodes :

     * `public List<Livre> findAll()` : retourne tous les livres.

     * `public Optional<Livre> findById(Long id)` : recherche un livre par son identifiant.

4. **Couche Métier (`be.ifapme.dab.service`) :**

   * Créez une classe `LivreService` annotée avec **`@Service`**.

   * Injectez `LivreRepository` par **constructeur**.

   * Implémentez la logique métier suivante :

     * `public List<Livre> listerTousLesLivres()` : appelle le repository.

     * `public List<Livre> listerLivresDisponibles()` : filtre la liste pour ne garder que les livres où `isDisponible() == true` *(règle métier)*.

     * `public Livre trouverLivreParId(Long id)` : récupère le livre depuis le repository ou lève une exception `RuntimeException("Livre introuvable")` s'il n'existe pas.

5. **Couche Présentation (`be.ifapme.dab.controller`) :**

   * Créez une classe `LivreController` annotée avec **`@RestController`**.

   * Injectez `LivreService` par **constructeur** *(interdiction d'utiliser `new LivreService()` ou d'appeler directement `LivreRepository`)*.

   * Exposez les 3 routes suivantes :

     * `@GetMapping("/livres")` $\rightarrow$ retourne tous les livres.

     * `@GetMapping("/livres/disponibles")` $\rightarrow$ retourne uniquement les livres disponibles.

     * `@GetMapping("/livres/{id}")` $\rightarrow$ retourne le livre correspondant à l'ID passé dans l'URL (`@PathVariable Long id`).

6. **Validation :**

   * Démarrez l'application et testez les 3 URLs dans votre navigateur (`http://localhost:8080/livres`, `http://localhost:8080/livres/disponibles`, `http://localhost:8080/livres/1`).

### TP 2 : Vérifier expérimentalement le Pattern Singleton de Spring (30 min)

**Objectif :** Prouver par le code que Spring n'instancie vos services qu'une seule fois.

1. Dans le constructeur de `LivreService`, ajoutez un log SLF4J :
   `logger.info(">>> Création de l'instance de LivreService : {}", this.hashCode());`

2. Dans chaque méthode de `LivreController`, affichez également le `hashCode()` du `livreService` utilisé.

3. Démarrez l'application et appelez plusieurs fois `http://localhost:8080/livres` et `http://localhost:8080/livres/1`.

4. **Observation :**

   * Combien de fois le message `>>> Création de l'instance...` apparaît-il dans la console ?

   * Le `hashCode()` de `LivreService` change-t-il entre deux requêtes HTTP différentes ?

5. **Expérience d'erreur volontaire (pour comprendre les messages Spring) :**

   * Retirez temporairement l'annotation `@Service` de la classe `LivreService` et relancez l'application.

   * Lisez attentivement le message d'erreur généré par Spring dans la console (`Parameter 0 of constructor in ... required a bean of type '...LivreService' that could not be found`). Remettez ensuite `@Service`.

## 5. Synthèse des points clés à retenir (Examen)

* **Découpage en 3 couches :** `Controller` (HTTP) $\rightarrow$ `Service` (Logique métier) $\rightarrow$ `Repository` (Données).

* **IoC (Inversion de Contrôle) :** Spring gère la création et l'assemblage des objets (*Beans*) dans son conteneur.

* **Injection de Dépendances :** Privilégier systématiquement l'**injection par constructeur** (`private final MonService service;`).

* **Singleton :** Portée par défaut d'un Bean Spring (une seule instance partagée par toute l'application). Les services doivent donc être *stateless* (sans état).

* **Factory & Proxy :** Spring agit comme une fabrique de Beans (`ApplicationContext`) et utilise des Proxys pour greffer des comportements transversaux (transactions, sécurité).
