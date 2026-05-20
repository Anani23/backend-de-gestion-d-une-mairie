package com.example.backend.repository;

import com.example.backend.entity.CategorieBien;
import com.example.backend.entity.enums.TypeCategorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorieRepository extends JpaRepository<CategorieBien, Long> {

    List<CategorieBien> findByTypeAndParentIsNull(TypeCategorie type);

    List<CategorieBien> findByParentIsNull();

    List<CategorieBien> findByType(TypeCategorie type);

    List<CategorieBien> findByParentId(Long parentId);
}
