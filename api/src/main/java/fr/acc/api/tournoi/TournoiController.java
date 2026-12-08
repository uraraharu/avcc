package fr.acc.api.tournoi;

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
@RequestMapping("/api/tournois")
public class TournoiController {

    private final TournoiService tournoiService;

    public TournoiController(TournoiService tournoiService) {
        this.tournoiService = tournoiService;
    }

    @GetMapping
    public List<TournoiResume> lister() {
        return tournoiService.lister();
    }

    @GetMapping("/{id}")
    public TournoiResponse obtenir(@PathVariable UUID id) {
        return tournoiService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TournoiResponse creer(@Valid @RequestBody CreerTournoiRequest requete) {
        return tournoiService.creer(requete);
    }

    @PatchMapping("/{id}")
    public TournoiResponse modifier(@PathVariable UUID id, @Valid @RequestBody ModifierTournoiRequest requete) {
        return tournoiService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public MessageResponse supprimer(@PathVariable UUID id) {
        tournoiService.supprimer(id);
        return new MessageResponse("Tournoi supprimé");
    }
}
