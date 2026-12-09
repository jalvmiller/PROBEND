package br.com.joaomu.service.integration;

import br.com.joaomu.dto.questao.IaQuestaoGeradaDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GeminiService {

	// Schema formal enviado no generationConfig.responseSchema da API do Gemini.
	// Ativa Structured Outputs (constrained decoding): o modelo fica restrito na
	// geração
	// de tokens a emitir exatamente estas 7 chaves e seus tipos esperados.
	private static final Map<String, Object> QUESTAO_RESPONSE_SCHEMA = criarSchemaQuestao();

	// Pega a API Key do arquivo application.properties via anotação
	@Value("${gemini.api.key:}")
	private String apiKey;

	// Pega o modelo do Gemini do arquivo application.properties via anotação
	@Value("${gemini.api.model:gemini-2.0-flash}")
	private String apiModel;

	// Inicializa o cliente HTTP com um timeout de 15 segundos, esse cliente é
	// padrão e vem da biblioteca java.net.http
	private final HttpClient httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(15))
			.build();

	// ObjectMapper configurado com guardrail estrito: qualquer propriedade
	// desconhecida
	// fora do IaQuestaoGeradaDto dispara falha imediata de desserialização.
	private final ObjectMapper objectMapper;

	// Validador Jakarta Bean Validation injetado pelo Spring para validar a saída
	// da IA
	// antes de ela alcançar a camada de domínio ou ser enviada ao frontend.
	private final Validator validator;

	public GeminiService(Validator validator) {
		this.validator = validator;
		this.objectMapper = new ObjectMapper()
				.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
	}

	// Aplicação do conceito de Schema, prepara o formato de saída para a IA
	private static Map<String, Object> criarSchemaQuestao() {
		Map<String, Object> properties = new LinkedHashMap<>();
		properties.put("enunciado", Map.of(
				"type", "STRING",
				"description",
				"Texto do enunciado da questão em português com Markdown e equações em LaTeX ($...$ ou $$...$$)."));
		properties.put("materia", Map.of(
				"type", "STRING",
				"description",
				"Nome da matéria principal (ex: Matemática, Física, Java, Banco de Dados, Algoritmos)."));
		properties.put("assunto", Map.of(
				"type", "STRING",
				"description",
				"Nome do assunto específico da matéria (ex: Derivadas, Leis de Newton, Orientação a Objetos, Joins)."));
		properties.put("dificuldade", Map.of(
				"type", "INTEGER",
				"description",
				"Nível de dificuldade: 0 (Fácil), 1 (Médio) ou 2 (Difícil). Se for 2, a fonte é obrigatória."));
		properties.put("fonte", Map.of(
				"type", "STRING",
				"description",
				"Fonte da questão. Use 'Gerado por Gemini' se for criação do zero, ou indique a fonte sugerida."));
		properties.put("trechoCodigo", Map.of(
				"type", "STRING",
				"description",
				"Código-fonte da questão se envolver programação ou algoritmos; caso contrário, string vazia."));
		properties.put("linguagemCodigo", Map.of(
				"type", "STRING",
				"description",
				"Nome da linguagem em letras minúsculas (java, python, sql, etc.) se trechoCodigo for preenchido; caso contrário, string vazia."));

		Map<String, Object> schema = new LinkedHashMap<>();
		schema.put("type", "OBJECT");
		schema.put("properties", properties);
		schema.put("required", List.of(
				"enunciado",
				"materia",
				"assunto",
				"dificuldade",
				"fonte",
				"trechoCodigo",
				"linguagemCodigo"));
		return schema;
	}

	/**
	 * Gera uma sugestão estruturada de questão com base em uma ideia geral do
	 * usuário e, opcionalmente, em um rascunho existente.
	 *
	 * Retorna um DTO validado (IaQuestaoGeradaDto) — nunca JSON cru nem entidade
	 * JPA.
	 */
	public IaQuestaoGeradaDto gerarSugestaoQuestao(String promptUsuario, String rascunhoEnunciado) {
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalStateException(
					"API Key do Gemini não configurada. Por favor, defina a variável de ambiente GEMINI_API_KEY");
		}

		String instrucoesPrompt = """
				Você é um professor e elaborador de questões acadêmicas para o PROBEND, um sistema de questões de exatas e programação.
				Sua tarefa é elaborar ou aprimorar uma questão com base nas instruções do usuário.
				Regras obrigatórias de conteúdo:
				- Escreva o enunciado em português usando Markdown para formatação.
				- Para equações matemáticas e símbolos, utilize fórmulas em LaTeX delimitadas por $ para inline (ex: $x^2 = 4$) ou $$ para blocos destacados (ex: $$\\int x dx$$).
				- Defina dificuldade como 0 (Fácil), 1 (Médio) ou 2 (Difícil).
				- Se dificuldade for 2, preencha o campo fonte obrigatoriamente (ex: 'Gerado por Gemini').
				- Preencha trechoCodigo e linguagemCodigo (em minúsculas) apenas se envolver programação; caso contrário, deixe ambos como string vazia "".
				""";

		// Une o promptUsuario com o rascunhoEnunciado
		String entradaUsuario = "\n\nIdeia/Prompt do Usuário: " + promptUsuario;
		if (rascunhoEnunciado != null && !rascunhoEnunciado.isBlank()) {
			entradaUsuario += "\nRascunho do Enunciado Atual para Aprimoramento: " + rascunhoEnunciado;
		}

		String promptCompleto = instrucoesPrompt + entradaUsuario;

		try {
			String url = "https://generativelanguage.googleapis.com/v1beta/models/" + apiModel + ":generateContent";

			Map<String, Object> requestBody = construirRequestBody(promptCompleto);
			String jsonPayload = objectMapper.writeValueAsString(requestBody);

			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.header("Content-Type", "application/json")
					.header("x-goog-api-key", apiKey)
					.POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
					.timeout(Duration.ofSeconds(30))
					.build();

			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

			if (response.statusCode() == 200) {
				String responseBody = response.body();
				String rawText = extrairTextoDaResposta(responseBody);
				return parsearEValidarSaidaIa(rawText);
			} else {
				throw new RuntimeException("Falha na chamada da API do Gemini. Status HTTP: " + response.statusCode());
			}

		} catch (IllegalStateException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException("Erro ao conectar ou ler dados da API do Gemini: " + e.getMessage(), e);
		}
	}

	/**
	 * Monta o corpo da requisição para o endpoint generateContent do Gemini
	 * com Structured Outputs habilitado (responseMimeType + responseSchema).
	 */
	Map<String, Object> construirRequestBody(String promptCompleto) {
		Map<String, Object> generationConfig = new LinkedHashMap<>();
		generationConfig.put("responseMimeType", "application/json");
		generationConfig.put("responseSchema", QUESTAO_RESPONSE_SCHEMA);

		return Map.of(
				"contents", List.of(
						Map.of("parts", List.of(
								Map.of("text", promptCompleto)))),
				"generationConfig", generationConfig);
	}

	/**
	 * Guardrail de saída da IA:
	 * 1. Limpa marcações defensivas de markdown caso apareçam.
	 * 2. Desserializa estritamente para IaQuestaoGeradaDto (rejeitando campos não
	 * permitidos).
	 * 3. Executa Jakarta Bean Validation e regras mínimas de integridade.
	 */
	public IaQuestaoGeradaDto parsearEValidarSaidaIa(String rawText) {
		String jsonLimpo = limparMarkdownJson(rawText);
		IaQuestaoGeradaDto dto;
		try {
			dto = objectMapper.readValue(jsonLimpo, IaQuestaoGeradaDto.class);
		} catch (Exception e) {
			throw new IllegalStateException(
					"A resposta da IA violou o contrato estruturado esperado: " + e.getMessage(), e);
		}

		Set<ConstraintViolation<IaQuestaoGeradaDto>> violacoes = validator.validate(dto);
		if (!violacoes.isEmpty()) {
			String detalhes = violacoes.stream()
					.map(v -> v.getPropertyPath() + ": " + v.getMessage())
					.sorted()
					.collect(Collectors.joining("; "));
			throw new IllegalStateException("A resposta da IA não passou na validação de contrato: " + detalhes);
		}

		if (dto.dificuldade() == 2 && (dto.fonte() == null || dto.fonte().isBlank())) {
			throw new IllegalStateException(
					"A resposta da IA não passou na validação de domínio: questões de dificuldade 2 exigem fonte preenchida.");
		}

		return dto;
	}

	// Extrai candidates[0].content.parts[0].text da resposta da API do Gemini
	private String extrairTextoDaResposta(String responseBody) throws Exception {
		var rootNode = objectMapper.readTree(responseBody);
		return rootNode.path("candidates")
				.get(0)
				.path("content")
				.path("parts")
				.get(0)
				.path("text")
				.asText();
	}

	// Sanitização defensiva caso algum modelo retorne delimitadores markdown
	private String limparMarkdownJson(String text) {
		if (text == null)
			return "{}";
		text = text.trim();
		if (text.startsWith("```json")) {
			text = text.substring(7);
		} else if (text.startsWith("```")) {
			text = text.substring(3);
		}
		if (text.endsWith("```")) {
			text = text.substring(0, text.length() - 3);
		}
		return text.trim();
	}
}
