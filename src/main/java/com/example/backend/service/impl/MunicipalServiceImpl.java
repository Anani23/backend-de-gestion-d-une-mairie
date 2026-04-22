package com.example.backend.service.impl;

import com.example.backend.dto.request.ServiceMunicipalRequest;
import com.example.backend.dto.response.ServiceMunicipalResponse;
import com.example.backend.entity.ServiceMunicipal;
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

    private final ServiceMunicipalRepository serviceRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ServiceMunicipalResponse> findAll() {
        return serviceRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceMunicipalResponse findById(Long id) {
        return serviceRepository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new RuntimeException("Service municipal introuvable avec l'ID : " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceMunicipalResponse> searchByName(String query) {
        return serviceRepository.findAll().stream()
                .filter(s -> s.getNom().toLowerCase().contains(query.toLowerCase()))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ServiceMunicipalResponse save(ServiceMunicipalRequest request) {
        ServiceMunicipal service = ServiceMunicipal.builder()
                .nom(request.nom()) // Utilisation directe du record
                .description(request.description())
                .pieceAFournir(request.pieceAFournir())
                .actif(true)
                .build();
        return mapToResponse(serviceRepository.save(service));
    }

    @Override
    @Transactional
    public ServiceMunicipalResponse update(Long id, ServiceMunicipalRequest request) {
        ServiceMunicipal existing = serviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mise à jour impossible : Service ID " + id + " inexistant."));

        existing.setNom(request.nom());
        existing.setDescription(request.description());
        existing.setPieceAFournir(request.pieceAFournir());

        return mapToResponse(serviceRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!serviceRepository.existsById(id)) {
            throw new RuntimeException("Suppression impossible : Le service ID " + id + " n'existe pas.");
        }
        serviceRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return serviceRepository.count();
    }

    private ServiceMunicipalResponse mapToResponse(ServiceMunicipal service) {
        return ServiceMunicipalResponse.builder()
                .id(service.getId())
                .nom(service.getNom())
                .description(service.getDescription())
                .pieceAFournir(service.getPieceAFournir())
                .build();
    }
}