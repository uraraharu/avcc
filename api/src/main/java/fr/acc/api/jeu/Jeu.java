package fr.acc.api.jeu;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Jeu pratiqué lors d'un tournoi, avec ses évènements rapportant des points (spécifiques au jeu). */
@Entity
@Table(name = "jeux")
public class Jeu {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String titre;

    @Column(name = "image_url")
    private String imageUrl;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "jeu_id", nullable = false)
    @OrderBy("points DESC, libelle ASC")
    private List<Evenement> evenements = new ArrayList<>();

    protected Jeu() {
        // Requis par JPA
    }

    public Jeu(UUID id, String titre, String imageUrl) {
        this.id = id;
        this.titre = titre;
        this.imageUrl = imageUrl;
    }

    public void modifier(String nouveauTitre, String nouvelleImageUrl) {
        this.titre = nouveauTitre;
        this.imageUrl = nouvelleImageUrl;
    }

    /**
     * Remplace la liste des évènements : un évènement dont l'id existe déjà est mis à jour,
     * les nouveaux sont ajoutés, les absents sont supprimés.
     */
    public void remplacerEvenements(List<EvenementDto> nouveaux) {
        Map<UUID, Evenement> existants = evenements.stream()
                .collect(Collectors.toMap(Evenement::getId, Function.identity()));
        List<Evenement> resultat = nouveaux.stream().map(dto -> {
            Evenement existant = dto.id() == null ? null : existants.get(dto.id());
            if (existant == null) {
                return dto.versEntite();
            }
            existant.modifier(dto.libelle().trim(), dto.points());
            return existant;
        }).toList();
        evenements.clear();
        evenements.addAll(resultat);
    }

    public Optional<Evenement> evenement(UUID evenementId) {
        return evenements.stream().filter(e -> e.getId().equals(evenementId)).findFirst();
    }

    public UUID getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public List<Evenement> getEvenements() {
        return List.copyOf(evenements);
    }
}
