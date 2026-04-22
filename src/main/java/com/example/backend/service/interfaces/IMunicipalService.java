package com.example.backend.service.interfaces;

import com.example.backend.dto.request.ServiceMunicipalRequest;
import com.example.backend.dto.response.ServiceMunicipalResponse;
import java.util.List;

public interface IMunicipalService {
    List<ServiceMunicipalResponse> findAll();
    ServiceMunicipalResponse findById(Long id); // Ajouté
    List<ServiceMunicipalResponse> searchByName(String query); // Ajouté
    ServiceMunicipalResponse save(ServiceMunicipalRequest request);
    ServiceMunicipalResponse update(Long id, ServiceMunicipalRequest request); // Ajouté
    void delete(Long id);
    long countAll(); // Ajouté
}