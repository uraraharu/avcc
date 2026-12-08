package fr.acc.api.equipe;

import fr.acc.api.joueur.Joueur;
import java.util.UUID;

/** Joueur membre d'une équipe. */
public record MembreResponse(UUID id, String tagname, String avatarUrl) {

    public static MembreResponse de(Joueur joueur) {
        return new MembreResponse(joueur.getId(), joueur.getTagname(), joueur.getAvatarUrl());
    }
}
