package com.example.backend.entity;

import com.example.backend.entity.audit.DateAudit;
import com.example.backend.entity.enums.StatutDossier;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RendezVous extends DateAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    @Column(length = 1000)
    private String motif;

    @Enumerated(EnumType.STRING)
    private StatutDossier statut = StatutDossier.EN_ATTENTE;

    // Le citoyen qui a pris le rendez-vous
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citoyen_id", nullable = false)
    private User citoyen;

    // Le bien ou l'infrastructure réservée (optionnel si c'est un RDV bureau)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id")
    private BienMunicipal bien;
}