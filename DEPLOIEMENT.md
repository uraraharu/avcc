# Procédure de déploiement — API Aux Claviers Citoyens

L'application (API Spring Boot) et sa base MongoDB sont déployées avec **Docker Compose** à partir du fichier
[`compose.yaml`](compose.yaml). Tout le paramétrage passe par des **variables d'environnement**.

## 1. Prérequis

| Outil | Version minimale |
|---|---|
| Docker Engine (ou Podman avec `docker compose`) | 24 |
| Docker Compose | v2.24 (support de plusieurs `--env-file`) |
| Ports libres sur l'hôte | `8080` (API), `27017` (MongoDB, lié à `127.0.0.1` uniquement) |

Java et Maven ne sont **pas** nécessaires sur le serveur : l'image de l'API est construite dans Docker.

## 2. Variables d'environnement

| Fichier | Committé | Rôle |
|---|---|---|
| `.env` | oui | Valeurs par défaut de **développement** (aucun secret réel) |
| `.env.<env>.local` (ex. `.env.prod.local`) | **non** (`.gitignore`) | Surcharges et secrets propres à un environnement |
| `.env.prod.local.example` | oui | Modèle à copier pour la production |

| Variable | Description | Défaut (`.env`) |
|---|---|---|
| `MONGO_DATABASE` | Nom de la base | `acc` |
| `MONGO_ROOT_USER` / `MONGO_ROOT_PASSWORD` | Compte root MongoDB (initialisation uniquement) | `root` / `dev-root-a-changer` |
| `MONGO_APP_USER` / `MONGO_APP_PASSWORD` | Compte utilisé par l'API (droits `readWrite` sur la seule base `acc`) | `acc_app` / `dev-app-a-changer` |
| `MONGO_PORT` | Port MongoDB exposé sur `127.0.0.1` | `27017` |
| `MONGO_SEED` | Insère les données de démonstration au premier démarrage | `true` |
| `API_PORT` | Port d'écoute de l'API sur l'hôte | `8080` |
| `ADMIN_EMAIL` / `ADMIN_MOT_DE_PASSE` | Administrateur créé au démarrage s'il n'existe pas | `admin@acc.local` / `dev-admin-a-changer` |
| `INSCRIPTIONS_OUVERTES` | Autorise `POST /api/auth/inscription` | `true` |
| `CORS_ORIGINES` | Origines du front autorisées (séparées par des virgules) | `http://localhost:5173` |
| `SESSION_COOKIE_SECURE` | Cookie de session `Secure` (à activer derrière HTTPS) | `false` |
| `SESSION_TIMEOUT` | Durée d'inactivité avant expiration de la session | `8h` |

## 3. Déploiement en développement

```bash
git clone https://github.com/uraraharu/avcc.git
cd avcc
docker compose up -d --build
docker compose ps          # mongo et api doivent être "healthy"
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/tournois
```

Au **premier démarrage** (volume `mongo-data` vide), MongoDB exécute automatiquement les scripts de
[`mongo/init/`](mongo/init) :

1. `01-utilisateur-applicatif.js` crée l'utilisateur applicatif `MONGO_APP_USER` (privilèges restreints) ;
2. `02-donnees-demo.js` insère le jeu de données de démonstration (3 jeux, 10 joueurs, 2 tournois,
   4 équipes, 2 rounds, 3 matchs) si `MONGO_SEED=true`.

Au démarrage, l'API crée les index MongoDB et l'administrateur `ADMIN_EMAIL`.

## 4. Déploiement en production

```bash
cp .env.prod.local.example .env.prod.local
# Renseigner des mots de passe forts, l'admin, CORS_ORIGINES, SESSION_COOKIE_SECURE=true, MONGO_SEED=false
docker compose --env-file .env --env-file .env.prod.local up -d --build
```

Recommandations :

- placer l'API derrière un reverse proxy HTTPS (nginx, Traefik…) et mettre `SESSION_COOKIE_SECURE=true` ;
- laisser `INSCRIPTIONS_OUVERTES=false` : seuls des administrateurs existants peuvent alors agir, le premier étant
  créé via `ADMIN_EMAIL` / `ADMIN_MOT_DE_PASSE` ;
- ne pas ouvrir le port MongoDB sur le réseau : il n'est lié qu'à `127.0.0.1`.

## 5. Initialisation / remplissage de la base

| Besoin | Commande |
|---|---|
| Rejouer les données de démonstration (idempotent, upsert par `_id`) | `docker compose exec mongo sh -c 'mongosh -u "$MONGO_INITDB_ROOT_USERNAME" -p "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin "$MONGO_INITDB_DATABASE" /docker-entrypoint-initdb.d/02-donnees-demo.js'` |
| Repartir d'une base vide (**supprime toutes les données**) | `docker compose down -v && docker compose up -d` |
| Sauvegarder | `docker compose exec mongo sh -c 'mongodump -u "$MONGO_INITDB_ROOT_USERNAME" -p "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin --db "$MONGO_INITDB_DATABASE" --archive' > sauvegarde.archive` |
| Restaurer | `docker compose exec -T mongo sh -c 'mongorestore -u "$MONGO_INITDB_ROOT_USERNAME" -p "$MONGO_INITDB_ROOT_PASSWORD" --authenticationDatabase admin --drop --archive' < sauvegarde.archive` |

> Les scripts de `mongo/init/` ne sont exécutés automatiquement **que si le volume est vide**. Après un changement
> de `MONGO_APP_PASSWORD`, il faut donc soit recréer le volume, soit modifier l'utilisateur dans `mongosh`.

## 6. Exploitation

| Action | Commande |
|---|---|
| Logs | `docker compose logs -f api` |
| Santé | `GET /actuator/health` (`/liveness`, `/readiness`) |
| Mise à jour | `git pull && docker compose up -d --build api` |
| Arrêt | `docker compose down` (les données sont conservées dans le volume `mongo-data`) |

## 7. Intégration continue

Le workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) s'exécute à chaque push / pull request :

1. `mvn verify` : tests d'intégration sur MongoDB embarqué et contrôle de couverture JaCoCo (≥ 80 %, sinon échec) ;
2. validation de `compose.yaml` puis construction de l'image de l'API.
