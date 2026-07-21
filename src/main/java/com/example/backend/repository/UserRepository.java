package com.example.backend.repository;

import com.example.backend.entity.User;
import com.example.backend.entity.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // ✅ CORRECTION : Ajout de la méthode de recherche pour le dashboard Admin
    List<User> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);

    List<User> findByRoleIn(List<RoleType> roles);
}