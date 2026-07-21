package com.example.backend.controller.admin;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import com.example.backend.service.interfaces.IBienService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/patrimoine")
@RequiredArgsConstructor
public class AdminBienController {

    private final IBienService bienService;

    @GetMapping("/biens")
    public ResponseEntity<List<BienResponse>> getAllBiens() {

        return ResponseEntity.ok(
                bienService.findAllAvailable()
        );
    }

    @GetMapping("/biens/{id}")
    public ResponseEntity<BienResponse> getBienById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                bienService.findById(id)
        );
    }

    @GetMapping("/biens/categorie/{categorieId}")
    public ResponseEntity<List<BienResponse>> getBiensByCategorie(
            @PathVariable Long categorieId
    ) {

        return ResponseEntity.ok(
                bienService.findByCategorie(categorieId)
        );
    }

    @GetMapping("/biens/search")
    public ResponseEntity<List<BienResponse>> searchBiens(
            @RequestParam String query
    ) {

        return ResponseEntity.ok(
                bienService.searchByName(query)
        );
    }

    @PostMapping("/biens")
    public ResponseEntity<BienResponse> addBien(
            @Valid @RequestBody BienRequest request
    ) {

        return ResponseEntity.ok(
                bienService.save(request)
        );
    }

    @PutMapping("/biens/{id}")
    public ResponseEntity<BienResponse> updateBien(
            @PathVariable Long id,
            @Valid @RequestBody BienRequest request
    ) {

        return ResponseEntity.ok(
                bienService.update(id, request)
        );
    }

    @PatchMapping("/biens/{id}/disponibilite")
    public ResponseEntity<Void> toggleDisponibilite(
            @PathVariable Long id,
            @RequestParam boolean disponible
    ) {

        bienService.updateAvailability(id, disponible);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/biens/{id}")
    public ResponseEntity<Void> deleteBien(
            @PathVariable Long id
    ) {

        bienService.delete(id);

        return ResponseEntity.noContent().build();
    }
}