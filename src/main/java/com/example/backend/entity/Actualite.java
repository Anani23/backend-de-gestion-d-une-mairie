package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "actualites")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Actualite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Column(columnDefinition = "TEXT")
    private String contenu;

    private String image;

    private Boolean published;

    private LocalDateTime datePublication;

    @PrePersist
    public void onCreate() {

        this.datePublication = LocalDateTime.now();

        if (this.published == null) {
            this.published = true;
        }
    }
}