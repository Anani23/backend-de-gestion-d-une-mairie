package com.example.backend.repository;

import com.example.backend.entity.DossierAdministratif;
import com.example.backend.entity.enums.StatutDossier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DossierRepository extends JpaRepository<DossierAdministratif, Long> {
    List<DossierAdministratif> findByCitoyenEmail(String email);

    // Nécessaire pour StatistiqueServiceImpl
    long countByCitoyenEmail(String email);

    List<DossierAdministratif> findByStatut(StatutDossier statut);
    Optional<DossierAdministratif> findByReferenceIgnoreCase(String reference);
    long countByStatut(StatutDossier statut);

    @Query("SELECT COUNT(d) FROM DossierAdministratif d WHERE d.statut = 'VALIDE' OR d.statut = 'REJETE'")
    long countAllProcessedDossiers();
}