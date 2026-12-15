# Plan du projet — Aux Claviers Citoyens

État au 15/12/2026, établi à partir du cahier des charges (`cdc.pdf`) et du code du dépôt.
Échéance finale : tournoi de Bordeaux le 7 avril 2027 ; la soutenance devant le CND a lieu avant (date à confirmer).

## 1. Où en est le projet

| Exigence du cahier des charges | État | Où |
|---|---|---|
| Données métier : tournoi, jeu, évènement, équipe, joueur, round, match, score | ✅ Fait | `V1__schema.sql`, un dossier par feature |
| Contrat d'API : tournois, équipes, joueurs, jeux, rounds, matchs, scores | ✅ Fait | voir README |
| Points de classement par évènement de jeu | ✅ Fait | `POST /equipes/{id}/evenements/{evenementId}` |
| Lecture libre, écriture réservée aux admins | ✅ Fait (Keycloak, rôle `admin`) | `SecurityConfig` |
| Authentification : connexion, inscription, utilisateur courant | ⚠️ Partiel | seul `GET /api/auth/moi` existe ; connexion via Keycloak (OIDC) |
| Gestion des utilisateurs : lire par id, modifier, changer le mot de passe (8 à 48 caractères) | ✅ Fait (via l'API d'administration Keycloak) | `utilisateur/` |
| Docker Compose, `.env` committé, `.env.*.local` ignorés | ✅ Fait | `compose.yaml`, `.env` |
| Migrations + procédure de remplissage de la base | ✅ Fait | Flyway, `R__donnees_demo.sql`, `DEPLOIEMENT.md` §5 |
| Intégration continue | ✅ Fait | `.github/workflows/ci.yml` (tests + couverture ≥ 80 %, build Docker) |
| Documentation du déploiement (Markdown) | ✅ Fait | `DEPLOIEMENT.md` |
| Bonus : front-end | ❌ À faire | — |

**Écart à justifier devant le jury** : le cahier des charges demande une table d'utilisateurs (id, mail, mot de passe)
et un cookie de session. Le projet délègue ces fonctions à Keycloak (V3 a supprimé `utilisateurs` et les sessions).
C'est plus sûr (aucun mot de passe stocké par l'API, standard OIDC), mais il faut soit couvrir le contrat d'API par-dessus
Keycloak (phase 1), soit l'expliquer clairement dans la documentation et à l'oral.

## 2. Phases

### Phase 1 — Terminer l'API (priorité, avant la soutenance)

1. ✅ **Gestion des utilisateurs via Keycloak** (dossier `utilisateur/`) — reste à vérifier l'import du realm sur un Keycloak réel
   - Client confidentiel `acc-api-admin` avec compte de service (rôles `view-users`, `manage-users`) dans `realm-acc.json`.
   - `GET /api/utilisateurs/{id}` → `{ id, email, nom }`
   - `PATCH /api/utilisateurs/{id}` → `{ email?, nom? }` ; l'utilisateur lui-même ou un admin.
   - `PUT /api/utilisateurs/{id}/mot-de-passe` → `{ motDePasse }` (8 à 48 caractères) → message de succès.
   - Appels à l'API d'administration Keycloak (`RestClient`), secret du client dans `.env` / `.env.*.local`.
   - Tests d'intégration avec Keycloak simulé (WireMock) pour garder `mvn verify` sans Docker.
2. **Inscription / connexion** : décider entre
   - (a) garder la connexion OIDC côté front et activer l'inscription Keycloak (`registrationAllowed`) ;
   - (b) ajouter `POST /api/auth/inscription` qui crée l'utilisateur dans Keycloak (sans rôle `admin`).
   Recommandation : (a), et documenter la correspondance « fonction du cahier des charges → mécanisme Keycloak ».
3. **Classement** : `GET /api/tournois/{id}/classement` (équipes triées par points, puis par score cumulé)
   pour « afficher les résultats » sans calcul côté front.
4. **Documentation de l'API** : springdoc-openapi (`/swagger-ui.html`) et mise à jour du README.
5. **Revue de cohérence** avec le cahier des charges : codes HTTP (201, 401, 404…), format des dates `DD/MM/YYYY`,
   noms des champs des réponses.

Fin de phase : `mvn verify` vert, couverture ≥ 80 %, `docker compose up -d --build` fonctionne de zéro.

### Phase 2 — Front-end (bonus)

Stack : React + Vite + Tailwind (port 5173 déjà prévu dans `FRONT_URL` et `CORS_ORIGINES`), `keycloak-js` pour la connexion.

1. Squelette `front/` : routage, mise en page, client HTTP qui ajoute le jeton, Dockerfile (build + Nginx), service dans `compose.yaml`.
2. Pages publiques : liste des tournois, détail d'un tournoi (équipes, rounds, matchs, scores, classement), jeux, joueurs.
3. Espace admin (rôle `admin`) : formulaires de création, modification et suppression pour chaque ressource,
   saisie des scores et des évènements pendant un match.
4. Guide pas à pas de construction du front (`front/GUIDE.md`), pour l'équipe.
5. CI : job `front` (lint, tests, build) dans `ci.yml`.

S'appuyer sur les maquettes en annexe du cahier des charges.

### Phase 3 — Déploiement avec l'équipe SISR

Architecture prévue : pare-feu Stormshield, Nginx en DMZ publique (VLAN 1), web (VLAN 2), API (VLAN 3),
base de données (VLAN 4), Coolify (VLAN 5), trois VPN (197 dev SLAM, 198 dev SISR, 199 admin tournoi).

1. Fournir aux SISR : liste des ports, flux entre services, variables d'environnement (`DEPLOIEMENT.md`).
2. Production : Keycloak en mode `start` derrière Nginx en HTTPS, `DONNEES_DEMO=false`, secrets dans `.env.prod.local`.
3. Si les services sont séparés par VLAN : vérifier que `compose.yaml` peut tourner par morceaux (ou via Coolify),
   et que `KEYCLOAK_JWK_SET_URI` / `DATABASE_URL` pointent vers les bonnes adresses.
4. Sauvegarde et restauration de PostgreSQL (`pg_dump`), documentées.
5. Répétition générale : installation de zéro sur l'infra cible, tournoi fictif complet.

### Phase 4 — Après le développement (si le temps le permet)

- **Temps réel** : diffusion des scores (SSE ou WebSocket) pour le front, les objets connectés (BTS CIEL) et un overlay OBS.
- **Données en jeu** : récupération automatique de scores depuis les jeux, quand une API existe.

## 3. Calendrier indicatif

| Période | Objectif |
|---|---|
| Mi-décembre → début janvier | Phase 1 terminée |
| Janvier → février | Phase 2 (front) ; points d'étape avec les SISR |
| Mars | Phase 3 : déploiement sur l'infra cible, répétition générale, gel des fonctionnalités |
| 7 avril 2027 | Tournoi de Bordeaux |

À ajuster dès que la date de soutenance devant le CND est connue : la phase 1 doit être terminée avant.

## 4. Livrables (section 6 du cahier des charges)

- [x] Code complet de l'API
- [ ] Code du front (bonus)
- [x] `compose.yaml`
- [x] Migrations Flyway et données de démonstration
- [x] Procédure d'initialisation et de remplissage de la base
- [x] `.env` committé
- [x] Script de CI
- [x] `DEPLOIEMENT.md` (à compléter avec le front et la gestion des utilisateurs)
