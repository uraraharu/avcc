import { Route, Routes } from 'react-router'
import { useAuth } from './auth/AuthContext'
import { RouteAdmin } from './auth/RouteAdmin'

const Provisoire = ({ titre }: { titre: string }) => <h1 className="p-6 text-2xl font-bold">{titre}</h1>

/** Accueil provisoire avec connexion / déconnexion : repris dans l'en-tête par la fiche 04. */
function AccueilProvisoire() {
  const { pret, erreur, utilisateur, connecter, deconnecter } = useAuth()
  return (
    <div>
      <Provisoire titre="Tournois" />
      <div className="flex items-center gap-4 px-6">
        {erreur && <p className="text-danger">{erreur}</p>}
        {pret && !erreur && utilisateur && (
          <>
            <span>{utilisateur.nom}</span>
            <button className="rounded border border-bordure px-4 py-2" onClick={deconnecter}>
              Déconnexion
            </button>
          </>
        )}
        {pret && !erreur && !utilisateur && (
          <button className="rounded bg-primaire px-4 py-2 font-semibold" onClick={connecter}>
            Connexion
          </button>
        )}
      </div>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route index element={<AccueilProvisoire />} />
      <Route path="tournois/:id" element={<Provisoire titre="Détail d'un tournoi" />} />
      <Route path="jeux" element={<Provisoire titre="Jeux" />} />
      <Route path="joueurs" element={<Provisoire titre="Joueurs" />} />
      <Route path="profil" element={<Provisoire titre="Mon profil" />} />
      <Route path="admin" element={<RouteAdmin />}>
        <Route index element={<Provisoire titre="Administration" />} />
        {/* fiches 07, 08 : admin/tournois, admin/jeux, admin/joueurs… */}
      </Route>
      <Route path="*" element={<Provisoire titre="Page introuvable" />} />
    </Routes>
  )
}
