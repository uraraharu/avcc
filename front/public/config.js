// Configuration du front en développement (npm run dev).
// Dans le conteneur Docker, ce fichier est réécrit au démarrage à partir des variables d'environnement.
window.__CONFIG__ = {
  apiUrl: 'http://localhost:8080',
  keycloakUrl: 'http://localhost:8180',
  keycloakRealm: 'acc',
  keycloakClientId: 'acc-front',
}
