import { config } from '../config'

/** Erreur renvoyée par l'API : { status, message, champs? } (status 0 = API injoignable). */
export class ErreurApi extends Error {
  readonly status: number
  readonly champs?: Record<string, string>

  constructor(status: number, message: string, champs?: Record<string, string>) {
    super(message)
    this.status = status
    this.champs = champs
  }
}

type FournisseurJeton = () => Promise<string | undefined>

let fournirJeton: FournisseurJeton = async () => undefined

/** Branché par le module d'authentification (fiche 03) : jeton ajouté à chaque requête. */
export function definirFournisseurJeton(fournisseur: FournisseurJeton): void {
  fournirJeton = fournisseur
}

function lireJson(texte: string): unknown {
  try {
    return texte ? JSON.parse(texte) : undefined
  } catch {
    return undefined
  }
}

async function requete<T>(methode: string, chemin: string, corps?: unknown): Promise<T> {
  const entetes: Record<string, string> = {}
  const jeton = await fournirJeton()
  if (jeton) entetes.Authorization = `Bearer ${jeton}`
  if (corps !== undefined) entetes['Content-Type'] = 'application/json'

  let reponse: Response
  try {
    reponse = await fetch(config.apiUrl + chemin, {
      method: methode,
      headers: entetes,
      body: corps === undefined ? undefined : JSON.stringify(corps),
    })
  } catch {
    throw new ErreurApi(0, "Impossible de joindre l'API")
  }

  const donnees = lireJson(await reponse.text()) as
    | { message?: string; champs?: Record<string, string> }
    | undefined
  if (!reponse.ok) {
    throw new ErreurApi(reponse.status, donnees?.message ?? `Erreur ${reponse.status}`, donnees?.champs)
  }
  return donnees as T
}

export const api = {
  get: <T>(chemin: string) => requete<T>('GET', chemin),
  post: <T>(chemin: string, corps?: unknown) => requete<T>('POST', chemin, corps),
  put: <T>(chemin: string, corps?: unknown) => requete<T>('PUT', chemin, corps),
  patch: <T>(chemin: string, corps?: unknown) => requete<T>('PATCH', chemin, corps),
  delete: <T>(chemin: string) => requete<T>('DELETE', chemin),
}
