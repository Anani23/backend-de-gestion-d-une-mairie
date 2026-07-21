package com.example.backend.controller.agent;

import com.example.backend.dto.response.DossierDetailsResponse;
import com.example.backend.entity.enums.StatutDossier;
import com.example.backend.service.interfaces.IDossierService;

import lombok.*;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent/dossiers")
@RequiredArgsConstructor
public class TraitementDossierController {

    private final IDossierService dossierService;

    @GetMapping("/flux-travail")
    @PreAuthorize(
            "hasRole('AGENT') or hasRole('ADMIN')"
    )
    public ResponseEntity<List<DossierDetailsResponse>>
    getDossiersEnAttente(){

        return ResponseEntity.ok(
                dossierService.findPendingDossiers()
        );
    }

    @GetMapping("/tous")
    @PreAuthorize(
            "hasRole('AGENT') or hasRole('ADMIN')"
    )
    public ResponseEntity<List<DossierDetailsResponse>>
    getTousLesDossiers(){

        return ResponseEntity.ok(
                dossierService.findAllDossiers()
        );
    }


    @PatchMapping("/{id}/statut")
    @PreAuthorize(
            "hasRole('AGENT') or hasRole('ADMIN')"
    )
    public ResponseEntity<DossierDetailsResponse>
    updateStatut(

            @PathVariable Long id,

            @RequestBody
            StatutRequest request
    ){

        StatutDossier statut=
                StatutDossier.valueOf(
                        request.getStatut()
                );

        return ResponseEntity.ok(
                dossierService.processDossier(
                        id,
                        statut,
                        request.getCommentaire()
                )
        );
    }


    @GetMapping("/recherche")
    public ResponseEntity<DossierDetailsResponse>
    rechercher(

            @RequestParam String reference
    ){

        return ResponseEntity.ok(
                dossierService.findByReference(
                        reference
                )
        );
    }

}


@Data
@NoArgsConstructor
@AllArgsConstructor
class StatutRequest{

    private String statut;

    private String commentaire;

}