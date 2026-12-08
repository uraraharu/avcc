package fr.acc.api.jeu;

import java.util.List;
import java.util.UUID;

public record JeuResponse(UUID id, String titre, String imageUrl, List<EvenementDto> evenements) {

    public JeuResponse {
        evenements = List.copyOf(evenements);
    }

    public static JeuResponse de(Jeu jeu) {
        return new JeuResponse(jeu.getId(), jeu.getTitre(), jeu.getImageUrl(),
                jeu.getEvenements().stream().map(EvenementDto::de).toList());
    }
}
