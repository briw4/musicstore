# Music Store

Application Spring Boot pour le magasin de musique de M. Pierre Griffon, selon le cahier des charges du TP3.

## Prerequis

- JDK 21 ou version compatible plus recente.
- Acces Internet au premier lancement pour telecharger Maven et les dependances.
- Maven est fourni via Maven Wrapper, aucune installation separee n'est necessaire.

## Stack

- Java 21, Spring Boot 4.1.2, Maven Wrapper.
- Spring Web MVC, Spring Validation, Spring Boot DevTools, Lombok.
- Spring Boot Test pour les tests.

Spring Data JPA, PostgreSQL, Spring Security et JWT sont reserves aux prochains TP.

## Verification

Sous Windows PowerShell :

```powershell
.\mvnw.cmd verify
```

Sous Linux ou macOS :

```sh
./mvnw verify
```

La verification compile le projet, execute les tests et construit le JAR.

## Lancement

```powershell
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS, remplacer `.\mvnw.cmd` par `./mvnw`.
L'application utilise le port 8080 par defaut. Arreter avec `Ctrl+C`.

Apres `verify`, le JAR peut aussi etre lance directement :

```sh
java -jar target/musicstore-0.0.1-SNAPSHOT.jar
```

Aucune route metier n'est implementee a cette etape. Une reponse HTTP 404 sur `/` est donc normale.

## Architecture

Les packages se trouvent sous `src/main/java/fr/formation/musicstore` :

| Package | Responsabilite |
| --- | --- |
| `controller` | Exposer les routes REST |
| `service` | Appliquer les regles metier |
| `repository` | Stocker et rechercher les donnees en memoire |
| `entity` | Representer Instrument, Client, Panier et Commande |
| `dto` | Definir les donnees echangees par l'API |
| `mapper` | Convertir manuellement les entites et DTO |
| `exception` | Centraliser les erreurs metier et HTTP |
| `config` | Configurer l'application |

Les tests se trouvent sous `src/test/java/fr/formation/musicstore`, avec des dossiers pour les controllers, services et repositories.
Le test initial verifie que le contexte Spring demarre.

## Etat actuel

Initialisation uniquement : point d'entree Spring Boot, dependances, configuration minimale, structure des couches et test de demarrage.
Les fonctionnalites Instrument, Client, Panier et Commande seront ajoutees une par une, sur demande.

## Workflow

- Une branche par fonctionnalite.
- Des commits petits et cibles.
- Apres chaque fonctionnalite, attendre la demande de l'utilisateur avant de poursuivre.
- Ne pas utiliser de tiret cadratin dans les fichiers, messages de commit ou descriptions.
