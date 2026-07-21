package com.example.backend.service.impl;

import com.example.backend.dto.request.ServiceMunicipalRequest;
import com.example.backend.dto.response.ServiceMunicipalResponse;
import com.example.backend.entity.CategorieBien;
import com.example.backend.entity.ServiceMunicipal;
import com.example.backend.repository.CategorieRepository;
import com.example.backend.repository.ServiceMunicipalRepository;
import com.example.backend.service.interfaces.IMunicipalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MunicipalServiceImpl implements IMunicipalService {

    private final ServiceMunicipalRepository repository;
    private final CategorieRepository categorieRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceMunicipalResponse> findAll() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceMunicipalResponse findById( Long id) {
        return repository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Service municipal non trouvé avec l'ID : " + id));
    }

    @Override
    @Transactional
    public ServiceMunicipalResponse save( ServiceMunicipalRequest request) {
        // On récupère la catégorie associée via l'ID envoyé par le Front
         CategorieBien cat = categorieRepository.findById(request.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie de bien introuvable"));

        ServiceMunicipal s = ServiceMunicipal.builder()
                .nom(request.getNom())
                .description(request.getDescription())
                .actif(request.isActif())
                .piecesPath(request.getPiecesPath())
                .prix(request.getPrix())
                .moyensPaiement(request.getMoyensPaiement())
                .categorieBien(cat) // Utilisation du champ corrigé
                .build();

        return mapToResponse(repository.save(s));
    }

    @Override
    @Transactional
    public ServiceMunicipalResponse update( Long id,  ServiceMunicipalRequest request) {
         ServiceMunicipal s = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Service introuvable"));

        s.setNom(request.getNom());
        s.setDescription(request.getDescription());
        s.setActif(request.isActif());
        s.setPiecesPath(request.getPiecesPath());
        s.setPrix(request.getPrix());
        s.setMoyensPaiement(request.getMoyensPaiement());

        // Mise à jour de la catégorie si nécessaire
        if (request.getCategorieId() != null) {
            CategorieBien cat = categorieRepository.findById(request.getCategorieId())
                    .orElseThrow(() -> new RuntimeException("Nouvelle catégorie introuvable"));
            s.setCategorieBien(cat);
        }

        return mapToResponse(repository.save(s));
    }

    @Override
    @Transactional
    public void delete( Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Impossible de supprimer : Service inexistant");
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return repository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceMunicipalResponse> searchByName(String query) {
        return repository.findByNomContainingIgnoreCase(query)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Méthode privée pour transformer une Entité (DB) en DTO (JSON pour le Front)
     */
    private ServiceMunicipalResponse mapToResponse(ServiceMunicipal s) {
        return ServiceMunicipalResponse.builder()
                .id(s.getId())
                .nom(s.getNom())
                .description(s.getDescription())
                .actif(s.isActif())
                .piecesPath(s.getPiecesPath())
                .prix(s.getPrix())
                .moyensPaiement(s.getMoyensPaiement())
                // On extrait l'ID et le Nom de la catégorie pour simplifier le travail d'Angular
                .categorieId(s.getCategorieBien() != null ? s.getCategorieBien().getId() : null)
                .categorieNom(s.getCategorieBien() != null ? s.getCategorieBien().getNom() : "Non classé")
                .build();
    }
}
