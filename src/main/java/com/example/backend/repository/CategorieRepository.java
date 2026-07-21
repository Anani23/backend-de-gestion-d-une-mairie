package com.example.backend.repository;

import com.example.backend.entity.CategorieBien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CategorieRepository extends JpaRepository<CategorieBien, Long> {

    // Récupère les catégories racines filtrées par type (BIENS ou SERVICES)
    List<CategorieBien> findByParentIsNullAndTypeIgnoreCase(String type);

    // Récupère toutes les racines sans distinction
    List<CategorieBien> findByParentIsNull();

    List<CategorieBien> findByTypeIgnoreCase(String type);

    // Vérifie si une catégorie avec ce nom existe déjà (insensible à la casse)
    boolean existsByNomIgnoreCase(String nom);
}