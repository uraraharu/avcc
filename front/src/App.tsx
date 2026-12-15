import { Route, Routes } from 'react-router'

const Provisoire = ({ titre }: { titre: string }) => <h1 className="p-6 text-2xl font-bold">{titre}</h1>

export default function App() {
  return (
    <Routes>
      <Route index element={<Provisoire titre="Tournois" />} />
      <Route path="tournois/:id" element={<Provisoire titre="Détail d'un tournoi" />} />
      <Route path="jeux" element={<Provisoire titre="Jeux" />} />
      <Route path="joueurs" element={<Provisoire titre="Joueurs" />} />
      <Route path="profil" element={<Provisoire titre="Mon profil" />} />
      <Route path="admin" element={<Provisoire titre="Administration" />} />
      <Route path="*" element={<Provisoire titre="Page introuvable" />} />
    </Routes>
  )
}
