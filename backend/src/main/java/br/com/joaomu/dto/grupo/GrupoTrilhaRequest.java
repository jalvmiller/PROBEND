package br.com.joaomu.dto.grupo;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record GrupoTrilhaRequest(
        @NotNull(message = "O ID da trilha é obrigatório")
        Long trilhaId,
        LocalDateTime prazo
) {}
