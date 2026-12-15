import { createContext, useContext } from 'react'

export interface UtilisateurConnecte {
  id: string
  email?: string
  nom?: string
  roles: string[]
}

export interface EtatAuth {
  /** false tant que Keycloak n'a pas répondu */
  pret: boolean
  /** Keycloak injoignable : le site reste consultable, sans connexion */
  erreur?: string
  utilisateur?: UtilisateurConnecte
  estAdmin: boolean
  connecter: () => void
  deconnecter: () => void
}

export const AuthContext = createContext<EtatAuth | undefined>(undefined)

export function useAuth(): EtatAuth {
  const etat = useContext(AuthContext)
  if (!etat) throw new Error('useAuth doit être utilisé dans <AuthProvider>')
  return etat
}
