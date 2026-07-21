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
    private String nom;

    @Column(name = "type_document")
    private String typeDocument;

    @Lob
    @Column(name = "data", columnDefinition = "LONGBLOB", nullable = false)
    private byte[] data;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierAdministratif dossier;
}