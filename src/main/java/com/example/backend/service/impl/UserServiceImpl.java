package com.example.backend.service.impl;

import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserResponse;
import com.example.backend.entity.User;
import com.example.backend.entity.enums.RoleType;
import com.example.backend.exception.BadRequestException;
import com.example.backend.mapper.UserMapper;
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
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Long countAll() {
        return userRepository.count();
    }

    @Override
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse findById( Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouvé"));
    }

    @Override
    public UserResponse findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouvé avec l'email : " + email));
    }

    @Override
    public List<UserResponse> search(String query) {
        return userRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(query, query)
                .stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse validateUser( Long id) {
         User user = userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouvé"));
        user.setEnabled(true);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse adminCreateUser( RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email déjà utilisé");
        }
         User user = User.builder()
                .nom(request.nom())
                .prenom(request.prenom())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .telephone(request.telephone())
                .role(RoleType.valueOf(request.role()))
                .enabled(true)
                .build();
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateRole( Long id,  String role) {
         User user = userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));
        user.setRole(RoleType.valueOf(role));
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void delete( Long id) {
        userRepository.deleteById(id);
    }
}
