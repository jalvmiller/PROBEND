package br.com.joaomu.dto.repositorio;

import br.com.joaomu.entity.repositorio.VisibilidadeRepositorio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RepositorioRequest(
        @NotBlank(message = "O título do repositório é obrigatório")
        @Size(max = 180, message = "O título deve ter no máximo 180 caracteres")
        String titulo,
        String descricao,
        VisibilidadeRepositorio visibilidade
) {}
