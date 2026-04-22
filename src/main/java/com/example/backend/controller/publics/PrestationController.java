package com.example.backend.controller.publics;

import com.example.backend.dto.response.ServiceMunicipalResponse;
import com.example.backend.service.interfaces.IMunicipalService;
import com.example.backend.service.interfaces.IStatistiqueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/publics/prestations")
@RequiredArgsConstructor
public class PrestationController {

    private final IMunicipalService municipalService;
    private final IStatistiqueService statistiqueService;

    // Corrigé pour appeler .findAll() défini dans l'interface
    @GetMapping("/catalogue")
    public ResponseEntity<List<ServiceMunicipalResponse>> getCatalogueServices() {
        return ResponseEntity.ok(municipalService.findAll());
    }

    @GetMapping("/indicateurs")
    public ResponseEntity<Map<String, Object>> getIndicateursAccueil() {
        return ResponseEntity.ok(statistiqueService.getPublicStats());
    }
}