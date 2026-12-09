package br.com.joaomu.service.integration;

import br.com.joaomu.dto.questao.IaQuestaoGeradaDto;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeminiServiceTest {

    private LocalValidatorFactoryBean validatorFactory;
    private GeminiService geminiService;

    @BeforeEach
    void setUp() {
        validatorFactory = new LocalValidatorFactoryBean();
        validatorFactory.afterPropertiesSet();
        geminiService = new GeminiService(validatorFactory);
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }

    @Test
    @SuppressWarnings("unchecked")
    void deveIncluirResponseSchemaNoRequestBodyParaStructuredOutputs() {
        // Act
        Map<String, Object> body = geminiService.construirRequestBody("Crie uma questão de Derivadas");

        // Assert
        Map<String, Object> generationConfig = (Map<String, Object>) body.get("generationConfig");
        assertNotNull(generationConfig);
        assertEquals("application/json", generationConfig.get("responseMimeType"));

        Map<String, Object> responseSchema = (Map<String, Object>) generationConfig.get("responseSchema");
        assertNotNull(responseSchema);
        assertEquals("OBJECT", responseSchema.get("type"));

        Map<String, Object> properties = (Map<String, Object>) responseSchema.get("properties");
        assertEquals(7, properties.size());
        assertTrue(properties.containsKey("enunciado"));
        assertTrue(properties.containsKey("materia"));
        assertTrue(properties.containsKey("assunto"));
        assertTrue(properties.containsKey("dificuldade"));
        assertTrue(properties.containsKey("fonte"));
        assertTrue(properties.containsKey("trechoCodigo"));
        assertTrue(properties.containsKey("linguagemCodigo"));

        // Garante que campos internos da entidade JPA jamais façam parte do schema da IA
        assertFalse(properties.containsKey("id"));
        assertFalse(properties.containsKey("autor"));
        assertFalse(properties.containsKey("seederContent"));
        assertFalse(properties.containsKey("upvotes"));
        assertFalse(properties.containsKey("solucionada"));

        List<String> required = (List<String>) responseSchema.get("required");
        assertEquals(7, required.size());
    }

    @Test
    void deveParsearEValidarSaidaValidaComSucesso() {
        // Arrange
        String jsonValido = """
                ```json
                {
                  "enunciado": "Calcule a derivada de $f(x) = x^3 + 2x$.",
                  "materia": "Matemática",
                  "assunto": "Derivadas",
                  "dificuldade": 1,
                  "fonte": "Gerado por Gemini",
                  "trechoCodigo": "",
                  "linguagemCodigo": ""
                }
                ```
                """;

        // Act
        IaQuestaoGeradaDto dto = geminiService.parsearEValidarSaidaIa(jsonValido);

        // Assert
        assertEquals("Calcule a derivada de $f(x) = x^3 + 2x$.", dto.enunciado());
        assertEquals("Matemática", dto.materia());
        assertEquals("Derivadas", dto.assunto());
        assertEquals(1, dto.dificuldade());
        assertEquals("Gerado por Gemini", dto.fonte());
    }

    @Test
    void deveRejeitarJsonComCamposDeEntidadeJpaInjetados() {
        // Arrange: simula tentativa de Prompt Injection / Mass Assignment
        String jsonMalicioso = """
                {
                  "id": 999,
                  "seederContent": true,
                  "enunciado": "Qual a complexidade do Merge Sort?",
                  "materia": "Algoritmos",
                  "assunto": "Ordenação",
                  "dificuldade": 1,
                  "fonte": "Gerado por Gemini",
                  "trechoCodigo": "",
                  "linguagemCodigo": ""
                }
                """;

        // Act & Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> geminiService.parsearEValidarSaidaIa(jsonMalicioso));
        assertTrue(ex.getMessage().contains("violou o contrato estruturado"));
    }

    @Test
    void deveRejeitarJsonComDificuldadeForaDoIntervaloPermitido() {
        // Arrange
        String jsonDificuldadeInvalida = """
                {
                  "enunciado": "Enunciado válido",
                  "materia": "Java",
                  "assunto": "Streams",
                  "dificuldade": 5,
                  "fonte": "Gerado por Gemini",
                  "trechoCodigo": "",
                  "linguagemCodigo": ""
                }
                """;

        // Act & Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> geminiService.parsearEValidarSaidaIa(jsonDificuldadeInvalida));
        assertTrue(ex.getMessage().contains("dificuldade"));
    }

    @Test
    void deveRejeitarQuestaoDificilSemFontePreenchida() {
        // Arrange
        String jsonDificilSemFonte = """
                {
                  "enunciado": "Demonstre o Teorema de Gödel.",
                  "materia": "Lógica",
                  "assunto": "Incompletude",
                  "dificuldade": 2,
                  "fonte": "   ",
                  "trechoCodigo": "",
                  "linguagemCodigo": ""
                }
                """;

        // Act & Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> geminiService.parsearEValidarSaidaIa(jsonDificilSemFonte));
        assertTrue(ex.getMessage().contains("dificuldade 2 exigem fonte"));
    }
}
