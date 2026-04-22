package com.example.backend.controller.admin;

import com.example.backend.dto.response.UserResponse;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.service.interfaces.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 4.2 Contrôle d'accès et Gestion des Utilisateurs (Admin, Agent, Citoyen)
 */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final IUserService userService;

    // --- CONSULTATION ---

    /**
     * Liste de tous les comptes (Audit et administration)
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    /**
     * Consulter un utilisateur spécifique
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    /**
     * Rechercher un utilisateur par email ou nom
     */
    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsers(@RequestParam String query) {
        return ResponseEntity.ok(userService.search(query));
    }

    // --- ACTIONS ADMINISTRATIVES ---

    /**
     * Création de comptes (Spécialement pour les Agents de la mairie)
     */
    @PostMapping("/create")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.adminCreateUser(request));
    }

    /**
     * Modifier le rôle d'un utilisateur (ex: promouvoir un Citoyen en Agent)
     */
    @PatchMapping("/{id}/roles") // Utilisation de Patch car on ne modifie qu'un champ
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role) {
        return ResponseEntity.ok(userService.updateRole(id, role));
    }

    /**
     * Bannir ou supprimer définitivement un compte
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Statistiques utilisateurs pour le dashboard
     */
    @GetMapping("/stats/count")
    public ResponseEntity<Long> countUsers() {
        return ResponseEntity.ok(userService.countAll());
    }
}