package br.com.joaomu.dto.grupo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GrupoEstudoRequest(
        @NotBlank(message = "O nome do grupo de estudo é obrigatório")
        @Size(max = 180, message = "O nome deve ter no máximo 180 caracteres")
        String nome,
        String descricao
) {}
