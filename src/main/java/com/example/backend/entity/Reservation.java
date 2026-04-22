package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    private String statut; // ex: EN_ATTENTE, VALIDE, REFUSE

    @ManyToOne
    @JoinColumn(name = "citoyen_id")
    private User citoyen;

    @ManyToOne
    @JoinColumn(name = "bien_id")
    private BienMunicipal bien; // CORRIGÉ : Type changé de CategorieBien à BienMunicipal
}