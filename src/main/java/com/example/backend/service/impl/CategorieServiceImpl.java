package com.example.backend.service.impl;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.entity.CategorieBien;
import com.example.backend.mapper.CategorieMapper;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.service.interfaces.ICategorieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategorieServiceImpl implements ICategorieService {

    private final CategorieRepository repository;
    private final CategorieMapper mapper;

    // =========================
    // CREATE / UPDATE (WITH FILE)
    // =========================
    @Override
    public CategorieResponse saveWithFile(CategorieRequest request, MultipartFile file) {

        CategorieBien entity;

        // UPDATE
        if (request.getId() != null) {
            entity = repository.findById(request.getId())
                    .orElseThrow(() -> new RuntimeException("Catégorie introuvable avec id: " + request.getId()));
        }
        // CREATE
        else {
            entity = new CategorieBien();
        }

        // MAP BASIC FIELDS
        mapper.updateEntity(entity, request);

        // =========================
        // PARENT CATEGORY
        // =========================
        if (request.getParentId() != null) {
            CategorieBien parent = repository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent introuvable"));
            entity.setParent(parent);
        } else {
            entity.setParent(null);
        }

        // =========================
        // IMAGE HANDLING
        // =========================
        if (file != null && !file.isEmpty()) {
            try {
                // Reutilise le meme dossier / endpoint public que les pieces jointes
                // (uploads/pdf/ servi publiquement via /api/files/display/**), car
                // /api/v1/files/** ne correspond a aucun handler ni regle de securite.
                java.nio.file.Path uploadDir = java.nio.file.Paths.get("uploads/pdf/");
                if (!java.nio.file.Files.exists(uploadDir)) {
                    java.nio.file.Files.createDirectories(uploadDir);
                }
                String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                file.transferTo(uploadDir.resolve(fileName));
                entity.setImage(fileName);
            } catch (Exception e) {
                throw new RuntimeException("Erreur upload image catégorie", e);
            }
        }

        CategorieBien saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    // =========================
    // GET ALL
    // =========================
    @Override
    public List<CategorieResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    // =========================
    // TREE (BIENS / SERVICES)
    // =========================
    @Override
    public List<CategorieResponse> findTree(String type) {

        List<CategorieBien> roots;

        if (type != null && !type.isBlank()) {
            roots = repository.findByParentIsNullAndTypeIgnoreCase(type);
        } else {
            roots = repository.findByParentIsNull();
        }

        return roots.stream()
                .map(mapper::toResponse)
                .toList();
    }

    // =========================
    // GET BY ID
    // =========================
    @Override
    public CategorieResponse findById(Long id) {

        CategorieBien entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        return mapper.toResponse(entity);
    }

    // =========================
    // DELETE
    // =========================
    @Override
    public void delete(Long id) {

        CategorieBien entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        // sécurité : empêcher suppression si sous-catégories
        if (entity.getSousCategories() != null && !entity.getSousCategories().isEmpty()) {
            throw new RuntimeException("Impossible de supprimer : catégorie contient des sous-catégories");
        }

        repository.delete(entity);
    }
}