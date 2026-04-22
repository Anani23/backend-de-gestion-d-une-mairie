package com.example.backend.service.impl;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.entity.CategorieBien;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.service.interfaces.ICategorieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategorieServiceImpl implements ICategorieService {

    private final CategorieRepository categorieRepository;

    @Override
    @Transactional
    public CategorieResponse save(CategorieRequest request) {
        CategorieBien categorie = new CategorieBien();
        categorie.setNom(request.nom());
        categorie.setDescription(request.description());

        CategorieBien saved = categorieRepository.save(categorie);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategorieResponse> findAll() {
        return categorieRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategorieResponse findById(Long id) {
        return categorieRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        categorieRepository.deleteById(id);
    }

    // Petit helper de mapping interne
    private CategorieResponse mapToResponse(CategorieBien entity) {
        return new CategorieResponse(
                entity.getId(),
                entity.getNom(),
                entity.getDescription()
        );
    }
}