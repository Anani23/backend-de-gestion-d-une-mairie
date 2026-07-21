package com.example.backend.controller.admin;

import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserResponse;
import com.example.backend.service.interfaces.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final IUserService userService;

    // ================= LISTE USERS =================
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    // ================= USER BY ID =================
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // ================= SEARCH USERS =================
    @GetMapping("/search")
    public ResponseEntity<List<UserResponse>> searchUsers(
            @RequestParam String query
    ) {
        return ResponseEntity.ok(userService.search(query));
    }

    // ================= CREATE USER (ADMIN ONLY) =================
    @PostMapping("/create")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.adminCreateUser(request));
    }

    // ================= VALIDATE USER =================
    @PutMapping("/{id}/validate")
    public ResponseEntity<UserResponse> validateUser(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(userService.validateUser(id));
    }

    // ================= UPDATE ROLE =================
    @PatchMapping("/{id}/roles")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @RequestParam String role
    ) {
        return ResponseEntity.ok(userService.updateRole(id, role));
    }

    // ================= DELETE USER =================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id
    ) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ================= STATS =================
    @GetMapping("/stats/count")
    public ResponseEntity<Long> countUsers() {
        return ResponseEntity.ok(userService.countAll());
    }
}