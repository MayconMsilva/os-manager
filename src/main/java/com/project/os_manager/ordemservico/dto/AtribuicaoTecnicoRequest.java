package com.project.os_manager.ordemservico.dto;

import jakarta.validation.constraints.NotNull;

public record AtribuicaoTecnicoRequest(
        @NotNull(message = "O Técnico é obrigatório")
        Long tecnicoId
) {
}
