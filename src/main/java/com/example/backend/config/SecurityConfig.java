package com.example.backend.config;

import com.example.backend.security.JwtAuthentificationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.Customizer;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthentificationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        // ==========================================================
                        // SÉCURITÉ CORS : Autorise les requêtes de pré-vérification
                        // ==========================================================
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ==========================================================
                        // ACCÈS PUBLICS (Sans Authentification)
                        // ==========================================================
                        .requestMatchers("/api/auth/**").permitAll()

                        // IMPORTANT : Autorise l'accès aux fichiers (images, PDF de services) pour l'affichage Angular
                        .requestMatchers(HttpMethod.GET, "/api/files/display/**").permitAll()

                        // Permet aux citoyens de voir les catégories (Arbres de biens/services)
                        // Note : couvre '/api/categories' et '/api/categories/quelque-chose'
                        .requestMatchers(HttpMethod.GET, "/api/categories", "/api/categories/**").permitAll()

                        // Permet de voir les détails des biens et services publics
                        .requestMatchers(HttpMethod.GET, "/api/admin/patrimoine/biens/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/admin/services-municipaux/**").permitAll()

                        // Espace Public - Exploration du patrimoine et catalogue des services (sans authentification)
                        .requestMatchers(HttpMethod.GET, "/api/publics/**").permitAll()

                        // La page Actualités est routée comme publique côté frontend (aucune garde de connexion) :
                        // la lecture doit donc l'être aussi côté API.
                        .requestMatchers(HttpMethod.GET, "/api/actualites", "/api/actualites/**").permitAll()

                        // Webhook CinetPay : appelé directement par les serveurs CinetPay (aucun JWT)
                        .requestMatchers(HttpMethod.POST, "/api/payments/webhook/cinetpay").permitAll()

                        // ==========================================================
                        // ESPACE CITOYEN
                        // ==========================================================
                        .requestMatchers("/api/citoyen/**").hasAuthority("ROLE_CITOYEN")

                        // ==========================================================
                        // ESPACE GESTION (Agent, Admin, Super Admin)
                        // ==========================================================

                        // Seuls les admins et agents peuvent créer/modifier/supprimer
                        // CORRECTION : Prise en compte de l'URL racine et des sous-chemins
                        .requestMatchers(HttpMethod.POST, "/api/categories", "/api/categories/**").hasAnyAuthority("ROLE_AGENT", "ROLE_ADMIN", "ROLE_SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categories", "/api/categories/**").hasAnyAuthority("ROLE_AGENT", "ROLE_ADMIN", "ROLE_SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories", "/api/categories/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPER_ADMIN")

                        // Routes générales par rôles
                        .requestMatchers("/api/agent/**").hasAnyAuthority("ROLE_AGENT", "ROLE_ADMIN", "ROLE_SUPER_ADMIN")
                        .requestMatchers("/api/admin/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_SUPER_ADMIN")
                        .requestMatchers("/api/super-admin/**").hasAuthority("ROLE_SUPER_ADMIN")

                        // ==========================================================
                        // PROTECTION PAR DÉFAUT
                        // ==========================================================
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}