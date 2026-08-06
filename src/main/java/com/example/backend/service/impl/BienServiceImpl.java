package com.example.backend.service.impl;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import com.example.backend.entity.BienMunicipal;
import com.example.backend.entity.CategorieBien;
import com.example.backend.mapper.BienMapper;
import com.example.backend.repository.BienRepository;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.service.interfaces.IBienService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BienServiceImpl implements IBienService {

    private final BienRepository bienRepository;
    private final CategorieRepository categorieRepository;
    private final BienMapper bienMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BienResponse> findAllAvailable() {

        return bienRepository.findByDisponibleTrue()
                .stream()
                .map(bienMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BienResponse findById( Long id) {

         BienMunicipal bien = bienRepository.findByIdWithCategorie(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Bien municipal introuvable : " + id
                        ));

        return bienMapper.toResponse(bien);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BienResponse> findByCategorie( Long categorieId) {

        return bienRepository.findByCategorieId(categorieId)
                .stream()
                .map(bienMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BienResponse> searchByName(String query) {

        return bienRepository.searchByNom(query)
                .stream()
                .map(bienMapper::toResponse)
                .toList();
    }

    @Override
    public BienResponse save( BienRequest request, MultipartFile file) {

         CategorieBien categorie = categorieRepository.findById(request.categorieId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Catégorie introuvable")
                );

        BienMunicipal bien = bienMapper.toEntity(request);

        bien.setCategorie(categorie);

        if (file != null && !file.isEmpty()) {
            bien.setImage(storeImage(file));
        }

        BienMunicipal saved = bienRepository.save(bien);

        return bienMapper.toResponse(saved);
    }

    @Override
    public BienResponse update( Long id,  BienRequest request, MultipartFile file) {

         BienMunicipal existing = bienRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Bien introuvable : " + id
                        ));

         CategorieBien categorie = categorieRepository.findById(request.categorieId())
                .orElseThrow(() ->
                        new EntityNotFoundException("Catégorie introuvable")
                );

        bienMapper.updateEntityFromDto(request, existing);

        existing.setCategorie(categorie);

        if (file != null && !file.isEmpty()) {
            existing.setImage(storeImage(file));
        }

        BienMunicipal updated = bienRepository.save(existing);

        return bienMapper.toResponse(updated);
    }

    // Meme dossier / endpoint public que les images de categorie et les pieces
    // jointes (uploads/pdf/ servi via /api/files/display/**).
    private String storeImage(MultipartFile file) {
        try {
            Path uploadDir = Paths.get("uploads/pdf/");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            file.transferTo(uploadDir.resolve(fileName));
            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("Erreur upload image du bien", e);
        }
    }

    @Override
    public void updateAvailability(Long id, boolean disponible) {

        BienMunicipal bien = bienRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Bien introuvable : " + id
                        ));

        bien.setDisponible(disponible);

        bienRepository.save(bien);
    }

    @Override
    public void delete( Long id) {

        if (!bienRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Bien introuvable : " + id
            );
        }

        bienRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return bienRepository.count();
    }
}
