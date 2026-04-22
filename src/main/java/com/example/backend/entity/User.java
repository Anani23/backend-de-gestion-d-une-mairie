package com.example.backend.entity;

import com.example.backend.entity.audit.DateAudit;
import com.example.backend.entity.enums.RoleType;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;



@Entity
@Table(name = "utilisateurs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends DateAudit { // L'héritage est bon
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String telephone;

    @Enumerated(EnumType.STRING)
    private RoleType role;

    @OneToMany(mappedBy = "citoyen", cascade = CascadeType.ALL)
    private List<DossierAdministratif> dossiers;
}