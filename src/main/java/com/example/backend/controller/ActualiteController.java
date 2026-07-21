package com.example.backend.controller;

import com.example.backend.entity.Actualite;
import com.example.backend.service.interfaces.IActualiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actualites")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ActualiteController {

    private final IActualiteService actualiteService;

    @GetMapping
    public ResponseEntity<List<Actualite>> getAll() {

        return ResponseEntity.ok(
                actualiteService.getAll()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Actualite> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                actualiteService.getById(id)
        );
    }

    @PostMapping
    public ResponseEntity<Actualite> create(
            @RequestBody Actualite actualite
    ) {

        return ResponseEntity.ok(
                actualiteService.save(actualite)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Actualite> update(
            @PathVariable Long id,
            @RequestBody Actualite actualite
    ) {

        return ResponseEntity.ok(
                actualiteService.update(id, actualite)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        actualiteService.delete(id);

        return ResponseEntity.noContent().build();
    }
}