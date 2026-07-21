package com.example.backend.service.interfaces;

import com.example.backend.dto.request.ServiceMunicipalRequest;
import com.example.backend.dto.response.ServiceMunicipalResponse;
import java.util.List;

public interface IMunicipalService {
    // Récupérer tous les services
    List<ServiceMunicipalResponse> findAll();

    // Trouver un service par son ID
    ServiceMunicipalResponse findById(Long id);

    // Créer un nouveau service municipal
    ServiceMunicipalResponse save(ServiceMunicipalRequest request);

    // Mettre à jour un service existant
    ServiceMunicipalResponse update(Long id, ServiceMunicipalRequest request);

    // Supprimer un service
    void delete(Long id);

    // Compter le nombre total de services (pour tes statistiques admin)
    long countAll();

    // Rechercher des services par nom (pour ta barre de recherche Angular)
    List<ServiceMunicipalResponse> searchByName(String query);
}