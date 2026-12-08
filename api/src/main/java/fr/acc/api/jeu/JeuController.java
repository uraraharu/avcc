package fr.acc.api.jeu;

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
@RequestMapping("/api/jeux")
public class JeuController {

    private final JeuService jeuService;

    public JeuController(JeuService jeuService) {
        this.jeuService = jeuService;
    }

    @GetMapping
    public List<JeuResponse> lister() {
        return jeuService.lister();
    }

    @GetMapping("/{id}")
    public JeuResponse obtenir(@PathVariable UUID id) {
        return jeuService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JeuResponse creer(@Valid @RequestBody CreerJeuRequest requete) {
        return jeuService.creer(requete);
    }

    @PatchMapping("/{id}")
    public JeuResponse modifier(@PathVariable UUID id, @Valid @RequestBody ModifierJeuRequest requete) {
        return jeuService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public MessageResponse supprimer(@PathVariable UUID id) {
        jeuService.supprimer(id);
        return new MessageResponse("Jeu supprimé");
    }
}
