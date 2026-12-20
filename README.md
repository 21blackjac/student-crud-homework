# Gestion des étudiants : CRUD avec JSP, Servlet et MVC

Ce dépôt présente trois façons de construire une application Java Web de gestion des étudiants. Chaque version est un projet Maven indépendant, produit son propre fichier WAR et utilise la même base de données MySQL.

Les trois exemples permettent d’effectuer les opérations CRUD : créer un étudiant, consulter la liste, modifier une fiche et supprimer une fiche. Un étudiant contient un identifiant, un prénom, un nom et une date de naissance.

## Prérequis

- JDK 17 ou version ultérieure
- Eclipse IDE for Enterprise Java and Web Developers
- Maven
- MySQL et MySQL Workbench (ou le client en ligne de commande)
- Apache Tomcat 11

Tomcat 11 utilise l’API Jakarta : le code importe donc `jakarta.servlet.*` et `jakarta.servlet.http.*`.

## Base de données et lancement

1. Exécutez [`database/schema.sql`](database/schema.sql) dans MySQL pour créer la base et la table nécessaires.
2. Vérifiez les paramètres de connexion dans `src/main/java/ma/school/dao/DB.java` de chaque projet. Les valeurs fournies utilisent l’utilisateur `root`, un mot de passe vide et la base `DB_SOC_ISI_FTA`.
3. Dans Eclipse, choisissez **File → Import → Maven → Existing Maven Projects**, sélectionnez ce dossier et importez les projets Maven.
4. Ajoutez Tomcat 11 dans Eclipse.
5. Lancez un seul module à la fois sur Tomcat, puis ouvrez son URL :
   - Servlet : `/servlet-crud/students`
   - JSP : `/jsp-crud/students.jsp`
   - MVC : `/mvc-dashboard/students`

Le pilote JDBC est déclaré comme dépendance Maven. Aucun compte utilisateur ni écran de connexion n’est configuré : le tableau de bord est un exercice pédagogique, pas une application prête pour la production.

## Organisation commune : modèle, base et DAO

Chaque module contient un paquet `ma.school.dao` avec trois éléments partagés dans leur rôle :

- `Student.java` représente un étudiant en Java. Il stocke l’identifiant, le prénom, le nom et la date de naissance, avec les méthodes d’accès correspondantes.
- `DB.java` ouvre une connexion JDBC vers MySQL à l’aide des paramètres du projet.
- `StudentDao.java` regroupe les requêtes SQL. `findAll()` lit tous les étudiants, `findById(id)` recherche une fiche, `save(student)` insère ou met à jour selon l’identifiant, et `delete(id)` supprime une fiche. Les requêtes paramétrées (`PreparedStatement`) transmettent les valeurs séparément du SQL.

Cette couche DAO évite de recopier les requêtes SQL dans chaque page ou servlet. Les trois projets ont leurs propres copies de ces classes afin de rester indépendants.

## 1. Version JSP : `jsp-crud`

Une JSP (JavaServer Pages) est une page qui combine le balisage HTML avec des éléments Java exécutés côté serveur. Tomcat transforme la JSP en servlet puis l’exécute pour produire une réponse HTML.

Dans `jsp-crud/src/main/webapp/students.jsp`, la même page traite les requêtes et affiche l’interface :

1. Elle règle l’encodage de la requête et crée un `StudentDao`.
2. Pour une requête POST, elle lit les champs du formulaire, crée un objet `Student` et appelle `save()`. Un identifiant positif indique une modification ; sinon, une nouvelle ligne est créée.
3. Pour `?action=delete&id=...`, elle appelle `delete()` puis redirige vers la liste.
4. Pour `?action=edit&id=...`, elle charge l’étudiant avec `findById()` et préremplit le formulaire.
5. Elle appelle `findAll()` et parcourt les résultats dans la partie HTML afin d’afficher le tableau.

La fonction `esc()` remplace les caractères HTML spéciaux avant d’insérer les noms dans la page. C’est une précaution importante pour empêcher qu’un texte saisi soit interprété comme du balisage HTML. Les attributs `required` et le champ de type `date` apportent une validation simple dans le navigateur ; le serveur doit aussi valider les données dans une application réelle.

```mermaid
flowchart TD
    B[Navigateur] -->|GET ou POST| J[students.jsp : traitement et affichage]
    J -->|lecture / enregistrement / suppression| D[StudentDao]
    D --> DB[(MySQL)]
    DB --> D
    D --> J
    J -->|HTML| B
```

**À retenir :** cette version montre rapidement le fonctionnement d’une JSP, mais elle mélange la logique de traitement et l’affichage dans un seul fichier. Elle est donc moins facile à maintenir lorsque l’application grandit.

![Capture d’écran de la version JSP](screenshots/jsp.png)

## 2. Version Servlet : `servlet-crud`

