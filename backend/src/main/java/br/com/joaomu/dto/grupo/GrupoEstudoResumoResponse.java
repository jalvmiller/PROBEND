package br.com.joaomu.dto.grupo;

import br.com.joaomu.dto.auth.AutorResumoResponse;
import br.com.joaomu.entity.grupo.GrupoEstudo;
import br.com.joaomu.entity.grupo.PapelGrupo;

import java.time.LocalDateTime;

public record GrupoEstudoResumoResponse(
        Long id,
        String nome,
        String descricao,
        String codigoConvite,
        AutorResumoResponse lider,
        PapelGrupo meuPapel,
        long totalMembros,
        long totalTrilhas,
        LocalDateTime criadoEm
) {
    public static GrupoEstudoResumoResponse fromEntity(
            GrupoEstudo g,
            PapelGrupo meuPapel,
            long totalMembros,
            long totalTrilhas) {
        return new GrupoEstudoResumoResponse(
                g.getId(),
                g.getNome(),
                g.getDescricao(),
                g.getCodigoConvite(),
                AutorResumoResponse.fromEntity(g.getLider()),
                meuPapel,
                totalMembros,
                totalTrilhas,
                g.getCriadoEm()
        );
    }
}
