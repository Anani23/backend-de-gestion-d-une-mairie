package com.example.backend.controller.admin;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.service.interfaces.ICategorieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategorieController {
    private final ICategorieService categorieService;

    @PostMapping
    public ResponseEntity<CategorieResponse> create(@Valid @RequestBody CategorieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categorieService.save(request));
    }

    @GetMapping
    public ResponseEntity<List<CategorieResponse>> getAll() {
        return ResponseEntity.ok(categorieService.findAll());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<CategorieResponse>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(categorieService.findByType(type));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategorieResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(categorieService.findById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categorieService.delete(id);
        return ResponseEntity.noContent().build();
    }
}