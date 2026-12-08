package br.com.joaomu.dto.grupo;

import br.com.joaomu.dto.trilha.TrilhaResponse;
import br.com.joaomu.entity.grupo.GrupoTrilha;

import java.time.LocalDateTime;

public record GrupoTrilhaResponse(
        Long id,
        Long trilhaId,
        String titulo,
        String descricao,
        String materiaPrincipal,
        int totalQuestoes,
        LocalDateTime prazo,
        LocalDateTime atribuidaEm
) {
    public static GrupoTrilhaResponse fromEntity(GrupoTrilha gt) {
        TrilhaResponse trilhaDto = TrilhaResponse.fromEntity(gt.getTrilha(), null);
        return new GrupoTrilhaResponse(
                gt.getId(),
                gt.getTrilha().getId(),
                gt.getTrilha().getTitulo(),
                gt.getTrilha().getDescricao(),
                trilhaDto != null ? trilhaDto.materiaPrincipal() : null,
                trilhaDto != null ? trilhaDto.totalQuestoes() : 0,
                gt.getPrazo(),
                gt.getAtribuidaEm()
        );
    }
}
