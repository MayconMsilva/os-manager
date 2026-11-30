package com.project.os_manager.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "O E-mail é obrigatório")
        @Size(max = 50, message = "O E-mail deve ter no máximo 50 carácteres")
        String email,

        @NotBlank(message = "A Senha é obrigatória")
        @Size(max = 50, message = "A Senha deve ter no máximo 50 carácteres")
        String senha
) {
}
