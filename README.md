# Bibliothèque EST Meknès

Application de gestion d’une bibliothèque développée en JavaFX avec une base MySQL. Les lecteurs peuvent consulter le catalogue et emprunter des livres ; l’administrateur gère les livres, les adhérents et les retours.

## Captures d’écran

### Catalogue administrateur

![Catalogue administrateur](screenshots/01-catalogue.jpg)

### Catalogue lecteur

![Catalogue lecteur](screenshots/02-catalogue-lecteur.jpg)

### Gestion des adhérents

![Gestion des adhérents](screenshots/04-adherents.jpg)

### Emprunts en cours

![Emprunts en cours](screenshots/06-emprunt-en-cours.jpg)

## Fonctionnalités

- Connexion avec des rôles administrateur et lecteur.
- Consultation et recherche dans le catalogue.
- Gestion des livres, des catégories et des exemplaires disponibles.
- Gestion des adhérents.
- Enregistrement des emprunts, dates de retour prévues et retours.
- Mise à jour du stock lors d’un emprunt ou d’un retour.
- Mot de passe administrateur stocké sous forme de hash BCrypt.

## Technologies

- Java 23
- JavaFX
- MySQL 8+
- JDBC
- Maven

## Vérifications réalisées

- Compilation du projet avec Maven : réussie.
- Connexion et affichage des espaces administrateur et lecteur.
- Consultation du catalogue et des adhérents.
- Parcours d’emprunt et de retour effectué avec des données fictives sur une base temporaire.

Les captures utilisent des données de démonstration. Aucun compte réel ni mot de passe n’est fourni.

## Installation

### Prérequis

Installe Java JDK 23, Maven et MySQL 8 ou une version compatible.

### 1. Créer la base

Dans MySQL Workbench, exécute le script `database/schema.sql`. Il crée les tables nécessaires dans `biblio_est_meknes`, sans insérer de données de démonstration.

### 2. Configurer la connexion MySQL

Dans PowerShell, depuis le dossier du projet, indique les paramètres de ta propre installation MySQL :

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-23'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:BIBLIO_DB_URL = 'jdbc:mysql://localhost:3306/biblio_est_meknes'
$env:BIBLIO_DB_USER = 'root'
$env:BIBLIO_DB_PASSWORD = 'votre_mot_de_passe_mysql'
```

Si ton compte MySQL n’a pas de mot de passe, utilise une valeur vide :

```powershell
$env:BIBLIO_DB_PASSWORD = ''
```

### 3. Lancer l’application

```powershell
mvn javafx:run
```

Pour compiler et créer le JAR :

```powershell
mvn -DskipTests package
```

### 4. Créer le premier compte administrateur

Après compilation, génère un hash BCrypt. Le programme demande le mot de passe sans l’afficher :

```powershell
$bcrypt = "$env:USERPROFILE\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar"
java -cp "target\classes;$bcrypt" ma.ests.biblio.PasswordHashGenerator
```

Puis exécute dans MySQL Workbench en remplaçant le texte entre apostrophes par le hash généré :

```sql
INSERT INTO compte_utilisateur (login, mot_de_passe, role, actif)
VALUES ('admin', 'COLLER_LE_HASH_BCRYPT_ICI', 'ADMIN', 1);
```

## À propos des fichiers SQL

Utilise `database/schema.sql` pour créer une base vide. L’ancien export `src/main/java/ma/ests/biblio/util/DataBase.sql` contient des données locales et des commandes de suppression de tables ; il est exclu du dépôt Git.
