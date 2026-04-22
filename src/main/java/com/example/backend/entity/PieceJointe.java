package com.example.backend.entity;

import com.example.backend.entity.audit.DateAudit;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pieces_jointes")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PieceJointe extends DateAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom; // Ex: "cni_recto.pdf"

    @Column(nullable = false)
    private String typeDocument; // Ex: "IDENTITE", "RESIDENCE"

    @Column(nullable = false)
    private String fileUrl; // Chemin d'accès au fichier sur le serveur

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierAdministratif dossier;
}