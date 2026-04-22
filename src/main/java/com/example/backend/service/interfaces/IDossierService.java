package com.example.backend.service.interfaces;

import com.example.backend.dto.request.DossierCreateRequest;
import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.entity.enums.StatutDossier;
import java.util.List;

public interface IDossierService {
    // Côté Citoyen
    DossierDetailsResponse createForUser(DossierCreateRequest request, String userEmail);
    List<DossierDetailsResponse> findByUserEmail(String email);
    DossierDetailsResponse findByIdAndUser(Long id, String email);

    // Côté Agent/Admin
    List<DossierDetailsResponse> findPendingDossiers();
    DossierDetailsResponse processDossier(Long id, StatutDossier statut, String commentaire);
    DossierDetailsResponse findByReference(String reference);
}