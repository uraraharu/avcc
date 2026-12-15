import Keycloak from 'keycloak-js'
import { definirFournisseurJeton } from '../api/client'
import { config } from '../config'

export const keycloak = new Keycloak({
  url: config.keycloakUrl,
  realm: config.keycloakRealm,
  clientId: config.keycloakClientId,
})

let initialisation: Promise<boolean> | undefined

/**
 * Initialise Keycloak une seule fois : en développement, React (StrictMode) exécute les effets deux fois,
 * et keycloak-js refuse une deuxième initialisation.
 * `check-sso` : si l'utilisateur a déjà une session Keycloak, il est reconnu sans écran de connexion.
 */
export function initialiserKeycloak(): Promise<boolean> {
  initialisation ??= keycloak.init({
    onLoad: 'check-sso',
    pkceMethod: 'S256',
    silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
  })
  return initialisation
}

// Chaque requête vers l'API reçoit un jeton valide au moins 30 secondes (renouvelé si besoin).
definirFournisseurJeton(async () => {
  if (!keycloak.authenticated) return undefined
  try {
    await keycloak.updateToken(30)
    return keycloak.token
  } catch {
    keycloak.clearToken() // session Keycloak expirée : l'utilisateur devra se reconnecter
    return undefined
  }
})
