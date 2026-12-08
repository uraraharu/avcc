package fr.acc.api.joueur;

import java.util.List;

/** Joueur et identifiants de ses équipes d'appartenance. */
public record JoueurResponse(String id, String tagname, String avatarUrl, List<String> equipeIds) {

    public JoueurResponse {
        equipeIds = List.copyOf(equipeIds);
    }

    public static JoueurResponse de(Joueur joueur, List<String> equipeIds) {
        return new JoueurResponse(joueur.id(), joueur.tagname(), joueur.avatarUrl(), equipeIds);
    }
}
