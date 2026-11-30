package com.mesaTech.mesaTech_bff.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:3000}") List<String> origins) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setMaxAge(300L);
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/v1/**", cors);
        source.registerCorsConfiguration("/v2/**", cors);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .cors(org.springframework.security.config.Customizer.withDefaults())
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.OPTIONS, "/v1/**", "/v2/**").permitAll()

                // =========================
                // CATÁLOGO - CONSULTA
                // Cliente / Operador / Admin
                // =========================

                .requestMatchers(
                    HttpMethod.GET,
                    "/v1/catalogo"
                )
                .hasAnyAuthority(
                    "ROL_CLIENTE",
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                .requestMatchers(
                    HttpMethod.GET,
                    "/v1/catalogo/categorias",
                    "/v1/catalogo/categorias/*",
                    "/v1/catalogo/prioridades",
                    "/v1/catalogo/prioridades/*"
                )
                .hasAnyAuthority(
                    "ROL_CLIENTE",
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // =========================
                // CATÁLOGO - ADMIN
                // =========================

                .requestMatchers(
                    HttpMethod.POST,
                    "/v1/catalogo/categorias",
                    "/v1/catalogo/prioridades"
                )
                .hasAuthority("ROL_ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/v1/catalogo/categorias/*",
                    "/v1/catalogo/prioridades/*"
                )
                .hasAuthority("ROL_ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/v1/catalogo/categorias/*",
                    "/v1/catalogo/prioridades/*"
                )
                .hasAuthority("ROL_ADMIN")

                // =========================
                // SOLICITUDES
                // =========================

                // Crear solicitud
                .requestMatchers(
                    HttpMethod.POST,
                    "/v1/solicitudes"
                )
                .hasAnyAuthority(
                    "ROL_CLIENTE",
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // Ver solicitudes propias
                .requestMatchers(
                    HttpMethod.GET,
                    "/v1/solicitudes/mias",
                    "/v1/solicitudes/categorias"
                )
                .hasAnyAuthority(
                    "ROL_CLIENTE",
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // Ver todas
                .requestMatchers(
                    HttpMethod.GET,
                    "/v1/solicitudes"
                )
                .hasAnyAuthority(
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // Ver solicitud por ID
                .requestMatchers(
                    HttpMethod.GET,
                    "/v1/solicitudes/*"
                )
                .hasAnyAuthority(
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // IMPORTANTE:
                // tu Controller usa PUT, no PATCH
                .requestMatchers(
                    HttpMethod.PUT,
                    "/v1/solicitudes/*/estado"
                )
                .hasAnyAuthority(
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // =========================
                // VERSION 2
                // =========================

                .requestMatchers(
                    HttpMethod.GET,
                    "/v2/solicitudes/*"
                )
                .hasAnyAuthority(
                    "ROL_OPERADOR",
                    "ROL_ADMIN"
                )

                // Todo lo demás requiere token válido
                .anyRequest()
                .authenticated()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        new JwtAuthConverter()
                    )
                )
            );

        return http.build();
    }
}
