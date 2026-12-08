# Procédure de déploiement — API Aux Claviers Citoyens

L'application (API Spring Boot) et sa base **PostgreSQL** sont déployées avec **Docker Compose** à partir du fichier
[`compose.yaml`](compose.yaml). Tout le paramétrage passe par des **variables d'environnement**.

## 1. Prérequis

| Outil | Version minimale |
|---|---|
| Docker Engine (ou Podman avec `docker compose`) | 24 |
| Docker Compose | v2.24 (support de plusieurs `--env-file`) |
| Ports libres sur l'hôte | `8080` (API), `5432` (PostgreSQL, lié à `127.0.0.1` uniquement) |

Java et Maven ne sont **pas** nécessaires sur le serveur : l'image de l'API est construite dans Docker.

## 2. Variables d'environnement

| Fichier | Committé | Rôle |
|---|---|---|
| `.env` | oui | Valeurs par défaut de **développement** (aucun secret réel) |
| `.env.<env>.local` (ex. `.env.prod.local`) | **non** (`.gitignore`) | Surcharges et secrets propres à un environnement |
| `.env.prod.local.example` | oui | Modèle à copier pour la production |

| Variable | Description | Défaut (`.env`) |
|---|---|---|
| `POSTGRES_DB` | Nom de la base | `acc` |
| `POSTGRES_USER` / `POSTGRES_PASSWORD` | Compte PostgreSQL utilisé par l'API (propriétaire de la base) | `acc` / `dev-acc-a-changer` |
| `POSTGRES_PORT` | Port PostgreSQL exposé sur `127.0.0.1` | `5432` |
| `DONNEES_DEMO` | Insère le jeu de données de démonstration | `true` |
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
docker compose ps          # postgres doit être "healthy", api "running"
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/tournois
```

## 4. Initialisation et remplissage de la base

La base est entièrement gérée par des **migrations Flyway**, exécutées automatiquement par l'API au démarrage,
dans [`api/src/main/resources/db/migration/`](api/src/main/resources/db/migration) :

| Fichier | Contenu |
|---|---|
| `V1__schema.sql` | Tables, clés étrangères (suppressions en cascade), contraintes d'unicité et de validité |
| `V2__sessions.sql` | Tables des sessions HTTP (Spring Session JDBC) |
| `R__donnees_demo.sql` | Jeu de démonstration : 3 jeux et leurs évènements, 10 joueurs, 2 tournois, 4 équipes, 2 rounds, 3 matchs. Exécuté seulement si `DONNEES_DEMO=true`, idempotent (`ON CONFLICT DO NOTHING`) |

Flyway enregistre les migrations appliquées dans la table `flyway_schema_history` : un redémarrage ne rejoue rien,
et une nouvelle version du schéma s'ajoute dans un nouveau fichier `V3__...sql`. L'administrateur initial est créé
par l'API à partir de `ADMIN_EMAIL` / `ADMIN_MOT_DE_PASSE` : aucun mot de passe n'est stocké dans les scripts.

| Besoin | Commande |
|---|---|
| Repartir d'une base vide puis réinitialiser (**supprime toutes les données**) | `docker compose down -v && docker compose up -d` |
| Ouvrir un terminal SQL | `docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" "$POSTGRES_DB"'` |
| Voir les migrations appliquées | `docker compose exec postgres sh -c 'psql -U "$POSTGRES_USER" "$POSTGRES_DB" -c "select version, description, success from flyway_schema_history"'` |
| Sauvegarder | `docker compose exec postgres sh -c 'pg_dump -U "$POSTGRES_USER" -Fc "$POSTGRES_DB"' > sauvegarde.dump` |
| Restaurer | `docker compose exec -T postgres sh -c 'pg_restore -U "$POSTGRES_USER" -d "$POSTGRES_DB" --clean --if-exists' < sauvegarde.dump` |

## 5. Déploiement en production

```bash
cp .env.prod.local.example .env.prod.local
# Renseigner un mot de passe fort, l'admin, CORS_ORIGINES, SESSION_COOKIE_SECURE=true, DONNEES_DEMO=false
docker compose --env-file .env --env-file .env.prod.local up -d --build
```

Recommandations :

- placer l'API derrière un reverse proxy HTTPS (nginx, Traefik…) et mettre `SESSION_COOKIE_SECURE=true` ;
- laisser `INSCRIPTIONS_OUVERTES=false` : seuls des administrateurs existants peuvent alors agir, le premier étant
  créé via `ADMIN_EMAIL` / `ADMIN_MOT_DE_PASSE` ;
- ne pas ouvrir le port PostgreSQL sur le réseau : il n'est lié qu'à `127.0.0.1`.

## 6. Exploitation

| Action | Commande |
|---|---|
| Logs | `docker compose logs -f api` |
| Santé | `GET /actuator/health` (`/liveness`, `/readiness`) |
| Mise à jour (applique les nouvelles migrations) | `git pull && docker compose up -d --build api` |
| Arrêt | `docker compose down` (les données sont conservées dans le volume `postgres-data`) |

## 7. Intégration continue

Le workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) s'exécute à chaque push / pull request :

1. `mvn verify` : tests d'intégration sur PostgreSQL embarqué (migrations Flyway incluses) et contrôle de couverture
   JaCoCo (≥ 80 %, sinon échec) ;
2. validation de `compose.yaml` puis construction de l'image de l'API.
