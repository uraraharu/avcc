package fr.acc.api.equipe;

import java.util.List;
import java.util.UUID;

/** Équipe avec ses points de classement et la liste de ses joueurs. */
public record EquipeResponse(UUID id, UUID tournoiId, String nom, String imageUrl, int points,
                             List<MembreResponse> joueurs) {

    public EquipeResponse {
        joueurs = List.copyOf(joueurs);
    }

    public static EquipeResponse de(Equipe equipe) {
        return new EquipeResponse(equipe.getId(), equipe.getTournoiId(), equipe.getNom(), equipe.getImageUrl(),
                equipe.getPoints(), equipe.getJoueurs().stream().map(MembreResponse::de).toList());
    }
}
