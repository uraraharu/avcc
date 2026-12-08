-- Authentification déléguée à Keycloak (OpenID Connect) : l'API ne stocke plus ni comptes ni sessions.
DROP TABLE IF EXISTS spring_session_attributes;
DROP TABLE IF EXISTS spring_session;
DROP TABLE IF EXISTS utilisateurs;
