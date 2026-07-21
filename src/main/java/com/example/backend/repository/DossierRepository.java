package com.example.backend.repository;

import com.example.backend.entity.DossierAdministratif;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.StatutDossier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DossierRepository extends JpaRepository<DossierAdministratif, Long> {

    // =========================
    // CITOYEN
    // =========================

    List<DossierAdministratif> findByCitoyen(User citoyen);

    Optional<DossierAdministratif> findByIdAndCitoyen(Long id, User citoyen);

    long countByCitoyen(User citoyen);

    // =========================
    // WORKFLOW AGENT
    // =========================

    List<DossierAdministratif> findByStatut(StatutDossier statut);

    List<DossierAdministratif> findByStatutIn(List<StatutDossier> statuts);

    // =========================
    // RECHERCHE
    // =========================

    Optional<DossierAdministratif> findByReference(String reference);

    boolean existsByReference(String reference);
}