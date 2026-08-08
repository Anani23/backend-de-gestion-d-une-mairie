package com.example.backend.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@CrossOrigin("*")
public class FileUploadController {

    // Chemin où les fichiers seront stockés
    private final String UPLOAD_DIR = "uploads/pdf/";

    @PostMapping("/upload-pdf")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // Créer le dossier s'il n'existe pas
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Générer un nom unique pour éviter les doublons
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);

            // Enregistrer le fichier
            Files.copy(file.getInputStream(), filePath);

            // Retourner le chemin (ou l'URL) pour le stocker en base de données
            return ResponseEntity.ok("/api/files/display/" + fileName);

        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Erreur lors de l'upload : " + e.getMessage());
        }
    }

    @GetMapping("/display/{fileName}")
    public ResponseEntity<Resource> displayFile(@PathVariable String fileName) {
        try {
            Path filePath = Paths.get(UPLOAD_DIR).resolve(fileName).normalize();

            // Empêche toute évasion du dossier d'upload (ex: ../../etc)
            if (!filePath.startsWith(Paths.get(UPLOAD_DIR).normalize())) {
                return ResponseEntity.badRequest().build();
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                // Repli sur les images d'exemple embarquees dans le jar (src/main/resources/seed-images) :
                // elles restent disponibles meme si le repertoire d'upload est vide (redemarrage avec un
                // mauvais repertoire courant, redeploiement qui reinitialise le volume ephemere, etc.).
                Resource seed = new ClassPathResource("seed-images/" + fileName);
                if (!seed.exists() || !seed.isReadable()) {
                    return ResponseEntity.notFound().build();
                }
                resource = seed;
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = guessContentTypeFromExtension(fileName);
            }

            return ResponseEntity.ok()
                    .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.inline().filename(fileName).build().toString())
                    .body(resource);

        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Files.probeContentType renvoie souvent null pour .webp/.jfif sur ce JVM,
    // donc on retombe sur l'extension plutot que de servir une image en PDF.
    private String guessContentTypeFromExtension(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".jfif")) return "image/jpeg";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return null;
    }
}