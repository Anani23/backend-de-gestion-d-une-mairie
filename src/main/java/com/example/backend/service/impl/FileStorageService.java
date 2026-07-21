package com.example.backend.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path root = Paths.get("uploads");

    public String save(MultipartFile file, String subFolder) {
        try {
            Path folder = root.resolve(subFolder);
            if (!Files.exists(folder)) Files.createDirectories(folder);

            String filename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), folder.resolve(filename));
            return subFolder + "/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Erreur de stockage : " + e.getMessage());
        }
    }
}
