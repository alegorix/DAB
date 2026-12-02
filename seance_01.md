# Séance 1 : Gestion de projet & Build avec Maven

**Module :** DAB — Développement d'application back end (56h)
**Durée :** 4 heures (Théorie + Travaux Pratiques)
**Objectifs de la séance :**
* Comprendre le rôle d'un outil de build et de gestion des dépendances.
* Maîtriser l'arborescence standard d'un projet Maven (*Convention over Configuration*).
* Savoir lire et modifier un fichier `pom.xml` (coordonnées GAV, propriétés, dépendances).
* Exécuter les phases du cycle de vie Maven (`clean`, `compile`, `test`, `package`).
* Générer un livrable `.jar` exécutable (*Fat JAR*).

---

## 1. Pourquoi un outil de build ? (Mise en situation)

En programmation orientée objet classique (sans outil de gestion), développer une application Java professionnelle pose rapidement plusieurs problèmes :
1. **La gestion manuelle des librairies (`.jar`) :** Si votre projet utilise 25 librairies (connexion MySQL, manipulation JSON, sécurité, logs...), il faut les télécharger manuellement une par une, gérer leurs sous-dépendances (dépendances transitives) et s'assurer que toute l'équipe utilise exactement les mêmes versions.
2. **Le partage du code sur Git :** Envoyer des dizaines de fichiers binaires `.jar` dans un dépôt Git alourdit inutilement l'historique.
3. **L'automatisation :** Sur un serveur de production ou d'intégration continue (sans interface graphique comme Eclipse ou IntelliJ), comment compiler le code, lancer les tests et générer l'archive finale en une seule commande ?

> **Analogies avec d'autres langages :** Maven joue en Java un rôle équivalent à **Composer** en PHP ou **npm** en JavaScript, tout en gérant également la compilation du code.

### Panorama des outils dans l'écosystème Java
* **Apache Ant :** L'ancêtre (impératif, tout doit être scripté manuellement en XML).
* **Apache Maven :** Le standard le plus répandu en entreprise (déclaratif, basé sur un fichier `pom.xml` et des conventions strictes).
* **Gradle :** Plus moderne et très rapide (utilisé par défaut sur Android et de plus en plus sur Spring Boot), utilisant Groovy ou Kotlin au lieu du XML, mais reprenant exactement les mêmes concepts que Maven.

---

## 2. Le principe *Convention over Configuration*

Maven repose sur une philosophie forte : **privilégier la convention plutôt que la configuration**. Au lieu de demander au développeur de configurer où se trouvent ses fichiers sources et où placer les fichiers compilés, Maven impose une **arborescence standardisée** identique dans toutes les entreprises.

```text
mon-projet/
├── pom.xml                  <-- Le cerveau du projet (Project Object Model)
├── src/
│   ├── main/
│   │   ├── java/            <-- Code source de l'application (.java)
│   │   └── resources/       <-- Fichiers de configuration, SQL, templates...
│   └── test/
│       ├── java/            <-- Code des tests unitaires (JUnit)
│       └── resources/       <-- Ressources spécifiques aux tests
└── target/                  <-- Dossier généré par Maven (classes compilées, JAR)
```

*Règle d'or Git :* Le dossier `target/` est généré automatiquement à chaque compilation. Il doit **toujours** être inscrit dans le fichier `.gitignore` et ne jamais être poussé sur le serveur distant.

---

## 3. Anatomie du fichier `pom.xml`

Le fichier **POM** (*Project Object Model*) est la carte d'identité et la recette de construction de votre projet.

### A. Les coordonnées GAV
Tout projet ou librairie Maven est identifié de manière unique dans le monde par trois balises (appelées coordonnées **GAV**) :
* **`<groupId>`** : Identifiant de l'organisation ou de l'entreprise, écrit par convention comme un nom de domaine inversé (ex. : `be.ifapme.dab`).
* **`<artifactId>`** : Nom technique du projet ou du module, en minuscules et sans espaces (ex. : `gestion-catalogue`).
* **`<version>`** : Numéro de version du projet (ex. : `1.0.0-SNAPSHOT`).
  * Le suffixe **`-SNAPSHOT`** signifie que le code est en cours de développement (version instable).
  * Sans suffixe (ex. : `1.0.0`), il s'agit d'une version finale figée (**Release**).

