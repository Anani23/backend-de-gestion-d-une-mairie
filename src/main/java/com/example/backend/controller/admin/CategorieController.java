package com.example.backend.controller.admin;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.service.interfaces.ICategorieService;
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
    public ResponseEntity<CategorieResponse> create(@RequestBody CategorieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categorieService.save(request));
    }

    @GetMapping
    public ResponseEntity<List<CategorieResponse>> getAll() {
        return ResponseEntity.ok(categorieService.findAll());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<CategorieResponse>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(categorieService.findRootByType(type));
    }

    @GetMapping("/biens")
    public ResponseEntity<List<CategorieResponse>> getBiens() {
        return ResponseEntity.ok(categorieService.findRootByType("BIEN"));
    }

    @GetMapping("/services")
    public ResponseEntity<List<CategorieResponse>> getServices() {
        return ResponseEntity.ok(categorieService.findRootByType("SERVICE"));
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
