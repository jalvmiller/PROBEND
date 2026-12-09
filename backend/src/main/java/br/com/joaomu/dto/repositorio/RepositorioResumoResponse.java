package br.com.joaomu.dto.repositorio;

import br.com.joaomu.dto.auth.AutorResumoResponse;
import br.com.joaomu.entity.repositorio.PapelRepositorio;
import br.com.joaomu.entity.repositorio.Repositorio;
import br.com.joaomu.entity.repositorio.VisibilidadeRepositorio;

import java.time.LocalDateTime;

public record RepositorioResumoResponse(
        Long id,
        String titulo,
        String descricao,
        String slug,
        VisibilidadeRepositorio visibilidade,
        String tokenCompartilhamento,
        AutorResumoResponse criador,
        PapelRepositorio meuPapel,
        long totalQuestoes,
        long totalTrilhas,
        long totalMembros,
        LocalDateTime criadoEm
) {
    public static RepositorioResumoResponse fromEntity(
            Repositorio r,
            PapelRepositorio meuPapel,
            long totalQuestoes,
            long totalTrilhas,
            long totalMembros) {
        String tokenVisivel = meuPapel != null ? r.getTokenCompartilhamento() : null;
        return new RepositorioResumoResponse(
                r.getId(),
                r.getTitulo(),
                r.getDescricao(),
                r.getSlug(),
                r.getVisibilidade(),
                tokenVisivel,
                AutorResumoResponse.fromEntity(r.getCriador()),
                meuPapel,
                totalQuestoes,
                totalTrilhas,
                totalMembros,
                r.getCriadoEm()
        );
    }
}
