package com.example.backend.config;

import com.example.backend.entity.User;
import com.example.backend.entity.enums.RoleType;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run( String... args) {
        if (userRepository.findByEmail("admin@lome.tg").isEmpty()) {
            User admin = User.builder()
                    .nom("ADMIN")
                    .prenom("Super")
                    .email("admin@lome.tg")
                    .password(passwordEncoder.encode("admin123"))
                    .role(RoleType.ROLE_ADMIN)
                    .enabled(true) // Crucial : Il doit être actif pour se connecter
                    .build();

            userRepository.save(admin);
            System.out.println(">>> Super Admin créé avec succès (admin@lome.tg / admin123)");
        }
    }
}
