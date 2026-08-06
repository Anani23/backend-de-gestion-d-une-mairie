package com.example.backend.service.interfaces;

import com.example.backend.dto.request.BienRequest;
import com.example.backend.dto.response.BienResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IBienService {

    List<BienResponse> findAllAvailable();

    BienResponse findById(Long id);

    List<BienResponse> findByCategorie(Long categorieId);

    List<BienResponse> searchByName(String query);

    BienResponse save(BienRequest request, MultipartFile file);

    BienResponse update(Long id, BienRequest request, MultipartFile file);

    void updateAvailability(Long id, boolean disponible);

    void delete(Long id);

    long countAll();
}