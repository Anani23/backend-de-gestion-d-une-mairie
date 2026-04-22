package com.example.backend.service.impl;

import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserResponse;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.RoleType;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.interfaces.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé : " + email));
        return mapToResponse(user);
    }

    // ... autres méthodes (findAll, delete, etc.) ...

    @Override
    @Transactional
    public UserResponse adminCreateUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email déjà utilisé !");
        }
        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(parseRole(request.getRole()))
                .telephone(request.getTelephone())
                .build();
        return mapToResponse(userRepository.save(user));
    }

    private RoleType parseRole(String role) {
        String r = (role == null) ? "ROLE_CITOYEN" : role.toUpperCase();
        if (!r.startsWith("ROLE_")) r = "ROLE_" + r;
        return RoleType.valueOf(r);
    }

    private UserResponse mapToResponse(User user) {
        // Correction ici : On mappe tous les champs vers le Record
        return UserResponse.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .role(user.getRole().name())
                .build();
    }

    @Override public UserResponse findById(Long id) { return mapToResponse(userRepository.findById(id).orElseThrow()); }
    @Override public List<UserResponse> findAll() { return userRepository.findAll().stream().map(this::mapToResponse).toList(); }
    @Override public List<UserResponse> search(String q) { return findAll(); }
    @Override public UserResponse updateRole(Long id, String r) { User u = userRepository.findById(id).orElseThrow(); u.setRole(parseRole(r)); return mapToResponse(userRepository.save(u)); }
    @Override public void delete(Long id) { userRepository.deleteById(id); }
    @Override public long countAll() { return userRepository.count(); }
}