package fr.acc.api.joueur;

import fr.acc.api.common.ConflitException;
import fr.acc.api.common.RequeteInvalideException;
import fr.acc.api.common.RessourceIntrouvableException;
import fr.acc.api.equipe.EquipeRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JoueurService {

    private final JoueurRepository joueurs;
    private final EquipeRepository equipes;

    public JoueurService(JoueurRepository joueurs, EquipeRepository equipes) {
        this.joueurs = joueurs;
        this.equipes = equipes;
    }

    @Transactional(readOnly = true)
    public List<JoueurResponse> lister() {
        Map<UUID, List<UUID>> equipesParJoueur = equipes.findAppartenances().stream()
                .collect(Collectors.groupingBy(Appartenance::joueurId,
                        Collectors.mapping(Appartenance::equipeId, Collectors.toList())));
        return joueurs.findAll().stream()
                .map(j -> JoueurResponse.de(j, equipesParJoueur.getOrDefault(j.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public JoueurResponse obtenir(UUID id) {
        return versResponse(trouver(id));
    }

    public JoueurResponse creer(JoueurRequest requete) {
        if (requete.tagname() == null || requete.tagname().isBlank()) {
            throw new RequeteInvalideException("Le tagname est obligatoire");
        }
        String tagname = requete.tagname().trim();
        verifierTagnameLibre(tagname);
        return versResponse(joueurs.save(new Joueur(UUID.randomUUID(), tagname, requete.avatarUrl())));
    }

    public JoueurResponse modifier(UUID id, JoueurRequest requete) {
        Joueur joueur = trouver(id);
        String tagname = requete.tagname() == null ? joueur.getTagname() : requete.tagname().trim();
        if (!tagname.equals(joueur.getTagname())) {
            verifierTagnameLibre(tagname);
        }
        joueur.modifier(tagname, requete.avatarUrl() == null ? joueur.getAvatarUrl() : requete.avatarUrl());
        return versResponse(joueur);
    }

    /** Supprime le joueur ; la clé étrangère le retire de ses équipes (ON DELETE CASCADE). */
    public void supprimer(UUID id) {
        joueurs.delete(trouver(id));
    }

    private Joueur trouver(UUID id) {
        return joueurs.findById(id).orElseThrow(() -> new RessourceIntrouvableException("Joueur", id.toString()));
    }

    private JoueurResponse versResponse(Joueur joueur) {
        return JoueurResponse.de(joueur, equipes.findIdsByJoueurId(joueur.getId()));
    }

    private void verifierTagnameLibre(String tagname) {
        if (joueurs.existsByTagname(tagname)) {
            throw new ConflitException("Ce tagname est déjà utilisé : " + tagname);
        }
    }
}
