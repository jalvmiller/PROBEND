package br.com.joaomu.dto.trilha;

import br.com.joaomu.entity.trilha.ItemTrilha;
import br.com.joaomu.entity.trilha.Trilha;
import br.com.joaomu.dto.auth.AutorResumoResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public record TrilhaResponse(
        Long id,
        String titulo,
        String descricao,
        boolean publica,
        LocalDateTime criadoEm,
        AutorResumoResponse autor,
        int totalQuestoes,
        int concluidas,
        boolean ativa,
        String materiaPrincipal,
        List<ItemTrilhaResponse> itens) {

    public static TrilhaResponse fromEntity(Trilha t, List<ItemTrilhaResponse> itens) {
        return fromEntity(t, itens, false, 0);
    }

    public static TrilhaResponse fromEntity(Trilha t, List<ItemTrilhaResponse> itens, boolean ativa, int concluidas) {
        if (t == null) {
            return null;
        }

        String materiaPrincipal = extrairMateriaPrincipal(t, itens);

        return new TrilhaResponse(
                t.getId(),
                t.getTitulo(),
                t.getDescricao(),
                t.isPublica(),
                t.getCriadoEm(),
                AutorResumoResponse.fromEntity(t.getAutor()),
                itens != null ? itens.size() : (t.getItens() != null ? t.getItens().size() : 0),
                concluidas,
                ativa,
                materiaPrincipal,
                itens
        );
    }

    private static String extrairMateriaPrincipal(Trilha t, List<ItemTrilhaResponse> itensDto) {
        if (itensDto != null && !itensDto.isEmpty()) {
            return calcularMateriaMaisFrequente(itensDto.stream().map(ItemTrilhaResponse::materia));
        }
        if (t.getItens() != null && !t.getItens().isEmpty()) {
            return calcularMateriaMaisFrequente(
                    t.getItens().stream()
                            .map(ItemTrilha::getQuestao)
                            .filter(Objects::nonNull)
                            .map(q -> q.getMateria())
            );
        }
        return null;
    }

    private static String calcularMateriaMaisFrequente(Stream<String> materias) {
        return materias
                .filter(m -> m != null && !m.isBlank())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
}
