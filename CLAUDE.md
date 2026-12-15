# avcc — API Aux Claviers Citoyens

- Build : `cd api && mvn -B package -DskipTests`
- Tests + couverture (≥ 80 %, PostgreSQL embarqué, sans Docker) : `cd api && mvn -B verify`
- Lancer en local : `docker compose up -d --build`
- Organisation : un dossier plat par feature dans `api/src/main/java/fr/acc/api/<feature>/`
  (entité, Repository, Service, Controller, DTO). Pas de dossier contenant un seul fichier.
- Nommage en français : `Tournoi`, `CreerTournoiRequest`, `TournoiResponse`.
- Schéma uniquement via les migrations Flyway (`db/migration/V<n>__*.sql`), jamais via `ddl-auto`.

## Standards de code (qualité)

Java 21 / Spring Boot 3. Avant de livrer, `mvn -B verify` doit passer (tests + JaCoCo ≥ 80 % des lignes, contrôlé aussi en CI).

### Structure et taille
- Classes courtes et ciblées (aujourd'hui ≤ ~110 lignes) ; méthodes < 50 lignes, imbrication ≤ 3 niveaux (retours anticipés).
- Pas de code mort, pas de `System.out` / `printStackTrace` ; journaliser via SLF4J (`private static final Logger LOG`).
- Constantes nommées pour les valeurs significatives (`FORMAT_DATE`, `ROLE_ADMIN`), pas de nombres ou chaînes magiques.
- Javadoc courte en français sur les classes et sur les méthodes dont le *pourquoi* n'est pas évident ; pas de commentaire qui paraphrase le code.

### Couches
- **Controller** : routage et `@Valid` uniquement, aucune logique métier. `@ResponseStatus(CREATED)` pour les POST de création ; une suppression renvoie un `MessageResponse`.
- **Service** : `@Service @Transactional` sur la classe, `@Transactional(readOnly = true)` sur les lectures. Porte les règles métier et la méthode `trouver(UUID)` qui lève `RessourceIntrouvableException`.
- **Repository** : `JpaRepository<Entité, UUID>` ; requêtes dérivées ou `@Query` JPQL. Utiliser `join fetch` pour éviter le N+1 sur les listes.
- Injection **par constructeur uniquement** avec champs `private final` (pas de `@Autowired` sur un champ, hors tests). Pas de Lombok.

### Entités et DTO
- Entités JPA : identifiant `UUID` généré par l'application, constructeur `protected` sans argument (« Requis par JPA »), pas de setters ; les changements passent par des méthodes métier nommées (`modifier(...)`). Associations en `FetchType.LAZY`.
- DTO = `record` : `CreerXRequest` / `ModifierXRequest` (champs nullables en PATCH = « inchangé »), `XResponse` avec une fabrique statique `de(entité)`. Ne jamais exposer une entité dans l'API.
- Immuabilité : copier les collections reçues (`List.copyOf`, `Map.copyOf`) dans les constructeurs compacts ; préférer `stream().toList()`.
- Validation à la frontière avec Jakarta Validation (`@NotBlank`, `@Size`, `@NotNull`, `@Min`…) ; règles croisées (dates, cohérence) dans le service via `RequeteInvalideException`. Normaliser les saisies (`trim()`).
- Dates exposées au format `dd/MM/yyyy` (`TournoiResponse.FORMAT_DATE`).

### Erreurs
- Lever les exceptions métier de `common/` : `RessourceIntrouvableException` (404), `RequeteInvalideException` (400), `ConflitException` (409), `ServiceExterneIndisponibleException` (502).
- Toute erreur est traduite par `GestionExceptionHandler` au format `ApiError` ; messages en français, destinés à l'utilisateur, **sans détail interne** (pas de trace, SQL ni message d'exception technique). Ne jamais avaler une exception.

### Sécurité
- Aucun secret en dur : configuration par variables d'environnement (`${VAR:defaut}` dans `application.yml`, `.env` versionné ne contient que des valeurs de dev ; les vrais secrets vont dans `.env.*.local`, ignoré par git, voir `.env.prod.local.example`).
- Lecture `GET /api/**` publique, écritures réservées au rôle `admin` (voir `SecurityConfig`) ; contrôle propriétaire/admin dans le service pour `/api/utilisateurs`.
- JPQL paramétré uniquement, jamais de concaténation de saisie utilisateur dans une requête.

### Base de données
- `ddl-auto: validate` et `open-in-view: false` ne doivent pas changer. Une migration Flyway publiée n'est jamais modifiée : on ajoute un nouveau `V<n+1>__*.sql`. Les cascades de suppression sont portées par les clés étrangères (`ON DELETE CASCADE`).

### Tests
- Tests d'intégration par feature (`<Feature>IntegrationTest extends IntegrationTestBase`) : contexte complet, PostgreSQL embarqué (Zonky), JWT simulé, Keycloak simulé par WireMock. Pas de Docker requis.
- `@DisplayName` en français décrivant le comportement ; couvrir le cas nominal **et** les erreurs (400 validation, 404 identifiant inconnu `INCONNU`, 409, 401/403).
- Toute nouvelle fonctionnalité ou correction de bug arrive avec son test ; la base est vidée avant chaque test (`TRUNCATE ... CASCADE`).
