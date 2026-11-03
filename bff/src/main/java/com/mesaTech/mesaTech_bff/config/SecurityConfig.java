
package com.mesaTech.mesaTech_bff.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Habilitar CORS
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // ==================================
                        // PERMITIR PREFLIGHT CORS
                        // ==================================
                        .requestMatchers(
                                HttpMethod.OPTIONS, "/**"
                        ).permitAll()

                        // ==================================
                        // CATALOGO - CONSULTAS
                        // ==================================
                        .requestMatchers(
                                HttpMethod.GET,
                                "/v1/catalogo",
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

                        // ==================================
                        // CATALOGO - ADMINISTRADOR
                        // ==================================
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

                        // ==================================
                        // SOLICITUDES
                        // ==================================
                        .requestMatchers(
                                HttpMethod.POST,
                                "/v1/solicitudes"
                        )
                        .hasAnyAuthority(
                                "ROL_CLIENTE",
                                "ROL_OPERADOR",
                                "ROL_ADMIN"
                        )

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

                        .requestMatchers(
                                HttpMethod.GET,
                                "/v1/solicitudes",
                                "/v1/solicitudes/*"
                        )
                        .hasAnyAuthority(
                                "ROL_OPERADOR",
                                "ROL_ADMIN"
                        )

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/v1/solicitudes/*/estado"
                        )
                        .hasAnyAuthority(
                                "ROL_OPERADOR",
                                "ROL_ADMIN"
                        )

                        // ==================================
                        // VERSION 2
                        // ==================================
                        .requestMatchers(
                                HttpMethod.GET,
                                "/v2/solicitudes/*"
                        )
                        .hasAnyAuthority(
                                "ROL_OPERADOR",
                                "ROL_ADMIN"
                        )

                        // Resto de endpoints protegidos
                        .anyRequest().authenticated()
                )

                // Autenticacion mediante JWT
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        new JwtAuthConverter()
                                )
                        )
                );

        return http.build();
    }

    // ==========================================
    // CONFIGURACION CORS DEL BFF
    // ==========================================
    @Bean
    UrlBasedCorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        // Frontend React ejecutado localmente
        config.setAllowedOrigins(
                List.of("http://localhost:3000")
        );

        // Metodos HTTP permitidos
        config.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
        );

        // Encabezados permitidos
        config.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                config
        );

        return source;
    }
}
