// ServiceMunicipalRepository.java
package com.example.backend.repository;
import com.example.backend.entity.ServiceMunicipal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceMunicipalRepository extends JpaRepository<ServiceMunicipal, Long> {
}