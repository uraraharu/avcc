package fr.acc.api.joueur;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.Ids;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.equipe.Equipe;
import fr.acc.api.equipe.EquipeRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class JoueurService {

    private final JoueurRepository joueurs;
    private final EquipeRepository equipes;

    public JoueurService(JoueurRepository joueurs, EquipeRepository equipes) {
        this.joueurs = joueurs;
        this.equipes = equipes;
    }

    public List<JoueurResponse> lister() {
        List<Joueur> tous = joueurs.findAll();
        List<String> ids = tous.stream().map(Joueur::id).toList();
        List<Equipe> equipesConcernees = equipes.findByJoueurIdsIn(ids);
        Map<String, List<String>> equipesParJoueur = ids.stream().collect(Collectors.toMap(
                id -> id,
                id -> equipesConcernees.stream().filter(e -> e.joueurIds().contains(id)).map(Equipe::id).toList()));
        return tous.stream().map(j -> JoueurResponse.de(j, equipesParJoueur.get(j.id()))).toList();
    }

    public JoueurResponse obtenir(String id) {
        return versResponse(trouver(id));
    }

    public Joueur trouver(String id) {
        return joueurs.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Joueur", id));
    }

    public JoueurResponse creer(JoueurRequest requete) {
        if (requete.tagname() == null || requete.tagname().isBlank()) {
            throw new RequeteInvalideException("Le tagname est obligatoire");
        }
        String tagname = requete.tagname().trim();
        verifierTagnameLibre(tagname);
        return versResponse(joueurs.save(new Joueur(Ids.nouveau(), tagname, requete.avatarUrl())));
    }

    public JoueurResponse modifier(String id, JoueurRequest requete) {
        Joueur actuel = trouver(id);
        String tagname = requete.tagname() == null ? actuel.tagname() : requete.tagname().trim();
        if (!tagname.equals(actuel.tagname())) {
            verifierTagnameLibre(tagname);
        }
        String avatarUrl = requete.avatarUrl() == null ? actuel.avatarUrl() : requete.avatarUrl();
        return versResponse(joueurs.save(new Joueur(actuel.id(), tagname, avatarUrl)));
    }

    /** Supprime le joueur et le retire de toutes ses équipes. */
    public void supprimer(String id) {
        trouver(id);
        equipes.findByJoueurIdsIn(List.of(id))
                .forEach(e -> equipes.save(e.sansJoueur(id)));
        joueurs.deleteById(id);
    }

    private JoueurResponse versResponse(Joueur joueur) {
        List<String> equipeIds = equipes.findByJoueurIdsIn(List.of(joueur.id())).stream().map(Equipe::id).toList();
        return JoueurResponse.de(joueur, equipeIds);
    }

    private void verifierTagnameLibre(String tagname) {
        if (joueurs.existsByTagname(tagname)) {
            throw new ConflitException("Ce tagname est déjà utilisé : " + tagname);
        }
    }
}