### B. Exemple de `pom.xml` minimal

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- 1. Identité unique du projet (GAV) -->
    <groupId>be.ifapme.dab</groupId>
    <artifactId>premier-projet</artifactId>
    <version>1.0-SNAPSHOT</version>

    <!-- 2. Propriétés globales (version de Java, encodage) -->
    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <!-- 3. Dépendances externes téléchargées automatiquement -->
    <dependencies>
        <dependency>
            <groupId>commons-io</groupId>
            <artifactId>commons-io</artifactId>
            <version>2.16.1</version>
        </dependency>
    </dependencies>
</project>
```

---

## 4. Cycle de vie (Build Lifecycle) et Dépôts

### Le cycle de vie par défaut
Maven exécute la construction d'un projet selon une séquence ordonnée de **phases**. Lorsqu'on appelle une phase, Maven exécute automatiquement **toutes les phases précédentes** :

1. **`validate`** : Vérifie que le projet est complet et que le `pom.xml` est syntaxiquement valide.
2. **`compile`** : Compile le code source (`src/main/java`) en bytecode Java (`.class`) dans `target/classes`.
3. **`test`** : Exécute les tests unitaires (`src/test/java`). *Si un seul test échoue, le processus s'arrête immédiatement.*
4. **`package`** : Empaquette le code compilé dans un livrable distribuable (`.jar` ou `.war`) dans le dossier `target/`.
5. **`install`** : Copie le livrable généré dans votre dépôt local (`.m2`) afin qu'il puisse être utilisé comme dépendance par d'autres projets sur votre machine.

> **La commande la plus utilisée en entreprise :** `mvn clean package`
> La phase `clean` supprime complètement l'ancien dossier `target/` avant de relancer la compilation et l'empaquetage de zéro.

### Comment fonctionne le téléchargement des dépendances ?
1. Vous déclarez une `<dependency>` dans votre `pom.xml`.
2. Maven vérifie d'abord votre **Repository Local** (dossier caché `.m2/repository` dans votre répertoire utilisateur : `C:\Users\<Nom>\.m2\repository` sous Windows ou `~/.m2/repository` sous macOS/Linux).
3. Si la librairie n'y est pas encore, Maven la télécharge automatiquement depuis **Maven Central** (`repo.maven.apache.org`), la stocke dans votre cache `.m2` pour les futurs projets, et l'ajoute au *Classpath* de votre projet.

---

## 5. Travaux Pratiques (TP)

### Exercice 1 : Création d'un projet et exploration du cycle de vie (45 min)

**Objectif :** Créer votre premier projet Maven, observer sa structure et comprendre la différence entre un JAR librairie et un JAR exécutable.

1. **Création du projet :**
   * **Sous Eclipse :** *File $\rightarrow$ New $\rightarrow$ Project... $\rightarrow$ Maven $\rightarrow$ Maven Project*. Cochez *Create a simple project (skip archetype selection)*.
   * **Sous IntelliJ :** *New Project $\rightarrow$ Language: Java $\rightarrow$ Build system: Maven*.
   * Renseignez les coordonnées suivantes :
     * `Group Id` : `be.ifapme.dab`
     * `Artifact Id` : `tp1-maven`
     * `Version` : `1.0-SNAPSHOT`
2. **Configuration du `pom.xml` :** Ouvrez le fichier `pom.xml` et assurez-vous que la section `<properties>` configure bien votre version de Java (17 ou 21) et l'encodage UTF-8.
3. **Écriture du code :** Dans `src/main/java/be/ifapme/dab/`, créez une classe `App` contenant une méthode `main` affichant `"Démarrage de mon application Maven !"`.
4. **Exécution du build Maven :**
   * Lancez la phase `clean package` (via votre IDE : clic droit sur `pom.xml` $\rightarrow$ *Run As $\rightarrow$ Maven build...* sous Eclipse, ou onglet *Maven $\rightarrow$ Lifecycle $\rightarrow$ package* sous IntelliJ).
5. **Inspection du livrable :**
   * Rafraîchissez votre projet (`F5` sous Eclipse) et ouvrez le dossier `target/`.
   * Repérez le fichier `tp1-maven-1.0-SNAPSHOT.jar`.
   * Ouvrez un terminal dans le dossier de votre projet et essayez de lancer l'application :
     ```bash
     java -jar target/tp1-maven-1.0-SNAPSHOT.jar
     ```
   * **Question d'analyse :** Java affiche l'erreur `no main manifest attribute in target/tp1-maven-1.0-SNAPSHOT.jar`. Ouvrez ce fichier `.jar` comme une archive ZIP (avec 7-Zip ou WinRAR) et inspectez le fichier `META-INF/MANIFEST.MF`. Pourquoi Java refuse-t-il de l'exécuter ?

---

### Exercice 2 : Dépendances externes et création d'un *Fat JAR* (55 min)

**Objectif :** Intégrer des librairies tierces depuis Maven Central et configurer un plugin de build pour produire une application autonome.

1. **Recherche sur Maven Central :**
   Rendez-vous sur [central.sonatype.com](https://central.sonatype.com) (ou `mvnrepository.com`) et récupérez le code XML `<dependency>` des dernières versions stables de :
   * **`gson`** (`com.google.code.gson`) — pour convertir des objets Java en JSON.
   * **`commons-io`** (`commons-io`) — pour manipuler facilement des fichiers.
2. **Intégration :**
   * Ajoutez ces deux dépendances dans la balise `<dependencies>` de votre `pom.xml`.
   * Forcez la mise à jour Maven dans votre IDE (Eclipse : *Clic droit projet $\rightarrow$ Maven $\rightarrow$ Update Project* / IntelliJ : *Reload All Maven Projects*).
   * Vérifiez sur votre disque dur dans le dossier `.m2/repository` que les fichiers `.jar` ont bien été téléchargés.
3. **Développement de la fonctionnalité :**
   * Créez une classe `Livre` (attributs : `titre`, `auteur`, `annee`, avec constructeur, getters et setters).
   * Dans `App.java` :
     1. Instanciez un objet `Livre` (ex. : *"Clean Code"*, *"Robert C. Martin"*, `2008`).
     2. Convertissez cet objet en chaîne JSON formatée à l'aide de `Gson` (`new GsonBuilder().setPrettyPrinting().create().toJson(livre)`).
     3. Affichez le résultat dans la console.
     4. Utilisez la méthode `FileUtils.writeStringToFile(...)` de `commons-io` pour sauvegarder ce texte JSON dans un fichier nommé `livre.json` à la racine du projet.
4. **Génération d'un JAR exécutable avec dépendances (*Fat JAR*) :**
   Ajoutez la configuration suivante dans votre `pom.xml` (juste après `</dependencies>`) afin d'inclure les librairies externes dans l'archive et de déclarer la classe `App` dans le manifeste :

   ```xml
   <build>
       <plugins>
           <plugin>
               <groupId>org.apache.maven.plugins</groupId>
               <artifactId>maven-assembly-plugin</artifactId>
               <version>3.7.1</version>
               <configuration>
                   <archive>
                       <manifest>
                           <mainClass>be.ifapme.dab.App</mainClass>
                       </manifest>
                   </archive>
                   <descriptorRefs>
                       <descriptorRef>jar-with-dependencies</descriptorRef>
                   </descriptorRefs>
               </configuration>
               <executions>
                   <execution>
                       <id>make-assembly</id>
                       <phase>package</phase>
                       <goals>
                           <goal>single</goal>
                       </goals>
                   </execution>
               </executions>
           </plugin>
       </plugins>
   </build>
   ```
5. Relancez un build `clean package`, repérez le nouveau fichier `tp1-maven-1.0-SNAPSHOT-jar-with-dependencies.jar` dans `target/` et exécutez-le en ligne de commande :
   ```bash
   java -jar target/tp1-maven-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```
   *Vérifiez que le fichier `livre.json` a bien été créé sur votre disque.*

---

## 6. Synthèse des points clés à retenir (Examen)

* **`pom.xml`** : Fichier XML central décrivant l'identité du projet (GAV), ses dépendances et ses plugins de build.
* **Convention over Configuration** : `src/main/java` (code), `src/main/resources` (config), `src/test/java` (tests), `target/` (généré, à ne pas versionner).
* **JAR Librairie vs Fat JAR** : Par défaut, Maven génère un JAR destiné à être réutilisé comme librairie. Pour exécuter une application avec `java -jar`, il faut que le fichier `META-INF/MANIFEST.MF` contienne l'attribut `Main-Class` et que les dépendances soient embarquées.
