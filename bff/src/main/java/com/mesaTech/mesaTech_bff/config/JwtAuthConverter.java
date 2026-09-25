package com.mesaTech.mesaTech_bff.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

public class JwtAuthConverter
        implements Converter<Jwt, JwtAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter scopesConverter =
            new JwtGrantedAuthoritiesConverter();

    @Override
    public JwtAuthenticationToken convert(Jwt jwt) {

        List<GrantedAuthority> authorities =
                new ArrayList<>();

        // Scopes:
        // accesos_usuarios -> SCOPE_accesos_usuarios
        Collection<GrantedAuthority> scopes =
                scopesConverter.convert(jwt);

        if (scopes != null) {
            authorities.addAll(scopes);
        }

        // App Roles de Microsoft Entra:
        // ROL_CLIENTE
        // ROL_OPERADOR
        // ROL_ADMIN
        List<String> roles =
                jwt.getClaimAsStringList("roles");

        if (roles != null) {
            roles.forEach(role ->
                authorities.add(
                    new SimpleGrantedAuthority(role)
                )
            );
        }

        return new JwtAuthenticationToken(
            jwt,
            authorities
        );
    }
}