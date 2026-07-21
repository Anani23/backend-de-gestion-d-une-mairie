package com.example.backend.repository;

import com.example.backend.entity.BienMunicipal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BienRepository extends JpaRepository<BienMunicipal, Long> {

    @Query("""
        SELECT DISTINCT b
        FROM BienMunicipal b
        LEFT JOIN FETCH b.categorie c
        WHERE b.disponible = true
    """)
    List<BienMunicipal> findByDisponibleTrue();

    @Query("""
        SELECT DISTINCT b
        FROM BienMunicipal b
        LEFT JOIN FETCH b.categorie c
        WHERE b.id = :id
    """)
    Optional<BienMunicipal> findByIdWithCategorie(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT b
        FROM BienMunicipal b
        LEFT JOIN FETCH b.categorie c
    """)
    List<BienMunicipal> findAllWithCategorie();

    @Query("""
        SELECT DISTINCT b
        FROM BienMunicipal b
        LEFT JOIN FETCH b.categorie c
        WHERE c.id = :categorieId
    """)
    List<BienMunicipal> findByCategorieId(@Param("categorieId") Long categorieId);

    @Query("""
        SELECT DISTINCT b
        FROM BienMunicipal b
        LEFT JOIN FETCH b.categorie c
        WHERE LOWER(b.nom) LIKE LOWER(CONCAT('%', :query, '%'))
    """)
    List<BienMunicipal> searchByNom(@Param("query") String query);
}