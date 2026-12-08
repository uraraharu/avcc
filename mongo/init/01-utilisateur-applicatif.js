// Exécuté automatiquement par l'image mongo au premier démarrage (volume vide),
// sur la base MONGO_INITDB_DATABASE, avec les droits root.
// Crée l'utilisateur applicatif à privilèges restreints (lecture/écriture sur la seule base de l'API).

const base = process.env.MONGO_INITDB_DATABASE;
const utilisateur = process.env.MONGO_APP_USER;
const motDePasse = process.env.MONGO_APP_PASSWORD;

if (!utilisateur || !motDePasse) {
  throw new Error("MONGO_APP_USER et MONGO_APP_PASSWORD doivent être définis");
}

const cible = db.getSiblingDB(base);
if (cible.getUser(utilisateur) === null) {
  cible.createUser({ user: utilisateur, pwd: motDePasse, roles: [{ role: "readWrite", db: base }] });
  print(`Utilisateur applicatif '${utilisateur}' créé sur la base '${base}'`);
} else {
  print(`Utilisateur applicatif '${utilisateur}' déjà présent`);
}
