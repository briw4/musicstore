# Griffon Musique frontend

Application Angular 21 standalone avec Angular Material. La structure adapte Spike Free
de WrapPixel. La boutique Griffon Musique porte le nom de Pierre Griffon et utilise
une identite vintage : papier ivoire et bordeaux. Plus Jakarta Sans, la police d'origine de Spike,
est conservee partout, y compris les titres, le nom de la boutique et les prix.
Les controles et les cadres utilisent des angles sobres; le theme couvre aussi le compte et la commande.
Les fichiers utiles sont reimplementes pour Music Store; les pages de demonstration,
publicites et donnees fictives du template ne sont pas importees.
Voir [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) pour la provenance et la licence.
L'accueil utilise une photo de concert en fond; sa provenance est dans
[images/CONCERT_SOURCE.md](public/images/CONCERT_SOURCE.md). Les textes restent descriptifs et directs.

## Demarrage

Prerequis : Node.js `^20.19.0`, `^22.12.0` ou `>=24.0.0` et npm.
Depuis ce dossier :

```sh
npm ci
npm start
```

Ouvrir <http://127.0.0.1:4200>. Arreter avec `Ctrl+C`.
Sous PowerShell, utiliser `npm.cmd` si la politique d'execution bloque `npm.ps1`.
Les polices et illustrations sont servies localement, sans requete vers Google Fonts.

Dans un autre terminal, lancer le backend depuis la racine du depot :

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Le proxy de developpement transmet `/api/**`, `/v3/api-docs` et `/swagger-ui/**`
a Spring Boot sur `http://localhost:8080`. Le chemin `/swagger-ui.html` est aussi couvert.
La cible est configurable avec `MUSICSTORE_API_TARGET` dans [proxy.conf.cjs](proxy.conf.cjs).
Les futurs services HTTP utiliseront des URL relatives `/api/...`, sans changer CORS.
La documentation de l'API reste disponible sur `/swagger-ui/index.html` lorsque Spring Boot est lance.

## Verification

```sh
npm run build
npx playwright install chromium
npm test
```

Le build optimise est genere dans `dist/musicstore/browser`.
Construire d'abord le JAR avec le Maven Wrapper depuis le dossier `backend/`.
Les tests lancent leur propre backend sur 18080, avec H2 en memoire et donnees initiales,
et Angular sur 4300. Ils ne modifient pas la base locale ni les serveurs sur 4200/8080.
Les tests couvrent les routes, les recherches combinees, le tri, la pagination,
les photos, les erreurs reseau, le clavier et le menu mobile. Le parcours client
teste l'inscription, la connexion, le panier, les quantites, le retrait d'articles,
la validation d'une commande et la consultation de son historique.
Les tests couvrent aussi les sessions invalides, les conflits de stock, la perte
de la reponse de confirmation et l'isolation entre deux comptes.
Les captures se trouvent dans `test-results/`, ignore par Git.

Audit au 18 novembre 2026 : `npm audit --omit=dev` ne signale aucune vulnerabilite.
L'audit complet signale 27 alertes dans l'outillage de developpement (14 moderees,
13 elevees), notamment dans les dependances de la CLI et du build Angular.
L'avis [picomatch GHSA-fc5q-39xc-vjpf](https://github.com/advisories/GHSA-fc5q-39xc-vjpf)
ne dispose pas encore de version corrigee. Le serveur de developpement ecoute
uniquement sur `127.0.0.1`. Suivre les mises a jour de l'outillage avant de l'exposer.

Pour un deploiement, servir ce dossier avec un retour vers `index.html` pour les
routes Angular et transmettre les chemins API et Swagger a Spring Boot sur la meme origine.
Le proxy `ng serve` sert uniquement au developpement.

## Perimetre de cette branche

Accueil en francais, theme Material, navigation responsive et page introuvable.
Le catalogue public `/catalogue` et les fiches `/instruments/:id` utilisent l'API reelle.
La recherche par nom ou marque, la famille, le budget maximum et la disponibilite
peuvent etre combines. Le tri et la pagination sont effectues par le serveur.
Les filtres restent dans l'URL pour le rechargement et le retour navigateur.
Les dix photos initiales sont locales; leur provenance est detaillee dans
[images/instruments/SOURCES.md](public/images/instruments/SOURCES.md).
Un visuel explicite remplace les photos manquantes des nouveaux modeles.

Les routes `/inscription` et `/connexion` creent un compte CLIENT et ouvrent une session JWT.
`/compte` affiche uniquement le profil de la personne connectee. La session est conservee
dans `sessionStorage`, expire automatiquement et est effacee a la deconnexion.
Les mots de passe ne sont jamais sauvegardes dans le navigateur. Les appels `/api/`
portent le JWT; une reponse 401 invalide la session et invite a se reconnecter.
Un retour apres connexion accepte uniquement les routes locales du magasin.

`/panier` permet d'ajouter des articles depuis leur fiche, de modifier les quantites,
de retirer une ligne et de confirmer une commande. Les prix, totaux et stocks
proviennent du serveur. Les appels en cours bloquent les doubles soumissions.
`/commandes` montre l'historique du compte connecte; `/commandes/:id` affiche
les articles et les prix enregistres lors de l'achat. Une reponse de confirmation
perdue invite a consulter cet historique avant de refaire une tentative.

La validation enregistre une commande dans H2. Aucun paiement en ligne n'est integre.
Les paniers restent en memoire sur le serveur; un redemarrage peut les vider.
Le navigateur conserve leur identifiant par compte et recree un panier si cet
identifiant n'existe plus. Les commandes, profils et comptes restent persistants.
