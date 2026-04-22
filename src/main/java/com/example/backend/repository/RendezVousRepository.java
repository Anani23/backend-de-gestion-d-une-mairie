package com.example.backend.repository;

import com.example.backend.entity.RendezVous;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    List<RendezVous> findByCitoyenEmail(String email);

    // Nécessaire pour StatistiqueServiceImpl
    long countByCitoyenEmail(String email);
}