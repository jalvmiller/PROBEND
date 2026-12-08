package br.com.joaomu.dto.repositorio;

import br.com.joaomu.entity.repositorio.PapelRepositorio;
import jakarta.validation.constraints.NotBlank;

public record RepositorioMembroRequest(
        @NotBlank(message = "O username do usuário é obrigatório")
        String username,
        PapelRepositorio papel
) {}
