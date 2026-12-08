// Jeu de données de démonstration (jeux, joueurs, un tournoi avec équipes, rounds et matchs).
// - Exécuté automatiquement au premier démarrage si MONGO_SEED=true.
// - Idempotent (upsert par _id) : peut être rejoué à la main, voir DEPLOIEMENT.md.
// Les administrateurs ne sont pas insérés ici : ils sont créés par l'API (ADMIN_EMAIL / ADMIN_MOT_DE_PASSE).

if (process.env.MONGO_SEED === "false") {
  print("MONGO_SEED=false : aucune donnée de démonstration insérée");
  quit(0);
}

const cible = db.getSiblingDB(process.env.MONGO_INITDB_DATABASE || db.getName());

function upsert(collection, documents) {
  documents.forEach((doc) => cible[collection].replaceOne({ _id: doc._id }, doc, { upsert: true }));
  print(`${collection} : ${documents.length} document(s)`);
}

const date = (jj, mm, aaaa) => new Date(Date.UTC(aaaa, mm - 1, jj));

// --- Jeux et leurs évènements rapportant des points -------------------------------------------
const LOL = "9f1c2a10-0000-4000-8000-000000000001";
const RL = "9f1c2a10-0000-4000-8000-000000000002";
const FNT = "9f1c2a10-0000-4000-8000-000000000003";

upsert("jeux", [
  {
    _id: LOL, titre: "League of Legends", imageUrl: "https://acc.local/img/lol.png",
    evenements: [
      { id: "e0000000-0000-4000-8000-000000000101", libelle: "Match gagné", points: 3 },
      { id: "e0000000-0000-4000-8000-000000000102", libelle: "Match nul", points: 1 },
      { id: "e0000000-0000-4000-8000-000000000103", libelle: "Match perdu", points: 0 },
      { id: "e0000000-0000-4000-8000-000000000104", libelle: "Pentakill", points: 1 },
    ],
  },
  {
    _id: RL, titre: "Rocket League", imageUrl: "https://acc.local/img/rl.png",
    evenements: [
      { id: "e0000000-0000-4000-8000-000000000201", libelle: "Match gagné", points: 3 },
      { id: "e0000000-0000-4000-8000-000000000202", libelle: "Match perdu", points: 0 },
    ],
  },
  {
    _id: FNT, titre: "Fortnite", imageUrl: "https://acc.local/img/fortnite.png",
    evenements: [
      { id: "e0000000-0000-4000-8000-000000000301", libelle: "Top 1", points: 5 },
      { id: "e0000000-0000-4000-8000-000000000302", libelle: "Élimination", points: 1 },
    ],
  },
]);

// --- Joueurs ------------------------------------------------------------------------------------
const tagnames = ["ShadowStriker", "EpicSniper", "DragonSlayer", "MysticWarrior", "GalaxyGuardian",
  "VortexRider", "PhantomKnight", "TitanCrusher", "NinjaAssassin", "ThunderFist"];
const joueurs = tagnames.map((tagname, i) => ({
  _id: `a0000000-0000-4000-8000-${String(i + 1).padStart(12, "0")}`,
  tagname,
  avatarUrl: `https://acc.local/avatars/${tagname.toLowerCase()}.png`,
}));
upsert("joueurs", joueurs);

// --- Tournoi League of Legends : 4 équipes, 2 rounds ----------------------------------------
const TOURNOI = "b0000000-0000-4000-8000-000000000001";
upsert("tournois", [{
  _id: TOURNOI, nom: "Tournoi Bordeaux LOL", actif: true,
  dateDebut: date(7, 4, 2026), dateFin: date(7, 4, 2026), jeuId: LOL, nombreEquipes: 4,
}, {
  _id: "b0000000-0000-4000-8000-000000000002", nom: "Tournoi Rochefort RL", actif: false,
  dateDebut: date(8, 7, 2025), dateFin: date(27, 8, 2025), jeuId: RL, nombreEquipes: 8,
}]);

const EQ = ["c0000000-0000-4000-8000-000000000001", "c0000000-0000-4000-8000-000000000002",
  "c0000000-0000-4000-8000-000000000003", "c0000000-0000-4000-8000-000000000004"];
const ids = joueurs.map((j) => j._id);
upsert("equipes", [
  { _id: EQ[0], tournoiId: TOURNOI, nom: "Nova Dragons", imageUrl: "https://acc.local/img/nova.png", points: 6, joueurIds: ids.slice(0, 2) },
  { _id: EQ[1], tournoiId: TOURNOI, nom: "Nebula Strikers", imageUrl: "https://acc.local/img/nebula.png", points: 0, joueurIds: ids.slice(2, 4) },
  { _id: EQ[2], tournoiId: TOURNOI, nom: "SAMERS E-SPORT", imageUrl: "https://acc.local/img/samers.png", points: 3, joueurIds: ids.slice(4, 6) },
  { _id: EQ[3], tournoiId: TOURNOI, nom: "MGT E-SPORT", imageUrl: "https://acc.local/img/mgt.png", points: 0, joueurIds: ids.slice(6, 8) },
]);

const R1 = "d0000000-0000-4000-8000-000000000001";
const R2 = "d0000000-0000-4000-8000-000000000002";
upsert("rounds", [
  { _id: R1, tournoiId: TOURNOI, numero: 1 },
  { _id: R2, tournoiId: TOURNOI, numero: 2 },
]);

upsert("matchs", [
  { _id: "f0000000-0000-4000-8000-000000000001", tournoiId: TOURNOI, roundId: R1, numero: 1,
    scores: [{ equipeId: EQ[0], score: 3 }, { equipeId: EQ[1], score: 0 }] },
  { _id: "f0000000-0000-4000-8000-000000000002", tournoiId: TOURNOI, roundId: R1, numero: 2,
    scores: [{ equipeId: EQ[2], score: 3 }, { equipeId: EQ[3], score: 2 }] },
  { _id: "f0000000-0000-4000-8000-000000000003", tournoiId: TOURNOI, roundId: R2, numero: 1,
    scores: [{ equipeId: EQ[0], score: 0 }, { equipeId: EQ[2], score: 0 }] },
]);
