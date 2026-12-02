package com.project.os_manager.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlteracaoPropriaSenhaRequest(

        @NotBlank(message = "A Senha Atual é obrigatória")
        @Size(max = 72, message = "A Senha atual debe ter no máximo 72 caráctes")
        String senhaAtual,

        @NotBlank(message = "A Nova senha é obrigatória")
        @Size(min = 8, max = 72, message = "A nova senha deve ter entre 8 e 72 caracteres")
        String novaSenha
) {
}
