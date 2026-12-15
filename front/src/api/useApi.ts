import { useCallback, useEffect, useState } from 'react'

export interface EtatChargement<T> {
  donnees: T | undefined
  erreur: Error | undefined
  chargement: boolean
  recharger: () => void
}

interface Resultat<T> {
  cle: string
  donnees?: T
  erreur?: Error
}

/**
 * Charge des données au montage du composant et quand `deps` change (ex. : l'id de la page).
 * `recharger()` relance le chargement (ex. : après une création ou une suppression) ;
 * les anciennes données restent affichées pendant ce temps.
 */
export function useApi<T>(charger: () => Promise<T>, deps: readonly unknown[]): EtatChargement<T> {
  const [version, setVersion] = useState(0)
  const [resultat, setResultat] = useState<Resultat<T>>()
  const cle = JSON.stringify([...deps, version]) // identifie la requête en cours

  useEffect(() => {
    let annule = false // ignore une réponse arrivée après un changement de page
    charger()
      .then((donnees) => !annule && setResultat({ cle, donnees }))
      .catch((e: unknown) => !annule && setResultat({ cle, erreur: e instanceof Error ? e : new Error(String(e)) }))
    return () => {
      annule = true
    }
    // `charger` est une nouvelle fonction à chaque rendu : l'ajouter rechargerait en boucle
    // oxlint-disable-next-line react-hooks/exhaustive-deps
  }, [cle])

  const recharger = useCallback(() => setVersion((v) => v + 1), [])
  return {
    donnees: resultat?.donnees,
    erreur: resultat?.cle === cle ? resultat.erreur : undefined,
    chargement: resultat?.cle !== cle,
    recharger,
  }
}
