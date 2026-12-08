package fr.acc.api.jeu;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.Ids;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.tournoi.TournoiRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class JeuService {

    private final JeuRepository jeux;
    private final TournoiRepository tournois;

    public JeuService(JeuRepository jeux, TournoiRepository tournois) {
        this.jeux = jeux;
        this.tournois = tournois;
    }

    public List<Jeu> lister() {
        return jeux.findAll();
    }

    public Jeu obtenir(String id) {
        return jeux.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Jeu", id));
    }

    public Jeu creer(CreerJeuRequest requete) {
        return jeux.save(new Jeu(Ids.nouveau(), requete.titre().trim(), requete.imageUrl(),
                normaliserEvenements(requete.evenements())));
    }

    public Jeu modifier(String id, ModifierJeuRequest requete) {
        Jeu actuel = obtenir(id);
        return jeux.save(new Jeu(
                actuel.id(),
                requete.titre() == null ? actuel.titre() : requete.titre().trim(),
                requete.imageUrl() == null ? actuel.imageUrl() : requete.imageUrl(),
                requete.evenements() == null ? actuel.evenements() : normaliserEvenements(requete.evenements())));
    }

    public void supprimer(String id) {
        obtenir(id);
        if (tournois.existsByJeuId(id)) {
            throw new ConflitException("Ce jeu est utilisé par au moins un tournoi");
        }
        jeux.deleteById(id);
    }

    private static List<Evenement> normaliserEvenements(List<Evenement> evenements) {
        if (evenements == null) {
            return List.of();
        }
        List<Evenement> resultat = evenements.stream().map(Evenement::avecId).toList();
        Set<String> ids = new HashSet<>();
        resultat.forEach(e -> {
            if (!ids.add(e.id())) {
                throw new RequeteInvalideException("Identifiant d'évènement en double : " + e.id());
            }
        });
        return resultat;
    }
}
