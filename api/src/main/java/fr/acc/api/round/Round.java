package fr.acc.api.round;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/** Tour de jeu d'un tournoi ; le numéro est unique au sein du tournoi. */
@Document("rounds")
@CompoundIndex(name = "tournoi_numero", def = "{'tournoiId': 1, 'numero': 1}", unique = true)
public record Round(@Id String id, String tournoiId, int numero) {
}
