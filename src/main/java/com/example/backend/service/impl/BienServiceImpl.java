package com.example.backend.service.impl;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import com.example.backend.entity.BienMunicipal;
import com.example.backend.entity.CategorieBien;
import com.example.backend.mapper.BienMapper;
import com.example.backend.repository.BienRepository;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.service.interfaces.IBienService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BienServiceImpl implements IBienService {

    private final BienRepository bienRepository;
    private final CategorieRepository categorieRepository;
    private final BienMapper bienMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BienResponse> findAllAvailable() {
        return bienRepository.findByDisponibleTrue().stream()
                .map(bienMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BienResponse findById(Long id) {
        return bienRepository.findById(id)
                .map(bienMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Bien municipal introuvable avec l'ID : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BienResponse> findByCategorie(Long categorieId) {
        return bienRepository.findAll().stream()
                .filter(b -> b.getCategorie() != null && b.getCategorie().getId().equals(categorieId))
                .map(bienMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BienResponse> searchByName(String query) {
        return bienRepository.findAll().stream()
                .filter(b -> b.getNom().toLowerCase().contains(query.toLowerCase()))
                .map(bienMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BienResponse save(BienRequest request) {
        BienMunicipal bien = bienMapper.toEntity(request);
        CategorieBien cat = categorieRepository.findById(request.categorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie ID " + request.categorieId() + " introuvable."));
        bien.setCategorie(cat);
        return bienMapper.toResponse(bienRepository.save(bien));
    }

    @Override
    @Transactional
    public BienResponse update(Long id, BienRequest request) {
        return bienRepository.findById(id)
                .map(existing -> {
                    bienMapper.updateEntityFromDto(request, existing);
                    if (existing.getCategorie() == null || !existing.getCategorie().getId().equals(request.categorieId())) {
                        CategorieBien newCat = categorieRepository.findById(request.categorieId())
                                .orElseThrow(() -> new RuntimeException("Nouvelle catégorie introuvable."));
                        existing.setCategorie(newCat);
                    }
                    return bienMapper.toResponse(bienRepository.save(existing));
                })
                .orElseThrow(() -> new RuntimeException("Le bien avec l'ID " + id + " n'existe pas."));
    }

    @Override
    @Transactional
    public void updateAvailability(Long id, boolean disponible) {
        BienMunicipal bien = bienRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bien introuvable."));
        bien.setDisponible(disponible);
        bienRepository.save(bien);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!bienRepository.existsById(id)) {
            throw new RuntimeException("Suppression impossible : ID " + id + " inexistant.");
        }
        bienRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return bienRepository.count();
    }
}