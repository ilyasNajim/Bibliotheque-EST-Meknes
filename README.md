# Bibliothèque EST Meknès

Application JavaFX de gestion d'une bibliothèque avec MySQL.

## Captures d'écran

![Catalogue des livres](screenshots/01-catalogue.jpg)

## Prérequis

- JDK 23
- Maven
- MySQL 8 compatible

## Base de données

Pour une nouvelle installation, exécutez `database/schema.sql` dans MySQL Workbench. Le script crée une base vide avec les tables nécessaires. Il ne crée pas de compte ni de données de démonstration.

La connexion lit `BIBLIO_DB_URL`, `BIBLIO_DB_USER` et `BIBLIO_DB_PASSWORD` depuis l'environnement (ou les propriétés Java). Par défaut, l'application utilise `jdbc:mysql://localhost:3306/biblio_est_meknes`, l'utilisateur `root` et un mot de passe vide. Renseignez le mot de passe local de votre serveur MySQL avant de lancer l'application si nécessaire.

Pour créer un compte administrateur, compilez d'abord le projet, puis générez un hash BCrypt sans afficher le mot de passe saisi :

```powershell
$bcrypt = "$env:USERPROFILE\.m2\repository\org\mindrot\jbcrypt\0.4\jbcrypt-0.4.jar"
java -cp "target\classes;$bcrypt" ma.ests.biblio.PasswordHashGenerator
```

Dans Workbench, insérez ensuite le hash retourné dans `compte_utilisateur` :

```sql
INSERT INTO compte_utilisateur (login, mot_de_passe, role, actif)
VALUES ('admin', '<COLLER_LE_HASH_BCRYPT_ICI>', 'ADMIN', 1);
```

Le fichier `src/main/java/ma/ests/biblio/util/DataBase.sql` est un ancien export local contenant des données et des `DROP TABLE`. Il est exclu de Git : ne le publiez pas et ne le réexécutez pas sur une base à conserver.

## Lancer l'application

Dans PowerShell, depuis le dossier du projet :

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-23'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
$env:BIBLIO_DB_USER = 'root'
$env:BIBLIO_DB_PASSWORD = 'votre_mot_de_passe_mysql'
mvn javafx:run
```

Si le compte MySQL n'a pas de mot de passe, affectez une chaîne vide à `BIBLIO_DB_PASSWORD`. Pour construire le JAR :

```powershell
mvn -DskipTests package
```

## Publier sur GitHub

Le dossier du projet est actuellement sous `C:\Users\DELL`, qui est déjà détecté comme racine Git. Pour ne pas inclure d'autres fichiers personnels, créez un dépôt séparé **dans le dossier du projet**, puis vérifiez son chemin avant d'ajouter les fichiers :

```powershell
cd C:\Users\DELL\IdeaProjects\Bibliotheque-EST-Meknes_finale
git init
git rev-parse --show-toplevel
git add .
git status
git commit -m "Première version de la bibliothèque"
```

La commande `git rev-parse --show-toplevel` doit afficher le dossier `Bibliotheque-EST-Meknes_finale`. Vérifiez `git status` : le fichier `DataBase.sql`, les identifiants locaux et `target/` ne doivent pas apparaître.

Créez ensuite un dépôt vide sur GitHub, choisissez Public ou Private, puis reliez-le et envoyez le commit :

```powershell
git remote add origin https://github.com/<votre-nom>/<votre-depot>.git
git branch -M main
git push -u origin main
```

Avant un dépôt public, remplacez les données de démonstration visibles par des données fictives si elles identifient de vraies personnes.