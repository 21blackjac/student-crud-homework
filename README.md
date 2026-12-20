# Mini-projet Java Web : gestion des étudiants

## Présentation du devoir

Ce projet présente trois versions d’une application de gestion des étudiants : une version avec une page **JSP**, une version avec une **Servlet** et une version organisée selon le modèle **MVC**. Les trois versions réalisent les mêmes opérations sur les étudiants et utilisent la même base de données MySQL.

L’objectif est de comprendre comment une application Java Web reçoit une requête, traite les données, communique avec une base de données et renvoie une page HTML.

## Fonctionnalités

Chaque version permet de :

- ajouter un étudiant ;
- afficher la liste des étudiants ;
- modifier un étudiant existant ;
- supprimer un étudiant.

Une fiche étudiant contient un identifiant, un prénom, un nom et une date de naissance.

## Technologies utilisées

- Java 17 ou version ultérieure
- JSP et Jakarta Servlets
- Apache Tomcat 11
- MySQL et JDBC
- Maven
- Eclipse IDE for Enterprise Java and Web Developers

Tomcat 11 utilise Jakarta Servlet. Les servlets du projet importent donc les classes `jakarta.servlet.*`.

## Installation et lancement

### 1. Préparer la base de données

1. Démarrez MySQL.
2. Exécutez [`database/schema.sql`](database/schema.sql) avec MySQL Workbench ou le client MySQL. Le script crée la base `DB_SOC_ISI_FTA` et la table `STUDENTS`.
3. Dans le fichier `dao/DB.java` de chaque module, vérifiez l’URL, le nom d’utilisateur et le mot de passe MySQL. Les valeurs par défaut sont `root` avec un mot de passe vide.

### 2. Importer les projets dans Eclipse

1. Choisissez **File → Import → Maven → Existing Maven Projects**.
2. Sélectionnez le dossier du projet et importez les projets Maven détectés.
3. Ajoutez Tomcat 11 dans Eclipse.
4. Déployez un ou plusieurs modules sur Tomcat. Chaque module a son propre chemin d’application et peut fonctionner avec la même base MySQL.

### 3. Ouvrir une version

Avec Tomcat lancé sur le port 8080, utilisez l’URL correspondant au module :

| Version | Adresse |
|---|---|
| JSP | `http://localhost:8080/jsp-crud/students.jsp` |
| Servlet | `http://localhost:8080/servlet-crud/students` |
| MVC | `http://localhost:8080/mvc-dashboard/students` |

Le pilote MySQL Connector/J est déclaré comme dépendance Maven dans chaque module. La classe `DB.java` charge le pilote et ouvre la connexion JDBC.

## Organisation commune aux trois versions

Chaque projet possède son propre paquet `ma.school.dao` :

- **`Student.java`** est le modèle d’une fiche étudiant. Il contient l’identifiant, le prénom, le nom et la date de naissance.
- **`DB.java`** charge MySQL Connector/J et ouvre une connexion à la base `DB_SOC_ISI_FTA`.
- **`StudentDao.java`** contient les commandes SQL utilisées par l’application :
  - `findAll()` lit tous les étudiants ;
  - `findById(id)` recherche une fiche par son identifiant ;
  - `save(student)` ajoute une fiche ou met à jour celle dont l’identifiant est fourni ;
  - `delete(id)` supprime la fiche correspondante.

Le DAO emploie des `PreparedStatement` pour transmettre les valeurs aux requêtes SQL. Les connexions, instructions et résultats sont fermés automatiquement avec `try-with-resources`.

## Version 1 : JSP (`jsp-crud`)

Une JSP est une page exécutée côté serveur qui produit du HTML. Dans cette version, `src/main/webapp/students.jsp` reçoit la requête, appelle le DAO et affiche le formulaire ainsi que le tableau des étudiants.

- Une requête **POST** enregistre un nouvel étudiant ou met à jour la fiche indiquée par l’identifiant.
- `?action=edit&id=...` charge une fiche et remplit le formulaire avec ses informations.
- `?action=delete&id=...` supprime une fiche puis redirige vers la liste.
- Sans action, la page appelle `findAll()` et affiche tous les étudiants.

La fonction `esc()` échappe les caractères spéciaux des prénoms et noms avant leur affichage dans le HTML.

![Capture d’écran de la version JSP](screenshots/jsp.png)

