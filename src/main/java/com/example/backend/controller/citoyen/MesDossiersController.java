package com.example.backend.controller.citoyen;

import com.example.backend.dto.request.DossierCreateRequest;
import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.security.UserPrincipal;
import com.example.backend.service.interfaces.IDossierService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/citoyen/dossiers")
@RequiredArgsConstructor
public class MesDossiersController {

    private final IDossierService dossierService;

    /**
     * Création d’un dossier citoyen
     */
    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DossierDetailsResponse> creerDossier(

            @RequestPart("request")
            DossierCreateRequest request,

            @RequestPart(
                    value = "file",
                    required = false
            )
            MultipartFile file,

            @AuthenticationPrincipal
            UserPrincipal userPrincipal
    ) {

        DossierDetailsResponse response =
                dossierService.creerDossier(
                        request,
                        file,
                        userPrincipal.getId()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Liste des dossiers du citoyen connecté
     */
    @GetMapping
    public ResponseEntity<List<DossierDetailsResponse>>
    getMesDossiers(

            @AuthenticationPrincipal
            UserPrincipal userPrincipal
    ) {

        List<DossierDetailsResponse> dossiers =
                dossierService.getMesDossiers(
                        userPrincipal.getId()
                );

        return ResponseEntity.ok(dossiers);
    }

    /**
     * Détail d’un dossier
     */
    @GetMapping("/{id}")
    public ResponseEntity<DossierDetailsResponse>
    getDossierById(

            @PathVariable
            Long id,

            @AuthenticationPrincipal
            UserPrincipal userPrincipal
    ) {

        DossierDetailsResponse dossier =
                dossierService.getDossierById(
                        id,
                        userPrincipal.getId()
                );

        return ResponseEntity.ok(dossier);
    }
}