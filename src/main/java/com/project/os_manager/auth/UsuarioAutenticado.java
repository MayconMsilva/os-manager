package com.project.os_manager.auth;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Set;

public record UsuarioAutenticado(
        Long id,
        String email,
        Set<String> perfis
) {
    public static UsuarioAutenticado de(Jwt jwt){
        Number uid = jwt.getClaim("uid");
        return new UsuarioAutenticado(
                uid.longValue(),
                jwt.getSubject(),
                Set.copyOf(jwt.getClaimAsStringList("roles"))
        );
    }

    public boolean isAdmin(){
        return perfis.contains("ADMIN");
    }

    public boolean isTecnico(){
        return perfis.contains("TECNICO");
    }
}
