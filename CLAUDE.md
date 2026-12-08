# avcc — API Aux Claviers Citoyens

- Build : `cd api && mvn -B package -DskipTests`
- Tests + couverture (≥ 80 %, PostgreSQL embarqué, sans Docker) : `cd api && mvn -B verify`
- Lancer en local : `docker compose up -d --build`
- Organisation : un dossier plat par feature dans `api/src/main/java/fr/acc/api/<feature>/`
  (entité, Repository, Service, Controller, DTO). Pas de dossier contenant un seul fichier.
- Nommage en français : `Tournoi`, `CreerTournoiRequest`, `TournoiResponse`.
- Schéma uniquement via les migrations Flyway (`db/migration/V<n>__*.sql`), jamais via `ddl-auto`.
