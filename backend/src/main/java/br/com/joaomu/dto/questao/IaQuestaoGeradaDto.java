package br.com.joaomu.dto.questao;

import br.com.joaomu.entity.questao.Questao;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de saída estruturada gerada pela IA (Gemini Structured Outputs).
 *
 * Atua como guardrail entre o JSON retornado pelo LLM e o domínio JPA:
 * - Expõe exclusivamente os 7 campos de conteúdo que a IA tem permissão de preencher.
 * - Rejeita propriedades desconhecidas (ignoreUnknown = false), bloqueando tentativas
 *   de Prompt Injection / Mass Assignment em campos internos da entidade Questao
 *   (como id, autor, seederContent, upvotes, solucionada, imagemUrl ou anexoPdfUrl).
 * - Garante validação de contrato via Jakarta Bean Validation antes da conversão para entidade.
 */
@JsonIgnoreProperties(ignoreUnknown = false)
public record IaQuestaoGeradaDto(
        @NotBlank(message = "O enunciado gerado pela IA é obrigatório")
        String enunciado,

        @NotBlank(message = "A matéria gerada pela IA é obrigatória")
        String materia,

        String assunto,

        @NotNull(message = "A dificuldade gerada pela IA é obrigatória")
        @Min(value = 0, message = "Dificuldade mínima é 0 (Fácil)")
        @Max(value = 2, message = "Dificuldade máxima é 2 (Difícil)")
        Integer dificuldade,

        String fonte,

        String trechoCodigo,

        String linguagemCodigo
) {
    /**
     * Converte o DTO validado para uma nova entidade Questao de forma explícita e segura.
     * Campos sensíveis (id, autor, seederContent, upvotes, solucionada) nunca são preenchidos aqui.
     */
    public Questao toEntity() {
        Questao questao = new Questao();
        questao.setEnunciado(this.enunciado);
        questao.setMateria(this.materia);
        questao.setAssunto(this.assunto);
        questao.setDificuldade(this.dificuldade);
        questao.setFonte(this.fonte);
        questao.setTrechoCodigo(this.trechoCodigo);
        questao.setLinguagemCodigo(this.linguagemCodigo);
        return questao;
    }
}
