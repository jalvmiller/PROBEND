package br.com.joaomu.service.comunidade;

import br.com.joaomu.entity.grupo.GrupoEstudo;
import br.com.joaomu.entity.grupo.GrupoMembro;
import br.com.joaomu.entity.grupo.GrupoTrilha;
import br.com.joaomu.entity.grupo.PapelGrupo;
import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.entity.trilha.ItemTrilha;
import br.com.joaomu.entity.trilha.ProgressoItemTrilha;
import br.com.joaomu.entity.trilha.Trilha;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.repository.grupo.GrupoEstudoRepository;
import br.com.joaomu.repository.grupo.GrupoMembroRepository;
import br.com.joaomu.repository.grupo.GrupoTrilhaRepository;
import br.com.joaomu.repository.trilha.ItemTrilhaRepository;
import br.com.joaomu.repository.trilha.ProgressoItemTrilhaRepository;
import br.com.joaomu.repository.trilha.TrilhaRepository;
import br.com.joaomu.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GrupoEstudoServiceTest {

    @Mock private GrupoEstudoRepository grupoEstudoRepository;
    @Mock private GrupoMembroRepository grupoMembroRepository;
    @Mock private GrupoTrilhaRepository grupoTrilhaRepository;
    @Mock private TrilhaRepository trilhaRepository;
    @Mock private ItemTrilhaRepository itemTrilhaRepository;
    @Mock private ProgressoItemTrilhaRepository progressoItemTrilhaRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks
    private GrupoEstudoService grupoEstudoService;

    private Usuario lider;
    private Usuario membro;
    private Usuario externo;

    @BeforeEach
    void setup() {
        lider = new Usuario();
        lider.setId(1L);
        lider.setUsername("lider");

        membro = new Usuario();
        membro.setId(2L);
        membro.setUsername("membro");

        externo = new Usuario();
        externo.setId(3L);
        externo.setUsername("externo");
    }

    @Test
    void deveBloquearExternoAoAcessarGrupo() {
        GrupoEstudo grupo = new GrupoEstudo("Turma A", "Desc", "ABCD2345", lider);
        grupo.setId(10L);

        when(grupoEstudoRepository.findWithLiderById(10L)).thenReturn(Optional.of(grupo));
        when(grupoMembroRepository.findByGrupoIdAndUsuarioId(10L, 3L)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class,
                () -> grupoEstudoService.buscarComAcesso(10L, externo));
    }

    @Test
    void deveBloquearMembroComumAoAtribuirTrilhaOuExcluirGrupo() {
        GrupoEstudo grupo = new GrupoEstudo("Turma B", null, "EFGH6789", lider);
        grupo.setId(11L);

        GrupoMembro gm = new GrupoMembro(grupo, membro, PapelGrupo.MEMBRO);
        when(grupoEstudoRepository.findWithLiderById(11L)).thenReturn(Optional.of(grupo));
        when(grupoMembroRepository.findByGrupoIdAndUsuarioId(11L, 2L)).thenReturn(Optional.of(gm));

        assertThrows(SecurityException.class,
                () -> grupoEstudoService.atribuirTrilha(11L, 50L, null, membro));
        assertThrows(SecurityException.class,
                () -> grupoEstudoService.excluirGrupo(11L, membro));
    }

    @Test
    void deveSerIdempotenteAoEntrarPorCodigoConvite() {
        GrupoEstudo grupo = new GrupoEstudo("Maratona", null, "MARA2026", lider);
        grupo.setId(12L);

        when(grupoEstudoRepository.findByCodigoConvite("MARA2026")).thenReturn(Optional.of(grupo));
        when(grupoMembroRepository.existsByGrupoIdAndUsuarioId(12L, 2L)).thenReturn(true);

        GrupoEstudo resultado = grupoEstudoService.entrarPorCodigo("mara2026", membro);
        assertEquals(12L, resultado.getId());
        verify(grupoMembroRepository, never()).save(any());
    }

    @Test
    void deveCalcularProgressoMembrosEmLote() {
        GrupoEstudo grupo = new GrupoEstudo("Estudos", null, "ESTU2026", lider);
        grupo.setId(13L);

        Trilha trilha = new Trilha("Grafos", null, lider, true);
        trilha.setId(100L);

        Questao q1 = new Questao(); q1.setId(1L);
        Questao q2 = new Questao(); q2.setId(2L);
        ItemTrilha it1 = new ItemTrilha(trilha, q1, 1); it1.setId(1001L);
        ItemTrilha it2 = new ItemTrilha(trilha, q2, 2); it2.setId(1002L);

        ProgressoItemTrilha p1 = new ProgressoItemTrilha(membro, it1, true);

        when(grupoEstudoRepository.findWithLiderById(13L)).thenReturn(Optional.of(grupo));
        when(grupoMembroRepository.findByGrupoIdOrderByEntrouEmAsc(13L)).thenReturn(List.of(
                new GrupoMembro(grupo, lider, PapelGrupo.LIDER),
                new GrupoMembro(grupo, membro, PapelGrupo.MEMBRO)
        ));
        when(grupoTrilhaRepository.findByGrupoIdOrderByAtribuidaEmDesc(13L)).thenReturn(List.of(
                new GrupoTrilha(grupo, trilha, null)
        ));
        when(itemTrilhaRepository.findByTrilhaIdIn(List.of(100L))).thenReturn(List.of(it1, it2));
        when(progressoItemTrilhaRepository.findByUsuarioIdInAndItemTrilhaTrilhaIdInAndConcluidoTrue(
                List.of(1L, 2L), List.of(100L))).thenReturn(List.of(p1));

        Map<Long, List<GrupoEstudoService.ProgressoTrilhaResumo>> mapa =
                grupoEstudoService.calcularProgressoMembros(13L, lider);

        assertEquals(0, mapa.get(1L).get(0).concluidas());
        assertEquals(2, mapa.get(1L).get(0).total());
        assertEquals(1, mapa.get(2L).get(0).concluidas());
        assertEquals(2, mapa.get(2L).get(0).total());
    }
}
