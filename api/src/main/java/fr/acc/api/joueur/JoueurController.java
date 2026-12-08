package fr.acc.api.joueur;

import fr.acc.api.common.MessageResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/joueurs")
public class JoueurController {

    private final JoueurService joueurService;

    public JoueurController(JoueurService joueurService) {
        this.joueurService = joueurService;
    }

    @GetMapping
    public List<JoueurResponse> lister() {
        return joueurService.lister();
    }

    @GetMapping("/{id}")
    public JoueurResponse obtenir(@PathVariable UUID id) {
        return joueurService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JoueurResponse creer(@Valid @RequestBody JoueurRequest requete) {
        return joueurService.creer(requete);
    }

    @PatchMapping("/{id}")
    public JoueurResponse modifier(@PathVariable UUID id, @Valid @RequestBody JoueurRequest requete) {
        return joueurService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public MessageResponse supprimer(@PathVariable UUID id) {
        joueurService.supprimer(id);
        return new MessageResponse("Joueur supprimé");
    }
}
