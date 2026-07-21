package com.example.backend.controller.admin;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import com.example.backend.service.interfaces.ICategorieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CategorieController {

    private final ICategorieService service;
    private final ObjectMapper objectMapper;

    @GetMapping("/tree")
    public List<CategorieResponse> tree(@RequestParam(required = false) String type) {
        return service.findTree(type);
    }

    @GetMapping("/{id}")
    public CategorieResponse getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping(consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public CategorieResponse create(
            @RequestPart("categorie") String categorieJson,
            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        CategorieRequest req = objectMapper.readValue(categorieJson, CategorieRequest.class);
        return service.saveWithFile(req, file);
    }

    @PutMapping(value = "/{id}", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public CategorieResponse update(
            @PathVariable Long id,
            @RequestPart("categorie") String categorieJson,
            @RequestPart(value = "file", required = false) MultipartFile file) throws IOException {
        CategorieRequest req = objectMapper.readValue(categorieJson, CategorieRequest.class);
        req.setId(id);
        return service.saveWithFile(req, file);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}