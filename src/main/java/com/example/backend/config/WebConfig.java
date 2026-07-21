package com.example.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Permet d'accéder aux fichiers via http://localhost:8080/api/files/display/nom_du_fichier.pdf
        registry.addResourceHandler("/api/files/display/**")
                .addResourceLocations("file:uploads/pdf/");
    }
}