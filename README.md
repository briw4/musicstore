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

La persistance utilisera H2 ou SQLite. Spring Security et JWT seront introduits dans une etape separee.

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

L'API est accessible sous `/api/instruments`. Une reponse HTTP 404 sur `/` est normale.

## API instruments

| Methode | Route | Resultat |
| --- | --- | --- |
| `GET` | `/api/instruments` | Liste des instruments, `200 OK` |
| `GET` | `/api/instruments/{id}` | Instrument et stock disponible, `200 OK` |
| `POST` | `/api/instruments` | Creation, `201 Created` avec en-tete `Location` |
| `PUT` | `/api/instruments/{id}` | Remplacement des informations, `200 OK` |
| `DELETE` | `/api/instruments/{id}` | Suppression, `204 No Content` |

Exemple de creation sous PowerShell :

```powershell
$body = @{
    nom = "Guitare acoustique"
    marque = "Yamaha"
    type = "GUITARE"
    prix = 199.90
    quantiteStock = 3
    description = "Guitare pour debutant"
} | ConvertTo-Json

$instrument = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/instruments" -ContentType "application/json" -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/api/instruments/$($instrument.id)"
```

Le meme corps JSON est utilise pour `PUT`. L'identifiant est genere par le serveur et ignore dans les corps des requetes.
Le nom et la marque sont obligatoires et ne peuvent pas etre blancs.
Le type est obligatoire et doit valoir `GUITARE`, `PIANO`, `BATTERIE` ou `ACCESSOIRE`, sinon `400 Bad Request`.
Le prix est obligatoire, positif ou nul, avec au plus 10 chiffres entiers et 2 decimales.
La quantite en stock est obligatoire et doit etre un entier entre 0 et 2147483647. La description est facultative.

Un instrument inexistant retourne `404 Not Found`, y compris pour `PUT` et `DELETE`.
Un JSON invalide, un identifiant non numerique ou des donnees invalides retournent `400 Bad Request`.
Les erreurs utilisent le format `application/problem+json`. Les erreurs de validation incluent un objet `errors` par champ :

```json
{
  "type": "about:blank",
  "title": "Erreur de validation",
  "status": 400,
  "detail": "Les donnees fournies sont invalides",
  "instance": "/api/instruments",
  "errors": {
    "quantiteStock": "La quantite en stock doit etre positive ou nulle"
  }
}
```

Les donnees sont stockees en memoire et perdues au redemarrage de l'application.

## API clients

| Methode | Route | Resultat |
| --- | --- | --- |
| `GET` | `/api/clients` | Liste des clients, `200 OK` |
| `GET` | `/api/clients/{id}` | Client, `200 OK` |
| `POST` | `/api/clients` | Creation, `201 Created` avec en-tete `Location` |
| `PUT` | `/api/clients/{id}` | Modification des informations, `200 OK` |

Exemple de creation sous PowerShell :

```powershell
$body = @{
    nom = "Dupont"
    prenom = "Jean"
    email = "jean.dupont@example.com"
    telephone = "0601020304"
} | ConvertTo-Json

$client = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/clients" -ContentType "application/json" -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/api/clients/$($client.id)"
```

Le meme corps JSON est utilise pour `PUT`. L'identifiant est genere par le serveur et ignore dans les corps des requetes.
Le nom, le prenom et l'email sont obligatoires et ne peuvent pas etre blancs. L'email doit etre valide. Le telephone est facultatif.

Un client inexistant retourne `404 Not Found`, y compris pour `PUT`.
Les erreurs utilisent le meme format `application/problem+json` que pour les instruments.

## API paniers

| Methode | Route | Resultat |
| --- | --- | --- |
| `POST` | `/api/paniers` | Creation, `201 Created` avec en-tete `Location` |
| `GET` | `/api/paniers/{id}` | Panier, articles et montant total, `200 OK` |
| `GET` | `/api/paniers/{id}/total` | Montant total sous forme de nombre JSON, `200 OK` |
| `POST` | `/api/paniers/{id}/instruments` | Ajout d'une quantite et retour du panier, `200 OK` |
| `DELETE` | `/api/paniers/{id}/instruments/{instrumentId}` | Retrait de toute la ligne et retour du panier, `200 OK` |

Corps JSON pour creer un panier, avec l'identifiant d'un client existant :

```json
{
  "clientId": 1
}
```

Corps JSON pour ajouter un instrument existant :

```json
{
  "instrumentId": 1,
  "quantite": 2
}
```

Un panier contient `id`, `clientId`, `articles` et `montantTotal`.
Chaque article contient le DTO `instrument`, la `quantite` et le `sousTotal`.
Les identifiants envoyes doivent etre positifs. La quantite est un entier obligatoire entre 1 et 2147483647.

Un nouvel ajout du meme instrument cumule les quantites dans une seule ligne.
La quantite cumulee ne peut pas depasser le stock courant du catalogue.
Les prix et informations de chaque instrument sont captures lors du dernier ajout a sa ligne.
Ajouter a nouveau le meme instrument actualise toutes les unites de cette ligne au prix courant.
Les montants utilisent `BigDecimal`; un panier vide a un total de zero.

L'ajout au panier ne reserve pas le stock et ne modifie pas le catalogue.
La future creation de commandes devra revalider les prix et le stock.
Le retrait supprime toute la ligne, meme si l'instrument a ete supprime du catalogue depuis son ajout.

Les donnees invalides retournent `400 Bad Request`.
Un client, panier ou instrument inexistant, ou une ligne absente lors du retrait, retourne `404 Not Found`.
Un stock insuffisant retourne `409 Conflict`, au format `application/problem+json`.
Une operation refusee ne modifie pas le panier.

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
Les tests instruments, clients et paniers couvrent les repositories en memoire, les services et les routes REST avec validation et gestion des erreurs.
Les tests paniers verifient aussi les totaux decimaux, les limites de stock et les ajouts concurrents.

## Etat actuel

Initialisation, instruments, clients et paniers implementes : entites, DTO, mappers manuels, repositories en memoire, services, controleurs REST, validation et tests.
Les commandes, la persistance et la securite seront ajoutees dans les prochaines etapes.
