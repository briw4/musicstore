# Music Store frontend

Application Angular 21 standalone avec Angular Material. Le layout adapte Spike Free
de WrapPixel : navigation laterale, palette bleue et police Plus Jakarta Sans.
Les fichiers utiles sont reimplementes pour Music Store; les pages de demonstration,
publicites et donnees fictives du template ne sont pas importees.
Voir [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) pour la provenance et la licence.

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

Dans un autre terminal, depuis la racine du depot :

```powershell
.\mvnw.cmd spring-boot:run
```

Le proxy de developpement transmet `/api/**`, `/v3/api-docs` et `/swagger-ui/**`
a Spring Boot sur `http://localhost:8080`. Le chemin `/swagger-ui.html` est aussi couvert.
La cible est configurable dans [proxy.conf.json](proxy.conf.json).
Les futurs services HTTP utiliseront des URL relatives `/api/...`, sans changer CORS.
La documentation de l'API depuis le pied de page necessite que Spring Boot soit lance.

## Verification

```sh
npm run build
npx playwright install chromium
npm test
```

Le build optimise est genere dans `dist/musicstore/browser`.
Les tests navigateur couvrent les routes, le rechargement, l'acces au clavier,
l'absence de debordement horizontal et le menu mobile. Ils ne necessitent pas l'API.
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
Catalogue, commandes, clients et statistiques sont annonces comme fonctionnalites a venir.
L'authentification JWT et les ecrans metier seront branches dans des fonctionnalites separees.
