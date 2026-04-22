// CategorieRepository.java
package com.example.backend.repository;
import com.example.backend.entity.CategorieBien;
import com.example.backend.entity.PieceJointe;
import com.example.backend.entity.ServiceMunicipal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategorieRepository extends JpaRepository<CategorieBien, Long> {
}


