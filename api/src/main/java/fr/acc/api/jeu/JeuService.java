package fr.acc.api.jeu;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.tournoi.TournoiRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JeuService {

    private final JeuRepository jeux;
    private final TournoiRepository tournois;

    public JeuService(JeuRepository jeux, TournoiRepository tournois) {
        this.jeux = jeux;
        this.tournois = tournois;
    }

    @Transactional(readOnly = true)
    public List<JeuResponse> lister() {
        return jeux.findAll().stream().map(JeuResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public JeuResponse obtenir(UUID id) {
        return JeuResponse.de(trouver(id));
    }

    public Jeu trouver(UUID id) {
        return jeux.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Jeu", id.toString()));
    }

    public JeuResponse creer(CreerJeuRequest requete) {
        Jeu jeu = new Jeu(UUID.randomUUID(), requete.titre().trim(), requete.imageUrl());
        jeu.remplacerEvenements(verifierEvenements(requete.evenements()));
        return JeuResponse.de(jeux.save(jeu));
    }

    public JeuResponse modifier(UUID id, ModifierJeuRequest requete) {
        Jeu jeu = trouver(id);
        jeu.modifier(
                requete.titre() == null ? jeu.getTitre() : requete.titre().trim(),
                requete.imageUrl() == null ? jeu.getImageUrl() : requete.imageUrl());
        if (requete.evenements() != null) {
            jeu.remplacerEvenements(verifierEvenements(requete.evenements()));
        }
        return JeuResponse.de(jeux.saveAndFlush(jeu));
    }

    public void supprimer(UUID id) {
        Jeu jeu = trouver(id);
        if (tournois.existsByJeu_Id(id)) {
            throw new ConflitException("Ce jeu est utilisé par au moins un tournoi");
        }
        jeux.delete(jeu);
    }

    private static List<EvenementDto> verifierEvenements(List<EvenementDto> evenements) {
        if (evenements == null) {
            return List.of();
        }
        Set<UUID> ids = new HashSet<>();
        evenements.stream().map(EvenementDto::id).filter(Objects::nonNull).forEach(id -> {
            if (!ids.add(id)) {
                throw new RequeteInvalideException("Identifiant d'évènement en double : " + id);
            }
        });
        return evenements;
    }
}
