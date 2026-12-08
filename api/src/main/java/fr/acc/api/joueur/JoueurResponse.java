package fr.acc.api.joueur;

import java.util.List;
import java.util.UUID;

/** Joueur et identifiants de ses équipes d'appartenance. */
public record JoueurResponse(UUID id, String tagname, String avatarUrl, List<UUID> equipeIds) {

    public JoueurResponse {
        equipeIds = List.copyOf(equipeIds);
    }

    public static JoueurResponse de(Joueur joueur, List<UUID> equipeIds) {
        return new JoueurResponse(joueur.getId(), joueur.getTagname(), joueur.getAvatarUrl(), equipeIds);
    }
}
