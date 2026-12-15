import { api } from './client'
import type {
  CreerJeu, CreerMatch, CreerTournoi, DonneesEquipe, DonneesJoueur,
  Equipe, Jeu, Joueur, Match, Message, Round, Tournoi, TournoiResume, Utilisateur,
} from './types'

export const jeuxApi = {
  lister: () => api.get<Jeu[]>('/api/jeux'),
  obtenir: (id: string) => api.get<Jeu>(`/api/jeux/${id}`),
  creer: (jeu: CreerJeu) => api.post<Jeu>('/api/jeux', jeu),
  modifier: (id: string, jeu: Partial<CreerJeu>) => api.patch<Jeu>(`/api/jeux/${id}`, jeu),
  supprimer: (id: string) => api.delete<Message>(`/api/jeux/${id}`),
}

export const joueursApi = {
  lister: () => api.get<Joueur[]>('/api/joueurs'),
  obtenir: (id: string) => api.get<Joueur>(`/api/joueurs/${id}`),
  creer: (joueur: DonneesJoueur) => api.post<Joueur>('/api/joueurs', joueur),
  modifier: (id: string, joueur: DonneesJoueur) => api.patch<Joueur>(`/api/joueurs/${id}`, joueur),
  supprimer: (id: string) => api.delete<Message>(`/api/joueurs/${id}`),
}

export const tournoisApi = {
  lister: () => api.get<TournoiResume[]>('/api/tournois'),
  obtenir: (id: string) => api.get<Tournoi>(`/api/tournois/${id}`),
  creer: (tournoi: CreerTournoi) => api.post<Tournoi>('/api/tournois', tournoi),
  modifier: (id: string, tournoi: Partial<CreerTournoi>) => api.patch<Tournoi>(`/api/tournois/${id}`, tournoi),
  supprimer: (id: string) => api.delete<Message>(`/api/tournois/${id}`),
}

export const equipesApi = {
  lister: (tournoiId: string) => api.get<Equipe[]>(`/api/tournois/${tournoiId}/equipes`),
  creer: (tournoiId: string, equipe: DonneesEquipe) =>
    api.post<Equipe>(`/api/tournois/${tournoiId}/equipes`, equipe),
  modifier: (tournoiId: string, equipeId: string, equipe: DonneesEquipe) =>
    api.patch<Equipe>(`/api/tournois/${tournoiId}/equipes/${equipeId}`, equipe),
  supprimer: (tournoiId: string, equipeId: string) =>
    api.delete<Message>(`/api/tournois/${tournoiId}/equipes/${equipeId}`),
  ajouterJoueur: (tournoiId: string, equipeId: string, joueurId: string) =>
    api.post<Equipe>(`/api/tournois/${tournoiId}/equipes/${equipeId}/joueurs/${joueurId}`),
  retirerJoueur: (tournoiId: string, equipeId: string, joueurId: string) =>
    api.delete<Equipe>(`/api/tournois/${tournoiId}/equipes/${equipeId}/joueurs/${joueurId}`),
  attribuerEvenement: (tournoiId: string, equipeId: string, evenementId: string) =>
    api.post<Equipe>(`/api/tournois/${tournoiId}/equipes/${equipeId}/evenements/${evenementId}`),
}

export const roundsApi = {
  lister: (tournoiId: string) => api.get<Round[]>(`/api/tournois/${tournoiId}/rounds`),
  creer: (tournoiId: string, numeros: number[]) =>
    api.post<Tournoi>(`/api/tournois/${tournoiId}/rounds`, numeros.map((numero) => ({ numero }))),
  supprimer: (tournoiId: string, roundId: string) =>
    api.delete<Tournoi>(`/api/tournois/${tournoiId}/rounds/${roundId}`),
}

export const matchsApi = {
  lister: (tournoiId: string) => api.get<Match[]>(`/api/tournois/${tournoiId}/matchs`),
  creer: (roundId: string, match: CreerMatch) => api.post<Round>(`/api/rounds/${roundId}/matchs`, match),
  supprimer: (roundId: string, matchId: string) => api.delete<Round>(`/api/rounds/${roundId}/matchs/${matchId}`),
  modifierScore: (tournoiId: string, matchId: string, equipeId: string, score: number) =>
    api.put<Message>(`/api/tournois/${tournoiId}/matchs/${matchId}/scores/${equipeId}`, { score }),
}

export const utilisateursApi = {
  moi: () => api.get<Utilisateur & { roles: string[] }>('/api/auth/moi'),
  obtenir: (id: string) => api.get<Utilisateur>(`/api/utilisateurs/${id}`),
  modifier: (id: string, donnees: { email?: string; nom?: string }) =>
    api.patch<Utilisateur>(`/api/utilisateurs/${id}`, donnees),
  changerMotDePasse: (id: string, motDePasse: string) =>
    api.put<Message>(`/api/utilisateurs/${id}/mot-de-passe`, { motDePasse }),
}
