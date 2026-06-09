package com.example.inventario_institucional.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Configuración de CORS para permitir la comunicación con el Frontend en localhost:5173
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 2. Desactivar CSRF
                .csrf(AbstractHttpConfigurer::disable)
                // 3. Reglas de autorización
                .authorizeHttpRequests(auth -> auth
                // 1. Permitir acceso TOTAL a la documentación (Swagger + Webjars)
                .requestMatchers(
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/webjars/**"
                ).permitAll()

                // 2. Rutas públicas de autenticación y catálogos
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/api/v1/categorias/**").permitAll()

                // 3. Rutas protegidas (El orden importa: lo más específico primero)
                .requestMatchers(HttpMethod.GET, "/api/v1/activos/reporte").hasRole("ADMIN")
                .requestMatchers("/api/v1/activos/**").hasAnyRole("ADMIN", "USER")

                // 4. Todo lo demás requiere autenticación
                .anyRequest().authenticated()
        )
                // 4. Política de sesiones STATELESS
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // Permitir orígenes del Frontend (React/Vite y Angular)
        configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://localhost:4200"));
        // Permitir métodos necesarios
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Permitir todos los encabezados (importante para Authorization)
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}