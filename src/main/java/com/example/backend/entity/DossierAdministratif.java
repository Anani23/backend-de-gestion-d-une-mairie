package com.example.backend.entity;

import com.example.backend.entity.audit.DateAudit;
import com.example.backend.entity.enums.StatutDossier;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dossiers_administratifs")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DossierAdministratif extends DateAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference;

    @Column(nullable = false)
    private String typePrestation;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default // Indispensable pour que le Builder respecte la valeur par défaut
    @Enumerated(EnumType.STRING)
    private StatutDossier statut = StatutDossier.EN_ATTENTE;

    @Column(columnDefinition = "TEXT")
    private String commentaireAgent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citoyen_id", nullable = false)
    private User citoyen;

    @Builder.Default // Indispensable pour éviter que la liste soit null avec le Builder
    @OneToMany(mappedBy = "dossier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PieceJointe> piecesJointes = new ArrayList<>();

    // --- Méthodes utilitaires ---
    public void addPieceJointe(PieceJointe piece) {
        if (piecesJointes == null) {
            piecesJointes = new ArrayList<>();
        }
        piecesJointes.add(piece);
        piece.setDossier(this);
    }

    public void removePieceJointe(PieceJointe piece) {
        piecesJointes.remove(piece);
        piece.setDossier(null);
    }
}