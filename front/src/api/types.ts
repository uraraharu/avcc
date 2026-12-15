// Identifiants = UUID, dates = "JJ/MM/AAAA".
// Un champ marqué "?" peut être absent : l'API n'envoie pas les valeurs nulles.

export interface Evenement {
  id?: string
  libelle: string
  points: number
}

export interface Jeu {
  id: string
  titre: string
  imageUrl?: string
  evenements: Evenement[]
}

export interface TournoiResume {
  id: string
  nom: string
  jeu: Jeu
  actif: boolean
  dateDebut?: string
  dateFin?: string
}

export interface Round {
  id: string
  tournoiId: string
  numero: number
  nom: string
  matchIds: string[]
}

export interface Tournoi extends TournoiResume {
  nombreEquipes: number
  rounds: Round[]
}

export interface Membre {
  id: string
  tagname: string
  avatarUrl?: string
}

export interface Equipe {
  id: string
  tournoiId: string
  nom: string
  imageUrl?: string
  points: number
  joueurs: Membre[]
}

export interface Joueur extends Membre {
  equipeIds: string[]
}

export interface ScoreEquipe {
  equipeId: string
  score: number
}

export interface Match {
  id: string
  tournoiId: string
  roundId: string
  numero: number
  scores: ScoreEquipe[]
}

export interface Utilisateur {
  id: string
  email?: string
  nom?: string
}

export interface Message {
  message: string
}

// Corps des requêtes d'écriture

export interface CreerJeu {
  titre: string
  imageUrl?: string
  evenements?: Evenement[]
}

export interface CreerTournoi {
  nom: string
  jeuId: string
  nombreEquipes: number
  dateDebut?: string
  dateFin?: string
  actif?: boolean
}

export interface DonneesJoueur {
  tagname?: string
  avatarUrl?: string
}

export interface DonneesEquipe {
  nom?: string
  imageUrl?: string
}

export interface CreerMatch {
  id?: string
  numero: number
  equipeIds: string[]
}
