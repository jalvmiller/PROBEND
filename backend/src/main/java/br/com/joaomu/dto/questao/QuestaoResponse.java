package br.com.joaomu.dto.questao;

import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.dto.auth.AutorResumoResponse;
import java.time.LocalDateTime;

/**
 * DTO de resposta pública para Questões.
 * O campo 'id' identifica a Questão na URL pública e em ações do React.
 * O autor é transportado exclusivamente via AutorResumoResponse,
 * sem vazar e-mail, senha, roles ou ID de usuário.
 */
public record QuestaoResponse(
        Long id,
        String enunciado,
        String imagemUrl,
        String anexoPdfUrl,
        String materia,
        String assunto,
        Integer dificuldade,
        String fonte,
        String trechoCodigo,
        String linguagemCodigo,
        Boolean solucionada,
        Long resolucaoAceitaId,
        LocalDateTime dataInsercao,
        Integer upvotes,
        Integer numeroResolucoes,
        boolean seederContent,
        AutorResumoResponse autor) {

    public static QuestaoResponse fromEntity(Questao q) {
        if (q == null) {
            return null;
        }

        return new QuestaoResponse(
                q.getId(),
                q.getEnunciado(),
                q.getImagemUrl(),
                q.getAnexoPdfUrl(),
                q.getMateria(),
                q.getAssunto(),
                q.getDificuldade(),
                q.getFonte(),
                q.getTrechoCodigo(),
                q.getLinguagemCodigo(),
                q.isSolucionada(),
                q.getResolucaoAceitaId(),
                q.getDataInsercao(),
                q.getUpvotes(),
                q.getNumeroResolucoes(),
                q.isSeederContent(),
                AutorResumoResponse.fromEntity(q.getAutor()));
    }
}
