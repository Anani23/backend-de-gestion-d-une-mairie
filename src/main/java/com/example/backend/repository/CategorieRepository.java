package com.example.backend.repository;

import com.example.backend.entity.CategorieBien;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorieRepository extends JpaRepository<CategorieBien, Long> {
    List<CategorieBien> findByType(String type);
    List<CategorieBien> findByTypeAndParentIsNull(String type);
}


