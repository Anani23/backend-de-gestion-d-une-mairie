package com.example.backend.service.interfaces;

import com.example.backend.dto.request.CategorieRequest;
import com.example.backend.dto.response.CategorieResponse;
import java.util.List;

public interface ICategorieService {
    CategorieResponse save(CategorieRequest request);
    List<CategorieResponse> findAll();
    List<CategorieResponse> findByType(String type);
    List<CategorieResponse> findRootByType(String type);
    CategorieResponse findById(Long id);
    void delete(Long id);
}
