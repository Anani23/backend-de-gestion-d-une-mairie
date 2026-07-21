package com.example.backend.service.interfaces;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface ICategorieService {
    // Version pour le traitement avec fichier image
    CategorieResponse saveWithFile(CategorieRequest request, MultipartFile file);

    List<CategorieResponse> findAll();
    List<CategorieResponse> findTree(String type);
    CategorieResponse findById(Long id);
    void delete(Long id);
}