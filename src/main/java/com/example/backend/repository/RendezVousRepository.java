package com.example.backend.repository;

import com.example.backend.entity.RendezVous;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {

    // REQUÊTE JPQL EXPLICITE - Plus fiable
    @Query("SELECT r FROM RendezVous r LEFT JOIN FETCH r.citoyen LEFT JOIN FETCH r.bien WHERE r.citoyen.email = :email")
    List<RendezVous> findByCitoyenEmail(@Param("email") String email);

    @EntityGraph(attributePaths = {"citoyen", "bien"})
    List<RendezVous> findByCitoyenId(Long citoyenId);
    
    @Query("SELECT COUNT(r) FROM RendezVous r WHERE r.citoyen.email = :email")
    long countByCitoyenEmail(@Param("email") String email);
    
    long countByCitoyen(User citoyen);

    @Override
    @EntityGraph(attributePaths = {"citoyen", "bien"})
    @NonNull List<RendezVous> findAll();

    @Override
    @EntityGraph(attributePaths = {"citoyen", "bien"})
    @NonNull Optional<RendezVous> findById(@NonNull Long id);
}