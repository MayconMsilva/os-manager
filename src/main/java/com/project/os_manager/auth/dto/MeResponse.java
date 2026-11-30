package com.project.os_manager.auth.dto;

import java.util.List;

public record MeResponse(
        Long id,
        String nome,
        String email,
        List<String> perfis
) {
}
