package fr.acc.api.joueur;

import java.util.UUID;

/** Ligne de la table de liaison équipe ↔ joueur (projection JPQL). */
public record Appartenance(UUID joueurId, UUID equipeId) {
}
