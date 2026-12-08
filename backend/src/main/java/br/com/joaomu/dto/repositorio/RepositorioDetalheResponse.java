package br.com.joaomu.dto.repositorio;

import br.com.joaomu.dto.auth.AutorResumoResponse;
import br.com.joaomu.dto.questao.QuestaoResponse;
import br.com.joaomu.dto.trilha.TrilhaResponse;
import br.com.joaomu.entity.repositorio.PapelRepositorio;
import br.com.joaomu.entity.repositorio.Repositorio;
import br.com.joaomu.entity.repositorio.VisibilidadeRepositorio;

import java.time.LocalDateTime;
import java.util.List;

public record RepositorioDetalheResponse(
        Long id,
        String titulo,
        String descricao,
        String slug,
        VisibilidadeRepositorio visibilidade,
        String tokenCompartilhamento,
        AutorResumoResponse criador,
        PapelRepositorio meuPapel,
        LocalDateTime criadoEm,
        List<QuestaoResponse> questoes,
        List<TrilhaResponse> trilhas,
        List<RepositorioMembroResponse> membros
) {
    public static RepositorioDetalheResponse fromEntity(
            Repositorio r,
            PapelRepositorio meuPapel,
            List<QuestaoResponse> questoes,
            List<TrilhaResponse> trilhas,
            List<RepositorioMembroResponse> membros) {
        String tokenVisivel = meuPapel != null ? r.getTokenCompartilhamento() : null;
        return new RepositorioDetalheResponse(
                r.getId(),
                r.getTitulo(),
                r.getDescricao(),
                r.getSlug(),
                r.getVisibilidade(),
                tokenVisivel,
                AutorResumoResponse.fromEntity(r.getCriador()),
                meuPapel,
                r.getCriadoEm(),
                questoes,
                trilhas,
                membros
        );
    }
}
