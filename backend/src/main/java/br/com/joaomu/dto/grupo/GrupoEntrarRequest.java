package br.com.joaomu.dto.grupo;

import jakarta.validation.constraints.NotBlank;

public record GrupoEntrarRequest(
        @NotBlank(message = "O código de convite é obrigatório")
        String codigoConvite
) {}
