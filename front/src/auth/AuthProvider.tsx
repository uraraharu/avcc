import { useEffect, useState, type ReactNode } from 'react'
import { AuthContext, type EtatAuth, type UtilisateurConnecte } from './AuthContext'
import { initialiserKeycloak, keycloak } from './keycloak'

function lireUtilisateur(): UtilisateurConnecte | undefined {
  const jeton = keycloak.tokenParsed
  if (!keycloak.authenticated || !jeton?.sub) return undefined
  return {
    id: jeton.sub,
    email: jeton.email,
    nom: jeton.name ?? jeton.preferred_username,
    roles: jeton.realm_access?.roles ?? [],
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [pret, setPret] = useState(false)
  const [erreur, setErreur] = useState<string>()
  const [utilisateur, setUtilisateur] = useState<UtilisateurConnecte>()

  useEffect(() => {
    keycloak.onAuthLogout = () => setUtilisateur(undefined)
    initialiserKeycloak()
      .then(() => setUtilisateur(lireUtilisateur()))
      .catch(() => setErreur("Serveur d'authentification injoignable"))
      .finally(() => setPret(true))
  }, [])

  const etat: EtatAuth = {
    pret,
    erreur,
    utilisateur,
    estAdmin: utilisateur?.roles.includes('admin') ?? false,
    connecter: () => void keycloak.login(),
    deconnecter: () => void keycloak.logout({ redirectUri: window.location.origin }),
  }
  return <AuthContext.Provider value={etat}>{children}</AuthContext.Provider>
}
