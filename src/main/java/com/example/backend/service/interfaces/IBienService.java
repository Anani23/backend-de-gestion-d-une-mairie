package com.example.backend.service.interfaces;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import java.util.List;

public interface IBienService {
    // Consultation
    List<BienResponse> findAllAvailable();
    BienResponse findById(Long id);
    List<BienResponse> findByCategorie(Long categorieId);
    List<BienResponse> searchByName(String query); // Ajouté

    // Gestion Admin
    BienResponse save(BienRequest request);
    BienResponse update(Long id, BienRequest request);
    void updateAvailability(Long id, boolean disponible);
    void delete(Long id); // Ajouté
    long countAll(); // Ajouté
}