package fr.acc.api.joueur;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Joueur conservé en base indépendamment des tournois. Ses équipes d'appartenance sont déduites
 * des équipes (source de vérité unique : {@code Equipe.joueurIds}).
 */
@Document("joueurs")
public record Joueur(@Id String id, @Indexed(unique = true) String tagname, String avatarUrl) {
}
