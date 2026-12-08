package br.com.joaomu.dto.grupo;

public record GrupoProgressoTrilhaResponse(
        Long trilhaId,
        int concluidas,
        int total
) {}
