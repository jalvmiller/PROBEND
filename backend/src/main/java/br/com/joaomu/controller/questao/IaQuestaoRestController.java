package br.com.joaomu.controller.questao;

import br.com.joaomu.dto.questao.IaCriarRequest;
import br.com.joaomu.dto.questao.IaQuestaoGeradaDto;
import br.com.joaomu.dto.questao.IaSugerirRequest;
import br.com.joaomu.dto.questao.QuestaoResponse;
import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.service.integration.GeminiService;
import br.com.joaomu.service.questao.QuestaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// RestController especializado nas funcionalidades de IA (Gemini) para Questões.
// Guardrail arquitetural: este controller nunca desserializa JSON diretamente
// em entidades JPA; toda saída da IA passa obrigatoriamente por IaQuestaoGeradaDto.
@RestController
@RequestMapping("/questoes")
public class IaQuestaoRestController {

    private final GeminiService geminiService;
    private final QuestaoService questaoService;

    public IaQuestaoRestController(GeminiService geminiService, QuestaoService questaoService) {
        this.geminiService = geminiService;
        this.questaoService = questaoService;
    }

    // Retorna a sugestão/rascunho de questão gerado pela IA como DTO estruturado e validado
    // (não-persistente)
    @PostMapping("/ia-sugerir")
    public ResponseEntity<IaQuestaoGeradaDto> iaSugerir(@Valid @RequestBody IaSugerirRequest dto) {
        String prompt = dto.prompt();
        String rascunhoEnunciado = dto.rascunhoEnunciado() != null ? dto.rascunhoEnunciado() : "";
        IaQuestaoGeradaDto sugestao = geminiService.gerarSugestaoQuestao(prompt, rascunhoEnunciado);
        return ResponseEntity.ok(sugestao);
    }

    // Gera, valida via DTO e salva uma nova questão no banco a partir da ideia fornecida pela IA
    // (persistente)
    @PostMapping("/ia-criar-total")
    public ResponseEntity<QuestaoResponse> iaCriarTotal(@Valid @RequestBody IaCriarRequest dto) {
        IaQuestaoGeradaDto sugestao = geminiService.gerarSugestaoQuestao(dto.prompt(), "");
        Questao questao = sugestao.toEntity();
        Questao salva = questaoService.validarQuestao(questao);
        return ResponseEntity.status(HttpStatus.CREATED).body(QuestaoResponse.fromEntity(salva));
    }
}
