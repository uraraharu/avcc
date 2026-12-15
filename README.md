# Aux Claviers Citoyens — API de gestion de tournois e-sport

API REST **Java 21 / Spring Boot 3 / PostgreSQL** pour gérer les tournois, jeux, équipes, joueurs, rounds et matchs
du projet *Aux Claviers Citoyens*.

- Déploiement (Docker Compose, variables d'environnement, remplissage de la base) : **[DEPLOIEMENT.md](DEPLOIEMENT.md)**
- Démarrage rapide : `docker compose up -d --build`, puis `http://localhost:8080/api/tournois`

## Arborescence

```
api/                      Code de l'API (Maven)
  src/main/java/fr/acc/api/
    auth/                 Utilisateur courant, conversion des rôles Keycloak
    utilisateur/          Gestion des comptes via l'API d'administration Keycloak
    jeu/  joueur/  tournoi/  equipe/  round/  match/
    common/               Erreurs et réponses communes
    config/               Sécurité (resource server JWT), propriétés
  src/main/resources/db/migration/   Migrations Flyway : schéma, données de démo
  Dockerfile
keycloak/realm-acc.json   Realm Keycloak importé au premier démarrage (client, rôle admin, administrateur initial)
postgres/                 Script de création de la base de Keycloak
compose.yaml              Infrastructure (API + PostgreSQL + Keycloak)
.env                      Variables par défaut (dev) — les .env.*.local ne sont pas committés
.github/workflows/ci.yml  Intégration continue
```

Chaque feature regroupe dans un même dossier son modèle (`Tournoi`), son repository, son service, son contrôleur
et ses DTO (`CreerTournoiRequest`, `TournoiResponse`…).

## Authentification (Keycloak)

Les comptes, la connexion et la déconnexion sont gérés par **Keycloak** (realm `acc`) ; l'API ne stocke aucun
mot de passe et n'a pas de session.

- Les **lectures (`GET`) sont libres** ; création, modification et suppression exigent le **rôle de realm `admin`**.
- Le front se connecte via OpenID Connect (flux *Authorization Code* + PKCE) avec le client public `acc-front`,
  par exemple avec la bibliothèque `keycloak-js` :
  `url = KEYCLOAK_URL` (`http://localhost:8180` en dev), `realm = "acc"`, `clientId = "acc-front"`.
- Chaque requête protégée envoie le jeton d'accès : `Authorization: Bearer <access_token>`.
  L'API vérifie sa signature (clés du realm), son émetteur (`iss`), son audience (`acc-api`) et son expiration.
- Les administrateurs se gèrent dans la console Keycloak (`http://localhost:8180/admin`, realm `acc`) :
  créer l'utilisateur puis lui attribuer le rôle `admin`. L'inscription libre est désactivée.

## Contrat d'API

Les dates sont au format `DD/MM/YYYY` et les identifiants sont des UUID (un identifiant mal formé renvoie 400). Les erreurs suivent le format
`{ timestamp, status, error, message, champs? }` : 400 pour une donnée invalide, 401 si jeton absent ou invalide,
403 si le rôle `admin` manque, 404 si la ressource est introuvable, 409 en cas de conflit (doublon, tournoi complet…).

### Authentification — `/api/auth`

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/moi` 🔑 | — | `{ id, email, nom, roles }` (lus dans le jeton ; `id` = identifiant Keycloak) |

### Utilisateurs — `/api/utilisateurs`

Les comptes sont stockés dans Keycloak : l'API les lit et les modifie via l'API d'administration de Keycloak,
avec son compte de service `acc-api-admin`. `id` = identifiant Keycloak (le `id` renvoyé par `/api/auth/moi`).

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET 🔑 | `/{id}` | — | `{ id, email, nom }` |
| PATCH 👤 | `/{id}` | `{ email?, nom? }` | utilisateur mis à jour (409 si l'e-mail est déjà pris) |
| PUT 👤 | `/{id}/mot-de-passe` | `{ motDePasse }` (8 à 48 caractères) | message |

502 si Keycloak est injoignable ou refuse le compte de service.

### Jeux — `/api/jeux`

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/` | — | liste des jeux |
| POST 🔒 | `/` | `{ titre, imageUrl?, evenements?: [{ libelle, points }] }` | 201 + jeu |
| GET | `/{id}` | — | jeu |
| PATCH 🔒 | `/{id}` | `{ titre?, imageUrl?, evenements? }` | jeu mis à jour |
| DELETE 🔒 | `/{id}` | — | message (409 si utilisé par un tournoi) |

Les **évènements** d'un jeu (ex. : victoire → 3 pts, pentakill → 1 pt bonus) définissent les points de classement.

### Joueurs — `/api/joueurs`

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/` | — | liste `{ id, tagname, avatarUrl, equipeIds }` |
| POST 🔒 | `/` | `{ tagname, avatarUrl? }` | 201 + joueur |
| GET | `/{id}` | — | joueur |
| PATCH 🔒 | `/{id}` | `{ tagname?, avatarUrl? }` | joueur mis à jour |
| DELETE 🔒 | `/{id}` | — | message (le joueur est retiré de ses équipes) |

### Tournois — `/api/tournois`

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/` | — | liste `{ id, nom, jeu, actif, dateDebut, dateFin }` |
| POST 🔒 | `/` | `{ nom, jeuId, nombreEquipes (≥ 2), dateDebut?, dateFin?, actif? }` | 201 + détail |
| GET | `/{id}` | — | détail (jeu, dates, rounds) |
| PATCH 🔒 | `/{id}` | `{ nom?, jeuId?, actif?, nombreEquipes?, dateDebut?, dateFin? }` | détail mis à jour |
| DELETE 🔒 | `/{id}` | — | message (supprime aussi équipes, rounds, matchs) |

### Équipes — `/api/tournois/{tournoiId}/equipes`

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/` | — | liste `{ id, tournoiId, nom, imageUrl, points, joueurs: [{ id, tagname, avatarUrl }] }` |
| POST 🔒 | `/` | `{ nom, imageUrl? }` | 201 + équipe (409 si tournoi complet) |
| GET | `/{equipeId}` | — | équipe |
| PATCH 🔒 | `/{equipeId}` | `{ nom?, imageUrl? }` | équipe mise à jour |
| DELETE 🔒 | `/{equipeId}` | — | message |
| POST 🔒 | `/{equipeId}/joueurs/{joueurId}` | — | équipe avec ses joueurs |
| DELETE 🔒 | `/{equipeId}/joueurs/{joueurId}` | — | équipe avec ses joueurs |
| POST 🔒 | `/{equipeId}/evenements/{evenementId}` | — | équipe (points de l'évènement ajoutés) |

### Rounds — `/api/tournois/{tournoiId}/rounds`

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/` | — | liste `{ id, numero, nom, matchIds }` |
| GET | `/{roundId}` | — | round |
| POST 🔒 | `/` | `[{ id?, numero }]` | 201 + tournoi avec ses rounds |
| DELETE 🔒 | `/{roundId}` | — | tournoi avec ses rounds (matchs du round supprimés) |

### Matchs

| Méthode | Route | Corps | Réponse |
|---|---|---|---|
| GET | `/api/tournois/{tournoiId}/matchs` | — | liste `{ id, roundId, numero, scores: [{ equipeId, score }] }` |
| GET | `/api/tournois/{tournoiId}/matchs/{matchId}` | — | match |
| PUT 🔒 | `/api/tournois/{tournoiId}/matchs/{matchId}/scores/{equipeId}` | `{ score }` | message |
| POST 🔒 | `/api/rounds/{roundId}/matchs` | `{ id?, numero, equipeIds }` | 201 + round avec ses matchs |
| POST 🔒 | `/api/rounds/{roundId}/matchs/lot` | `[{ id?, numero, equipeIds }]` | 201 + round avec ses matchs |
| DELETE 🔒 | `/api/rounds/{roundId}/matchs/{matchId}` | — | round avec ses matchs |

🔑 = jeton Keycloak valide requis · 👤 = le titulaire du compte ou un `admin` · 🔒 = jeton avec le rôle `admin` requis.

## Développement local

```bash
docker compose up -d postgres              # PostgreSQL seul
cd api
DATABASE_PASSWORD=dev-acc-a-changer mvn spring-boot:run   # migrations Flyway au démarrage
mvn verify                                 # tests + couverture (PostgreSQL embarqué, Docker non requis)
```
