# Procédure de déploiement — API Aux Claviers Citoyens

L'application (API Spring Boot), sa base **PostgreSQL** et le serveur d'authentification **Keycloak** sont déployés
avec **Docker Compose** à partir du fichier [`compose.yaml`](compose.yaml). Tout le paramétrage passe par des
**variables d'environnement**.

## 1. Prérequis

| Outil | Version minimale |
|---|---|
| Docker Engine (ou Podman avec `docker compose`) | 24 |
| Docker Compose | v2.24 (support de plusieurs `--env-file`) |
| Ports libres sur l'hôte | `8080` (API), `8180` (Keycloak), `5432` (PostgreSQL, lié à `127.0.0.1` uniquement) |

Java et Maven ne sont **pas** nécessaires sur le serveur : l'image de l'API est construite dans Docker.

## 2. Variables d'environnement

| Fichier | Committé | Rôle |
|---|---|---|
| `.env` | oui | Valeurs par défaut de **développement** (aucun secret réel) |
| `.env.<env>.local` (ex. `.env.prod.local`) | **non** (`.gitignore`) | Surcharges et secrets propres à un environnement |
| `.env.prod.local.example` | oui | Modèle à copier pour la production |

| Variable | Description | Défaut (`.env`) |
|---|---|---|
| `POSTGRES_DB` | Nom de la base de l'API | `acc` |
| `POSTGRES_USER` / `POSTGRES_PASSWORD` | Compte PostgreSQL utilisé par l'API et Keycloak | `acc` / `dev-acc-a-changer` |
| `POSTGRES_PORT` | Port PostgreSQL exposé sur `127.0.0.1` | `5432` |
| `KEYCLOAK_DB` | Base de Keycloak (créée au premier démarrage de PostgreSQL) | `keycloak` |
| `DONNEES_DEMO` | Insère le jeu de données de démonstration | `true` |
| `KEYCLOAK_VERSION` | Version de l'image Keycloak | `26.4` |
| `KEYCLOAK_COMMANDE` | `start-dev` (local) ou `start` (production) | `start-dev` |
| `KEYCLOAK_PORT` | Port de Keycloak sur l'hôte | `8180` |
| `KEYCLOAK_URL` | URL **publique** de Keycloak (vue par le navigateur) ; fixe l'émetteur des jetons vérifié par l'API | `http://localhost:8180` |
| `KEYCLOAK_ADMIN` / `KEYCLOAK_ADMIN_MOT_DE_PASSE` | Compte de la console d'administration Keycloak (realm `master`) | `admin` / `dev-keycloak-a-changer` |
| `ADMIN_EMAIL` / `ADMIN_MOT_DE_PASSE` | Administrateur des tournois (rôle `admin`) créé lors de l'import du realm `acc` | `admin@acc.local` / `dev-admin-a-changer` |
| `KEYCLOAK_CLIENT_API_SECRET` | Secret du client confidentiel `acc-api-admin` (compte de service de l'API pour gérer les comptes) ; partagé par Keycloak et l'API | `dev-client-api-a-changer` |
| `FRONT_URL` | URL du front : redirections OIDC autorisées pour le client `acc-front` | `http://localhost:5173` |
| `API_PORT` | Port d'écoute de l'API sur l'hôte | `8080` |
| `CORS_ORIGINES` | Origines du front autorisées (séparées par des virgules) | `http://localhost:5173` |

## 3. Déploiement en développement

```bash
git clone https://github.com/uraraharu/avcc.git
cd avcc
docker compose up -d --build
docker compose ps          # postgres "healthy", keycloak et api "running"
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/tournois
```

Console Keycloak : `http://localhost:8180/admin` (identifiants `KEYCLOAK_ADMIN`), realm **acc**.

## 4. Authentification (Keycloak)

Le realm [`keycloak/realm-acc.json`](keycloak/realm-acc.json) est importé **au premier démarrage uniquement**
(s'il existe déjà, il n'est pas modifié). Il contient :

- le rôle de realm `admin`, requis par l'API pour toute écriture ;
- le client public `acc-front` (flux *Authorization Code* + PKCE S256), avec un mappeur qui ajoute l'audience
  `acc-api` attendue par l'API ;
- l'administrateur initial `ADMIN_EMAIL` / `ADMIN_MOT_DE_PASSE` ;
- le client confidentiel `acc-api-admin` (secret `KEYCLOAK_CLIENT_API_SECRET`), dont le compte de service a les
  rôles `realm-management` `view-users` et `manage-users` : l'API s'en sert pour `/api/utilisateurs`.

L'API contacte Keycloak par le réseau interne Docker (`http://keycloak:8080`, variable `KEYCLOAK_INTERNE_URL`)
pour récupérer ses clés publiques (JWKS) et pour gérer les comptes (API d'administration). Les jetons doivent avoir pour émetteur `KEYCLOAK_URL/realms/acc` : le front doit donc
utiliser exactement `KEYCLOAK_URL`.

Ajouter un administrateur : console Keycloak → realm `acc` → *Users* → *Add user*, puis *Credentials* (mot de passe)
et *Role mapping* → `admin`.

> **Realm déjà importé avant l'ajout de `acc-api-admin`** : l'import ne modifie pas un realm existant. Créer le
> client à la main dans la console (realm `acc` → *Clients* → *Create client* `acc-api-admin`,
> *Client authentication* activé, seul *Service accounts roles* coché), copier son secret (onglet *Credentials*)
> dans `KEYCLOAK_CLIENT_API_SECRET`, puis onglet *Service accounts roles* → *Assign role* → filtrer par client →
> `realm-management` : `view-users` et `manage-users`.

> **Volume PostgreSQL existant** : le script [`postgres/init-keycloak.sh`](postgres/init-keycloak.sh) ne s'exécute
> que sur un volume vide. Sur une installation antérieure à Keycloak, créer la base une fois :
> `docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" "$POSTGRES_DB" -c "CREATE DATABASE keycloak"'`.
> Les anciens comptes de l'API (table `utilisateurs`) sont supprimés par la migration `V3__keycloak.sql` et doivent
> être recréés dans Keycloak.

## 5. Initialisation et remplissage de la base

La base est entièrement gérée par des **migrations Flyway**, exécutées automatiquement par l'API au démarrage,
dans [`api/src/main/resources/db/migration/`](api/src/main/resources/db/migration) :

| Fichier | Contenu |
|---|---|
| `V1__schema.sql` | Tables, clés étrangères (suppressions en cascade), contraintes d'unicité et de validité |
| `V2__sessions.sql` | Tables des sessions HTTP (historique, supprimées par V3) |
| `V3__keycloak.sql` | Suppression des comptes et sessions locaux : l'authentification est déléguée à Keycloak |
| `R__donnees_demo.sql` | Jeu de démonstration : 3 jeux et leurs évènements, 10 joueurs, 2 tournois, 4 équipes, 2 rounds, 3 matchs. Exécuté seulement si `DONNEES_DEMO=true`, idempotent (`ON CONFLICT DO NOTHING`) |

Flyway enregistre les migrations appliquées dans la table `flyway_schema_history` : un redémarrage ne rejoue rien,
et une nouvelle version du schéma s'ajoute dans un nouveau fichier `V4__...sql`. Aucun mot de passe n'est stocké
dans les scripts.

| Besoin | Commande |
|---|---|
| Repartir d'une base vide puis réinitialiser (**supprime toutes les données**) | `docker compose down -v && docker compose up -d` |
| Ouvrir un terminal SQL | `docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" "$POSTGRES_DB"'` |
| Voir les migrations appliquées | `docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" "$POSTGRES_DB" -c "select version, description, success from flyway_schema_history"'` |
| Sauvegarder | `docker compose exec postgres sh -c 'pg_dump -U "$POSTGRES_USER" -Fc "$POSTGRES_DB"' > sauvegarde.dump` |
| Restaurer | `docker compose exec -T postgres sh -c 'pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists' < sauvegarde.dump` |

## 6. Déploiement en production

```bash
cp .env.prod.local.example .env.prod.local
# Renseigner les mots de passe, KEYCLOAK_URL (HTTPS), FRONT_URL, CORS_ORIGINES, l'admin, DONNEES_DEMO=false
docker compose --env-file .env --env-file .env.prod.local up -d --build
```

Recommandations :

- placer l'API et Keycloak derrière un reverse proxy HTTPS (nginx, Traefik…) qui transmet les en-têtes
  `X-Forwarded-*` ; Keycloak tourne alors en mode `start` (`KEYCLOAK_COMMANDE=start`) ;
- après le premier démarrage, changer le mot de passe de l'administrateur initial depuis Keycloak ;
- ne pas exposer publiquement la console d'administration Keycloak (`/admin`) si possible ;
- ne pas ouvrir le port PostgreSQL sur le réseau : il n'est lié qu'à `127.0.0.1`.

## 7. Exploitation

| Action | Commande |
|---|---|
| Logs | `docker compose logs -f api` |
| Santé | `GET /actuator/health` (`/liveness`, `/readiness`) |
| Mise à jour (applique les nouvelles migrations) | `git pull && docker compose up -d --build api` |
| Arrêt | `docker compose down` (les données sont conservées dans le volume `postgres-data`) |

## 8. Intégration continue

Le workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) s'exécute à chaque push / pull request :

1. `mvn verify` : tests d'intégration sur PostgreSQL embarqué (migrations Flyway incluses) et contrôle de couverture
   JaCoCo (≥ 80 %, sinon échec) ;
2. validation de `compose.yaml` puis construction de l'image de l'API.
