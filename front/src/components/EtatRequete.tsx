import type { ReactNode } from 'react'
import type { EtatChargement } from '../api/useApi'

export function MessageErreur({ message }: { message: string }) {
  return (
    <p role="alert" className="rounded border border-danger/50 bg-danger/10 px-4 py-3 text-danger">
      {message}
    </p>
  )
}

export function Chargement() {
  return <p className="text-slate-400">Chargement…</p>
}

/**
 * Affiche le chargement ou l'erreur d'une requête, sinon le contenu.
 * Usage : <EtatRequete etat={useApi(...)}>{(donnees) => ...}</EtatRequete>
 */
export function EtatRequete<T>({ etat, children }: { etat: EtatChargement<T>; children: (donnees: T) => ReactNode }) {
  if (etat.erreur) return <MessageErreur message={etat.erreur.message} />
  if (etat.donnees === undefined) return <Chargement />
  return <>{children(etat.donnees)}</>
}
