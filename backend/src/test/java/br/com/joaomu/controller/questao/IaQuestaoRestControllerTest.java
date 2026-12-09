package br.com.joaomu.controller.questao;

import br.com.joaomu.config.GlobalExceptionHandler;
import br.com.joaomu.dto.questao.IaCriarRequest;
import br.com.joaomu.dto.questao.IaQuestaoGeradaDto;
import br.com.joaomu.dto.questao.IaSugerirRequest;
import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.service.integration.GeminiService;
import br.com.joaomu.service.questao.QuestaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class IaQuestaoRestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GeminiService geminiService;

    @Mock
    private QuestaoService questaoService;

    @InjectMocks
    private IaQuestaoRestController controller;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private IaQuestaoGeradaDto dtoPadrao;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();

        dtoPadrao = new IaQuestaoGeradaDto(
                "Calcule $\\int_0^1 x^2 dx$.",
                "Matemática",
                "Integrais",
                1,
                "Gerado por Gemini",
                "",
                "");
    }

    @Test
    void deveRetornarSugestaoEstruturadaComSucesso() throws Exception {
        // Arrange
        when(geminiService.gerarSugestaoQuestao("Questão de integral definida", ""))
                .thenReturn(dtoPadrao);

        IaSugerirRequest request = new IaSugerirRequest("Questão de integral definida", "");

        // Act & Assert
        mockMvc.perform(post("/questoes/ia-sugerir")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enunciado").value("Calcule $\\int_0^1 x^2 dx$."))
                .andExpect(jsonPath("$.materia").value("Matemática"))
                .andExpect(jsonPath("$.assunto").value("Integrais"))
                .andExpect(jsonPath("$.dificuldade").value(1))
                .andExpect(jsonPath("$.fonte").value("Gerado por Gemini"));

        verify(questaoService, never()).validarQuestao(any());
    }

    @Test
    void deveCriarQuestaoComIaUsandoConversaoSeguraDeDtoParaEntidade() throws Exception {
        // Arrange
        when(geminiService.gerarSugestaoQuestao("Questão de integral definida", ""))
                .thenReturn(dtoPadrao);

        Questao questaoSalva = dtoPadrao.toEntity();
        questaoSalva.setId(42L);
        when(questaoService.validarQuestao(any(Questao.class))).thenReturn(questaoSalva);

        IaCriarRequest request = new IaCriarRequest("Questão de integral definida");

        // Act & Assert
        mockMvc.perform(post("/questoes/ia-criar-total")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.materia").value("Matemática"))
                .andExpect(jsonPath("$.dificuldade").value(1));

        // Verifica o guardrail: a entidade enviada ao service foi construída limpa via DTO
        ArgumentCaptor<Questao> captor = ArgumentCaptor.forClass(Questao.class);
        verify(questaoService, times(1)).validarQuestao(captor.capture());
        Questao enviada = captor.getValue();
        assertNull(enviada.getId());
        assertNull(enviada.getAutor());
        assertFalse(enviada.isSeederContent());
        assertFalse(enviada.isSolucionada());
        assertEquals("Matemática", enviada.getMateria());
    }

    @Test
    void deveBloquearPersistenciaQuandoSaidaDaIaViolarContrato() throws Exception {
        // Arrange
        when(geminiService.gerarSugestaoQuestao("Prompt malicioso", ""))
                .thenThrow(new IllegalStateException("A resposta da IA violou o contrato estruturado esperado"));

        IaCriarRequest request = new IaCriarRequest("Prompt malicioso");

        // Act & Assert
        mockMvc.perform(post("/questoes/ia-criar-total")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Operação inválida"));

        verify(questaoService, never()).validarQuestao(any());
    }
}
