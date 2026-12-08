package br.com.joaomu.dto.grupo;

import br.com.joaomu.dto.auth.AutorResumoResponse;
import br.com.joaomu.entity.grupo.GrupoEstudo;
import br.com.joaomu.entity.grupo.PapelGrupo;

import java.time.LocalDateTime;
import java.util.List;

public record GrupoEstudoDetalheResponse(
        Long id,
        String nome,
        String descricao,
        String codigoConvite,
        AutorResumoResponse lider,
        PapelGrupo meuPapel,
        LocalDateTime criadoEm,
        List<GrupoMembroResponse> membros,
        List<GrupoTrilhaResponse> trilhas
) {
    public static GrupoEstudoDetalheResponse fromEntity(
            GrupoEstudo g,
            PapelGrupo meuPapel,
            List<GrupoMembroResponse> membros,
            List<GrupoTrilhaResponse> trilhas) {
        return new GrupoEstudoDetalheResponse(
                g.getId(),
                g.getNome(),
                g.getDescricao(),
                g.getCodigoConvite(),
                AutorResumoResponse.fromEntity(g.getLider()),
                meuPapel,
                g.getCriadoEm(),
                membros,
                trilhas
        );
    }
}
