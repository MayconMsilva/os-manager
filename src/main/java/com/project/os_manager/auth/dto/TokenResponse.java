package com.project.os_manager.auth.dto;

public record TokenResponse(
        String accessToken,
        String tipo,
        long expiraEmSegundos
) {
}
