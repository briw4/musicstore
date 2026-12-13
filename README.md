# Griffon Musique

[![CI](https://github.com/briw4/musicstore/actions/workflows/ci.yml/badge.svg)](https://github.com/briw4/musicstore/actions/workflows/ci.yml)

Application Spring Boot pour le magasin de musique de M. Pierre Griffon.

## Structure du depot

- `backend/` : API Spring Boot (code Java, tests, Maven Wrapper).
- `frontend/` : site Angular.
- `Dockerfile` et `.github/workflows/` a la racine : image Docker et CI/CD.

Les commandes Maven de ce document s'executent depuis le dossier `backend/`.

## Prerequis

- JDK 21 ou version compatible plus recente.
- Acces Internet au premier lancement pour telecharger Maven et les dependances.
- Maven est fourni via Maven Wrapper, aucune installation separee n'est necessaire.

## Stack

- Java 21, Spring Boot 4.1.2, Maven Wrapper.
- Spring Web MVC, Spring Validation, Spring Boot DevTools, Lombok.
- Spring Data JPA et H2 pour la persistance des instruments et des clients.
- Spring Boot Test pour les tests.

La persistance utilise H2 embarque sur fichier. Spring Security protege les ressources avec des JWT et les roles CLIENT/ADMIN.

## Verification

Sous Windows PowerShell :

```powershell
cd backend
.\mvnw.cmd verify
```

Sous Linux ou macOS :

```sh
cd backend
./mvnw verify
```

La verification compile le projet, execute les tests et construit le JAR.

## Integration continue

Le workflow GitHub Actions `.github/workflows/ci.yml` se lance a chaque pull request vers `main` et a chaque push sur `main`.
Il contient trois jobs :

- `build` : installe Java 21 (Temurin), garde les dependances Maven en cache, puis execute `./mvnw -B verify` dans `backend/`.
- `frontend` : construit le JAR, installe Node.js 24, construit le site Angular puis lance les tests navigateur Playwright.
  En cas d'echec, les captures sont conservees 7 jours dans l'artefact `playwright-results`.
- `publish` : apres un push sur `main` et seulement si les deux autres jobs passent, construit l'image Docker et la publie sur GitHub Container Registry.

Les tests utilisent une base H2 en memoire, aucun service externe n'est necessaire.
Le badge en haut de ce fichier indique le resultat du dernier lancement sur `main`.
Dependabot verifie chaque semaine les versions des actions GitHub.

## Image Docker

L'image est publiee sous `ghcr.io/briw4/musicstore` avec les tags `latest` et `sha-<commit>`.
Le `Dockerfile` construit le site Angular avec Node.js, l'ajoute aux fichiers statiques du backend, construit le JAR avec Maven
puis le copie dans une image Java 21 JRE, executee par un utilisateur non root.
Une seule image sert donc le site et l'API sur le meme port, sans proxy ni CORS.

Si le depot est prive, se connecter d'abord avec un token GitHub qui a le droit `read:packages` :

```sh
docker login ghcr.io -u <utilisateur-github>
```

Lancer le site et l'API sur le port 8080 en gardant la base H2 dans un volume :

```sh
docker run -d --name musicstore -p 8080:8080 \
  -e MUSICSTORE_ADMIN_EMAIL=admin@musicstore.example \
  -e MUSICSTORE_ADMIN_PASSWORD='<mot de passe de 12 caracteres ou plus>' \
  -e MUSICSTORE_JWT_SECRET="$(openssl rand -base64 48)" \
  -v musicstore-data:/app/data \
  ghcr.io/briw4/musicstore:latest
```

Ouvrir <http://localhost:8080> pour le site, `/api/...` pour l'API et `/swagger-ui.html` pour la documentation.
Les routes du site comme `/catalogue` ou `/instruments/5` renvoient `index.html`, puis Angular affiche la page.
Les donnees restent dans le volume `musicstore-data` apres l'arret ou la mise a jour du conteneur.
Pour garder les jetons valides entre deux lancements, reutiliser la meme valeur de `MUSICSTORE_JWT_SECRET`.
Pour construire l'image en local, depuis la racine du depot : `docker build -t musicstore .`

## Lancement

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Sous Linux ou macOS, remplacer `.\mvnw.cmd` par `./mvnw`.
L'application utilise le port 8080 par defaut. Arreter avec `Ctrl+C`.

Apres `verify`, le JAR peut aussi etre lance directement depuis `backend/` :

```sh
java -jar target/musicstore-0.0.1-SNAPSHOT.jar
```

L'API est accessible sous `/api/instruments`. En developpement, le site se lance a part (voir Frontend Angular), une reponse HTTP 404 sur `/` est donc normale.

## Frontend Angular

Le dossier `frontend/` contient l'interface Angular Material inspiree de Spike Free.
Dans un second terminal, avec Node.js `^20.19.0`, `^22.12.0` ou `>=24.0.0` :

```sh
cd frontend
npm ci
npm start
```

Ouvrir <http://127.0.0.1:4200>. Le proxy transmet les routes API et Swagger au backend sur le port 8080.
L'accueil, le catalogue avec photos et les fiches instrument sont disponibles.
Les clients peuvent s'inscrire, se connecter, gerer leur panier et confirmer
une commande, puis consulter leur historique personnel. Aucun paiement en ligne n'est integre.
Le [guide frontend](frontend/README.md) decrit le build, les tests navigateur et la provenance du template.

## Base de donnees

Executer les commandes depuis le dossier `backend/` pour conserver le meme chemin de base.
Le catalogue et les clients utilisent `jdbc:h2:file:./data/musicstore`, avec les fichiers dans `backend/data/`.
H2 cree notamment `backend/data/musicstore.mv.db`. Le dossier est ignore par Git.
Les instruments et les clients restent disponibles apres l'arret et le redemarrage de l'application.

Le schema est gere par `spring.jpa.hibernate.ddl-auto=update` pour conserver les donnees entre les lancements.
Les connexions appliquent `SET WRITE_DELAY 0` pour ecrire les validations H2 sans delai, y compris avec une URL personnalisee.
La configuration des connexions se trouve dans `backend/src/main/resources/application.properties`.
Pour utiliser un autre fichier, definir `SPRING_DATASOURCE_URL`, par exemple sous PowerShell :

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:h2:file:./data/demo"
.\mvnw.cmd spring-boot:run
```

Les tests Spring utilisent le profil `test` et une base H2 en memoire isolee par contexte.
Les tests de redemarrage utilisent des fichiers temporaires et verifient les instruments et les clients entre plusieurs lancements.
Ils couvrent aussi la recherche d'un client apres un changement d'adresse email.
Les tests ne modifient pas la base locale `data/musicstore`.

Les paniers restent en memoire a cette etape.

## Demarrage avec un administrateur

Au premier lancement, configurer les identifiants de l'administrateur dans le terminal qui lance le serveur :

```powershell
$env:MUSICSTORE_ADMIN_EMAIL = "admin@musicstore.example"
$secure = Read-Host "Mot de passe administrateur (12 a 128 caracteres)" -AsSecureString
$env:MUSICSTORE_ADMIN_PASSWORD = [Net.NetworkCredential]::new("", $secure).Password
$bytes = New-Object byte[] 48
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:MUSICSTORE_JWT_SECRET = [Convert]::ToBase64String($bytes)
.\mvnw.cmd spring-boot:run
```

Conserver la meme valeur `MUSICSTORE_JWT_SECRET` dans l'environnement du serveur pour les prochains lancements.
La cle configuree doit contenir au moins 32 octets. Sans cle configuree, une cle aleatoire est generee au demarrage et les anciens jetons sont invalides au redemarrage.
Les mots de passe sont haches avec PBKDF2 et un sel aleatoire; ils ne sont pas stockes en clair.
Les variables administrateur servent uniquement a creer le compte initial. Elles ne changent pas le mot de passe d'un compte existant.
Un compte CLIENT existant ne peut pas etre promu par cet amorcage.

Dans un second terminal, se connecter et preparer les en-tetes utilises par les exemples de gestion :

```powershell
$loginEmail = Read-Host "Email administrateur"
$loginSecret = Read-Host "Mot de passe administrateur" -AsSecureString
$body = @{ email = $loginEmail; password = [Net.NetworkCredential]::new("", $loginSecret).Password } | ConvertTo-Json
$session = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/auth/connexion" -ContentType "application/json" -Body $body
$headers = @{ Authorization = "Bearer $($session.accessToken)" }
```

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

$instrument = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/instruments" -Headers $headers -ContentType "application/json" -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/api/instruments/$($instrument.id)"
```

Le meme corps JSON est utilise pour `PUT`. L'identifiant est genere par le serveur et ignore dans les corps des requetes.
Le nom et la marque sont obligatoires et ne peuvent pas etre blancs.
Le nom et la marque sont limites a 255 caracteres. La description accepte des textes longs.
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

Les instruments et les clients sont stockes en base H2. Les paniers sont perdus au redemarrage de l'application.
Les modifications simultanees detectees par le verrouillage optimiste retournent `409 Conflict`.

## Recherche d'instruments

Chaque recherche retourne une liste de `InstrumentDTO`, triee par identifiant croissant.
Le resultat est `200 OK` avec `[]` lorsqu'aucun instrument ne correspond.
Les filtres sont executes en base via des [methodes derivees Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html).

| Route GET | Parametre obligatoire | Critere |
| --- | --- | --- |
| `/api/instruments/recherche/marque` | `marque` | Marque exacte, sans distinction de casse |
| `/api/instruments/recherche/type` | `type` | Type exact |
| `/api/instruments/recherche/prix` | `minimum` | Prix strictement superieur au montant |
| `/api/instruments/recherche/stock` | `seuil` | Stock strictement inferieur au seuil |

La marque doit contenir entre 1 et 255 caracteres et ne peut pas etre blanche.
Les espaces entourant le parametre de marque sont ignores. Les caracteres `%` et `_` sont des caracteres ordinaires.
Le type doit valoir `GUITARE`, `PIANO`, `BATTERIE` ou `ACCESSOIRE`.
Le prix minimum doit etre positif ou nul, avec au plus 10 chiffres entiers et 2 decimales.
Le seuil de stock est un entier entre 0 et 2147483647.
Un parametre manquant ou invalide retourne `400 Bad Request`.

Exemples sous PowerShell :

```powershell
$api = "http://localhost:8080/api/instruments/recherche"
Invoke-RestMethod -Uri "$api/marque?marque=Fender"
Invoke-RestMethod -Uri "$api/type?type=GUITARE"
Invoke-RestMethod -Uri "$api/prix?minimum=1000.00"
Invoke-RestMethod -Uri "$api/stock?seuil=5"
```

Le prix `1000.00` est exclu d'une recherche avec `minimum=1000.00`.
Le stock `5` est exclu d'une recherche avec `seuil=5`, tandis que les stocks nuls sont inclus.
Un seuil de stock nul retourne une liste vide.

## API clients

| Methode | Route | Resultat |
| --- | --- | --- |
| `GET` | `/api/clients` | Liste des clients, `200 OK` |
| `GET` | `/api/clients/{id}` | Client, `200 OK` |
| `GET` | `/api/clients/recherche?email=...` | Client retrouve par email, `200 OK` |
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

$client = Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/clients" -Headers $headers -ContentType "application/json" -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/api/clients/$($client.id)" -Headers $headers
```

Le meme corps JSON est utilise pour `PUT`. L'identifiant est genere par le serveur et ignore dans les corps des requetes.
Le nom, le prenom et l'email sont obligatoires et ne peuvent pas etre blancs. L'email doit etre valide. Le telephone est facultatif.
Chaque champ texte est limite a 255 caracteres, y compris le telephone lorsqu'il est renseigne.
Les adresses email sont stockees en minuscules et sont uniques en base.
La recherche ignore la casse. Une adresse deja attribuee a un autre client retourne `409 Conflict` a la creation comme a la modification.
Un client peut conserver sa propre adresse lors d'une modification.

Exemple de recherche par email sous PowerShell :

```powershell
$email = [uri]::EscapeDataString($client.email)
Invoke-RestMethod -Uri "http://localhost:8080/api/clients/recherche?email=$email" -Headers $headers
```

Le parametre `email` est obligatoire et doit contenir une adresse valide, sinon `400 Bad Request`.
Une adresse inconnue retourne `404 Not Found`. Modifier une adresse rend la nouvelle adresse recherchable et libere l'ancienne.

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
La creation des commandes revalide les prix et le stock avant de les figer dans la commande.
Le retrait supprime toute la ligne, meme si l'instrument a ete supprime du catalogue depuis son ajout.

Les donnees invalides retournent `400 Bad Request`.
Un client, panier ou instrument inexistant, ou une ligne absente lors du retrait, retourne `404 Not Found`.
Un stock insuffisant retourne `409 Conflict`, au format `application/problem+json`.
Une operation refusee ne modifie pas le panier.

## Commandes

| Methode | Route | Usage |
| --- | --- | --- |
| `POST` | `/api/commandes` | Creer depuis `{"panierId":1}`, retour `201` |
| `GET` | `/api/commandes/{id}` | Consulter une commande |
| `GET` | `/api/commandes/client/{clientId}` | Historique d'un client |
| `GET` | `/api/commandes` | Historique global |
| `PATCH` | `/api/commandes/{id}/statut` | Corps `{"statut":"EXPEDIEE"}` |

La validation relit les prix et les stocks courants, fige les articles et diminue le stock dans la meme transaction.
Le panier est vide seulement apres la validation de la transaction. Une erreur conserve son contenu.
Une commande vide ou un stock insuffisant retourne `409 Conflict`.
Les creations concurrentes ne peuvent pas vendre plus que le stock disponible.
Les articles conservent leur nom et leur prix meme si le catalogue change ou si un instrument est supprime.
Une commande validee suit les transitions `VALIDEE` puis `EXPEDIEE` puis `LIVREE`.
Une transition interdite retourne `409 Conflict`; un identifiant inexistant retourne `404 Not Found`.

## Jeu initial

Au premier demarrage, un jeu de 10 instruments, 5 clients et 2 commandes est charge automatiquement.
Les stocks sont varies : apres les 2 commandes, 4 produits ont moins de 5 exemplaires et le piano FP10 est en rupture.
Par exemple, `GET /api/instruments/recherche/stock?seuil=5` retourne Stratocaster, P45, FP10 et Stage Custom.
Le chargement est transactionnel et un marqueur en base empeche les doublons et un second retrait de stock.
Les demarrages suivants conservent les modifications effectuees sur ces donnees.
Pour recharger le jeu initial, arreter l'application puis supprimer le dossier `backend/data/` ou utiliser une autre base avec `SPRING_DATASOURCE_URL`.
Pour desactiver le chargement, definir `MUSICSTORE_DEMO_ENABLED=false` ou lancer avec `--musicstore.demo.enabled=false`.
Les profils de test et de verification des redemarrages ne chargent pas ce jeu.

## Statistiques

`GET /api/statistiques/catalogue` expose le nombre de produits, la quantite totale et la valeur du stock.
La reponse comprend le prix moyen arrondi a deux decimales, le produit le plus cher et la repartition par marque.
Elle inclut les ruptures, les produits ayant moins de 5 unites et la valeur de stock par marque.
Les calculs utilisent les Streams Java et `BigDecimal`. Un catalogue vide retourne des zeros et un produit le plus cher nul.

## Catalogue pagine et multicritere

`GET /api/instruments/catalogue` combine les filtres facultatifs `marque`, `type`, `minimum` et `seuil` avec un ET logique.
Les comparaisons de prix et de stock restent strictes. La marque est comparee sans distinction de casse.
Les parametres `page` et `taille` valent respectivement 0 et 20 par defaut; la taille est limitee a 100, la page a 1000000.
`tri` accepte `id`, `nom`, `marque`, `prix` ou `quantiteStock`; `direction` accepte `ASC` ou `DESC`.
Le tri secondaire par identifiant stabilise les pages lorsque des valeurs sont egales.
La reponse contient `contenu`, `page`, `taille`, `totalElements` et `totalPages`.
Exemple : `/api/instruments/catalogue?marque=Fender&type=GUITARE&minimum=100&taille=5&tri=prix&direction=DESC`.

## Documentation interactive

Swagger UI est disponible sur `/swagger-ui/index.html` et la specification OpenAPI sur `/v3/api-docs`.
Les filtres du catalogue sont presentes comme parametres de requete dans la documentation interactive.

## Authentification et droits

| Operation | Acces |
| --- | --- |
| Lecture et recherche du catalogue, Swagger | Public |
| Inscription et connexion | Public |
| Creation directe de clients, annuaire et recherche par email | ADMIN |
| Ecriture du catalogue, statistiques et historique global des commandes | ADMIN |
| Modification du statut d'une commande | ADMIN |
| Profil, panier, commande et historique individuel | Proprietaire ou ADMIN |

`POST /api/auth/inscription` accepte `{"client":{"nom":"Nom","prenom":"Prenom","email":"client@example.com"},"password":"..."}`.
Le mot de passe doit contenir 12 a 128 caracteres. L'inscription cree toujours un compte CLIENT et un nouveau profil.
Les profils du jeu initial ne possedent pas de compte de connexion.
`POST /api/auth/connexion` accepte `{"email":"client@example.com","password":"..."}`.
La connexion ignore la casse de l'email. Modifier son adresse dans son profil modifie aussi l'adresse de connexion.
La reponse contient `accessToken`, `tokenType`, `expiresIn`, `clientId` et `role`.

Envoyer `Authorization: Bearer <accessToken>` sur les routes protegees.
Dans Swagger UI, utiliser **Authorize** et coller uniquement la valeur `accessToken`.
Les JWT expirent apres 30 minutes par defaut. `MUSICSTORE_JWT_TTL` accepte une duree ISO, par exemple `PT15M`, entre une seconde et 24 heures.
Les signatures HS256, l'emetteur, l'audience, l'expiration et les droits sont verifies. Le serveur ne cree pas de session HTTP.
Une authentification absente ou invalide retourne `401`; un acces interdit retourne `403`, au format `application/problem+json`.

## Architecture

Les packages se trouvent sous `backend/src/main/java/fr/formation/musicstore` :

| Package | Responsabilite |
| --- | --- |
| `controller` | Exposer les routes REST |
| `service` | Appliquer les regles metier |
| `repository` | Persister instruments, clients, commandes et comptes via JPA; gerer les paniers en memoire |
| `entity` | Representer Instrument, Client, Panier et Commande |
| `dto` | Definir les donnees echangees par l'API |
| `mapper` | Convertir manuellement les entites et DTO |
| `exception` | Centraliser les erreurs metier et HTTP |
| `config` | Configurer l'application |

Les tests se trouvent sous `src/test/java/fr/formation/musicstore`, avec des dossiers pour les controllers, services et repositories.
Le test initial verifie que le contexte Spring demarre.
Les tests instruments, clients et paniers couvrent les repositories en memoire, les services et les routes REST avec validation et gestion des erreurs.
Les tests paniers verifient aussi les totaux decimaux, les limites de stock et les ajouts concurrents.
Les tests JPA verifient les operations en base, la precision des prix, les textes longs et le verrouillage optimiste.
Les tests clients couvrent aussi l'unicite des emails, les recherches sans distinction de casse et le retour arriere des mises a jour refusees.
Les tests de recherche couvrent les quatre criteres, les seuils stricts, les parametres invalides et les resultats apres modification ou redemarrage.
`Instrument` reste un objet metier immuable. `InstrumentJpaEntity` et son mapper portent la representation JPA.
`Client` reste egalement immuable; `ClientJpaEntity` et son mapper portent sa representation JPA.
Les repositories d'instruments et clients en memoire sont conserves uniquement dans les sources de test.

## Etat actuel

Initialisation, instruments, clients et paniers implementes, avec persistance JPA/H2 des instruments et des clients.
La recherche d'instruments par marque, type, prix et stock est disponible via l'API REST.
Les commandes persistantes, le jeu initial et les statistiques sont implementes.
Les bonus incluent pagination, tri, recherche multicritere et Swagger/OpenAPI.
Le catalogue accepte aussi `recherche` (nom ou marque), `maximum` (prix inclusif)
et `disponible=true` (stock strictement positif), combinables avec les autres filtres.
La securite couvre inscription, connexion JWT, roles CLIENT/ADMIN et isolation des ressources par proprietaire.
