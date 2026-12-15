import { useState } from 'react'
import { ErreurApi } from './client'

/**
 * État d'un envoi de formulaire : `enCours` pour désactiver le bouton, `erreur` pour afficher le message
 * et les erreurs par champ renvoyés par l'API. `executer` renvoie true si l'action a réussi.
 */
export function useSoumission() {
  const [enCours, setEnCours] = useState(false)
  const [erreur, setErreur] = useState<ErreurApi>()

  async function executer(action: () => Promise<unknown>): Promise<boolean> {
    setEnCours(true)
    setErreur(undefined)
    try {
      await action()
      return true
    } catch (e) {
      setErreur(e instanceof ErreurApi ? e : new ErreurApi(0, String(e)))
      return false
    } finally {
      setEnCours(false)
    }
  }

  return { enCours, erreur, executer }
}