Une servlet est une classe Java exécutée par le conteneur Web. Elle reçoit les requêtes HTTP et construit la réponse. Ici, `StudentServlet` est associée au chemin `/students` grâce à `@WebServlet("/students")`.

- `doGet()` traite l’affichage et les actions accessibles par URL. Sans action, il récupère les étudiants et écrit le tableau HTML avec un `PrintWriter`. `action=new` affiche le formulaire vide, `action=edit&id=...` affiche le formulaire prérempli et `action=delete&id=...` supprime puis redirige.
- `doPost()` lit les champs envoyés par le formulaire, construit un `Student`, appelle `save()` puis redirige vers `/students`.
- La méthode `form()` écrit le HTML du formulaire. `esc()` échappe les valeurs de texte avant de les intégrer au HTML.
- Les erreurs sont renvoyées au navigateur avec un statut HTTP, par exemple 400 pour des données de formulaire incorrectes ou 500 pour une erreur de base de données.

```mermaid
flowchart TD
    B[Navigateur] -->|GET ou POST /students| S[StudentServlet]
    S -->|appels CRUD| D[StudentDao]
    D --> DB[(MySQL)]
    DB --> D
    D --> S
    S -->|génère HTML avec PrintWriter| B
```

**À retenir :** le traitement est placé dans une classe Java, ce qui facilite la gestion des méthodes HTTP et des erreurs. Mais la servlet construit encore le HTML elle-même, ce qui rend la présentation et le code Java étroitement liés.

![Capture d’écran de la version Servlet](screenshots/servlet.png)

## 3. Version MVC : `mvc-dashboard`

MVC signifie **Modèle–Vue–Contrôleur**. Le but est de donner un rôle clair à chaque partie :

- **Modèle et accès aux données :** `Student` représente une fiche ; `StudentDao` et `DB` lisent ou modifient la base.
- **Contrôleur :** `StudentController` reçoit les requêtes sur `/students`, choisit l’action, appelle le DAO, place les données dans la requête avec `setAttribute()` et choisit la vue.
- **Vue :** les JSP sous `src/main/webapp/WEB-INF/views/` affichent les données fournies par le contrôleur. Elles ne sont pas accessibles directement par une URL publique, ce qui encourage le passage par le contrôleur.

Pour afficher la liste, le contrôleur met `studentDao.findAll()` dans l’attribut `students`, puis transfère la requête vers `dashboard.jsp`. Pour créer une fiche, il transfère vers `student-form.jsp`. Pour modifier, il charge d’abord l’étudiant avec `findById()` et le place dans l’attribut `student`. Les enregistrements passent par `doPost()`, qui appelle `save()` et redirige vers la liste. La suppression appelle `delete()` puis redirige également.

`dashboard.jsp` affiche le nombre de fiches et le tableau des étudiants. La feuille `src/main/webapp/assets/style.css` donne au tableau de bord sa présentation. `student-form.jsp` affiche le formulaire de création ou de modification.

```mermaid
flowchart TD
    B[Navigateur] -->|requête /students| C[StudentController]
    C -->|lecture / écriture| D[StudentDao]
    D --> DB[(MySQL)]
    DB --> D
    D --> C
    C -->|étudiants dans les attributs, puis forward| V[Vue JSP : dashboard ou formulaire]
    V -->|HTML rendu| B
```

**À retenir :** MVC sépare mieux les responsabilités : la servlet décide quoi faire, le DAO gère les données et les JSP présentent le résultat. Cette structure est plus simple à faire évoluer et à relire. C’est la version la plus organisée des trois exemples.

![Capture d’écran du tableau de bord MVC](screenshots/mvc.png)

## Comparaison rapide

| Version | Traitement des requêtes | Génération de l’interface | Organisation montrée |
|---|---|---|---|
| JSP | Dans `students.jsp` | Dans la même JSP | Approche simple, logique et vue réunies |
| Servlet | Dans `StudentServlet` | HTML écrit en Java | Contrôleur et rendu réunis dans la servlet |
| MVC | Dans `StudentController` | JSP sous `WEB-INF/views` | Contrôleur, vues et DAO séparés |

## Parcours CRUD

- **Créer :** ouvrir le formulaire, saisir le prénom, le nom et la date, puis envoyer le formulaire. Le DAO exécute un `INSERT`.
- **Lire :** le DAO exécute un `SELECT` et la page affiche les étudiants.
- **Modifier :** charger une fiche existante, changer ses champs et envoyer le formulaire. Le DAO exécute un `UPDATE` grâce à l’identifiant.
- **Supprimer :** appeler l’action de suppression avec l’identifiant. Le DAO exécute un `DELETE`.

Dans les trois versions, une redirection après l’enregistrement ou la suppression ramène à la liste et évite généralement de renvoyer le même formulaire lors d’un rafraîchissement.

## Capture de la base de données

Cette capture montre la table `students` dans phpMyAdmin avec les étudiants enregistrés.

![Capture d’écran de la table des étudiants dans phpMyAdmin](screenshots/database.png)

