package com.example.backend.service.impl;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.entity.CategorieBien;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.service.interfaces.ICategorieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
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
        categorie.setImage(request.image());
        categorie.setType(request.type());

        if (request.parentId() != null) {
            CategorieBien parent = categorieRepository.findById(request.parentId())
                    .orElseThrow(() -> new RuntimeException("Catégorie parente non trouvée avec l'ID : " + request.parentId()));
            categorie.setParent(parent);
        }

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
    public List<CategorieResponse> findByType(String type) {
        return categorieRepository.findByTypeAndParentIsNull(type).stream()
                .map(this::mapToResponseWithChildren)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CategorieResponse findById(Long id) {
        return categorieRepository.findById(id)
                .map(this::mapToResponseWithChildren)
                .orElseThrow(() -> new RuntimeException("Catégorie non trouvée"));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        categorieRepository.deleteById(id);
    }

    private CategorieResponse mapToResponse(CategorieBien entity) {
        return new CategorieResponse(
                entity.getId(),
                entity.getNom(),
                entity.getDescription(),
                entity.getImage(),
                entity.getType(),
                entity.getParent() != null ? entity.getParent().getId() : null,
                Collections.emptyList()
        );
    }

    private CategorieResponse mapToResponseWithChildren(CategorieBien entity) {
        List<CategorieResponse> children = entity.getSousCategories() != null
                ? entity.getSousCategories().stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList())
                : Collections.emptyList();

        return new CategorieResponse(
                entity.getId(),
                entity.getNom(),
                entity.getDescription(),
                entity.getImage(),
                entity.getType(),
                entity.getParent() != null ? entity.getParent().getId() : null,
                children
        );
    }
}