**Ce que cette version illustre :** le traitement des requêtes et l’affichage peuvent être placés dans une JSP. Cette organisation est directe pour un exemple court, mais le même fichier contient à la fois Java et HTML.

## Version 2 : Servlet (`servlet-crud`)

Une Servlet est une classe Java qui reçoit les requêtes HTTP. `StudentServlet` est reliée à `/students` avec `@WebServlet("/students")`.

- `doGet()` affiche la liste ou le formulaire, et traite les actions de modification et de suppression.
- `doPost()` lit les valeurs envoyées par le formulaire et demande au DAO de créer ou mettre à jour la fiche.
- Les méthodes `showStudentList()` et `showForm()` construisent les réponses HTML avec un `PrintWriter`.
- Les valeurs textuelles sont échappées avant leur insertion dans le HTML.

![Capture d’écran de la version Servlet](screenshots/servlet.png)

**Ce que cette version illustre :** la Servlet gère les requêtes dans une classe Java, mais elle écrit encore elle-même le HTML.

## Version 3 : MVC (`mvc-dashboard`)

MVC signifie **Modèle–Vue–Contrôleur**. Cette version sépare le traitement, les données et la présentation.

- **Modèle et données :** `Student` représente une fiche ; `StudentDao` effectue les requêtes SQL ; `DB` ouvre la connexion.
- **Contrôleur :** `StudentController` reçoit les requêtes sur `/students`, choisit l’action, appelle le DAO et transmet les données à une vue.
- **Vues :** `WEB-INF/views/dashboard.jsp` affiche la liste ; `WEB-INF/views/student-form.jsp` affiche le formulaire.
- **Style :** `src/main/webapp/assets/style.css` définit l’apparence du tableau de bord.

Pour afficher la liste, le contrôleur place les résultats de `findAll()` dans l’attribut `students`, puis transfère la requête à `dashboard.jsp`. Pour modifier une fiche, il charge l’étudiant avec `findById()` et le transmet au formulaire. Les deux JSP se trouvent sous `WEB-INF`, donc l’utilisateur passe par le contrôleur pour y accéder.

![Capture d’écran du tableau de bord MVC](screenshots/mvc.png)

**Ce que cette version illustre :** les responsabilités sont réparties entre le contrôleur, les classes de données et les vues JSP. Cette structure facilite la lecture et l’évolution du projet.

## Comparaison des trois approches

| Version | Traitement des requêtes | Construction du HTML | Séparation des rôles |
|---|---|---|---|
| JSP | `students.jsp` | Dans la JSP | Traitement et affichage réunis |
| Servlet | `StudentServlet` | Dans le code Java | Traitement dans la Servlet, HTML construit par elle |
| MVC | `StudentController` | JSP dans `WEB-INF/views` | Contrôleur, DAO et vues séparés |

## Structure simplifiée du dépôt

```text
student-crud-homework/
├── database/
│   └── schema.sql
├── jsp-crud/
│   └── src/main/
│       ├── java/ma/school/dao/
│       └── webapp/students.jsp
├── servlet-crud/
│   └── src/main/java/ma/school/
│       ├── StudentServlet.java
│       └── dao/
├── mvc-dashboard/
│   └── src/main/
│       ├── java/ma/school/
│       └── webapp/WEB-INF/views/
└── screenshots/
    ├── jsp.png
    ├── servlet.png
    ├── mvc.png
    └── database.png
```

## Base de données

La table `STUDENTS` est créée avec les colonnes suivantes :

| Colonne | Rôle |
|---|---|
| `ID_STUDENT` | Identifiant numérique généré automatiquement et clé primaire |
| `FIRST_NAME_STUDENT` | Prénom, obligatoire, jusqu’à 100 caractères |
| `LAST_NAME_STUDENT` | Nom, obligatoire, jusqu’à 100 caractères |
| `DATE_BIRTH_STUDENT` | Date de naissance, obligatoire |

La capture ci-dessous montre les enregistrements de cette table dans phpMyAdmin.

![Capture d’écran de la table des étudiants dans phpMyAdmin](screenshots/database.png)

## Limites de l’exercice

Le projet est réalisé à des fins pédagogiques. Il ne comporte pas de connexion utilisateur ni de contrôle d’accès. Les paramètres MySQL fournis sont des valeurs locales de démonstration et doivent être adaptés à l’installation de chacun.
