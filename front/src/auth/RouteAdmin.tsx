import { Outlet } from 'react-router'
import { useAuth } from './AuthContext'

/**
 * Garde les pages d'administration. C'est un confort d'affichage : la vraie protection est dans l'API,
 * qui refuse toute écriture sans jeton portant le rôle admin.
 */
export function RouteAdmin() {
  const { pret, utilisateur, estAdmin, connecter } = useAuth()

  if (!pret) return <p className="p-6 text-slate-400">Vérification de la connexion…</p>
  if (!utilisateur) {
    return (
      <div className="p-6">
        <p className="mb-4">Cette page est réservée aux administrateurs.</p>
        <button className="rounded bg-primaire px-4 py-2 font-semibold" onClick={connecter}>
          Se connecter
        </button>
      </div>
    )
  }
  if (!estAdmin) return <p className="p-6 text-danger">Accès réservé aux administrateurs.</p>
  return <Outlet />
}
