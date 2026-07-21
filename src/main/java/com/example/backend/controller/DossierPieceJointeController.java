package com.example.backend.controller;

import com.example.backend.entity.PieceJointe;
import com.example.backend.security.UserPrincipal;
import com.example.backend.service.interfaces.IDossierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Téléchargement des pièces jointes d'un dossier.
 * Accessible à tout utilisateur authentifié ; l'accès effectif est vérifié
 * dans le service (citoyen propriétaire du dossier, ou agent/admin).
 */
@RestController
@RequestMapping("/api/dossiers/pieces-jointes")
@RequiredArgsConstructor
public class DossierPieceJointeController {

    private final IDossierService dossierService;

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> telechargerPieceJointe(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal
    ) {

        boolean isStaff = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_AGENT")
                        || role.equals("ROLE_ADMIN")
                        || role.equals("ROLE_SUPER_ADMIN"));

        PieceJointe piece = dossierService.getPieceJointeForDownload(id, userPrincipal.getId(), isStaff);

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(
                    piece.getTypeDocument() != null ? piece.getTypeDocument() : "application/octet-stream"
            );
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        String filename = piece.getNom() != null ? piece.getNom() : ("piece-" + piece.getId());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(piece.getData());
    }
}
