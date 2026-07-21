package com.example.backend.repository;

import com.example.backend.entity.ServiceMunicipal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceMunicipalRepository extends JpaRepository<ServiceMunicipal, Long> {

    List<ServiceMunicipal> findByNomContainingIgnoreCase(String nom);
}