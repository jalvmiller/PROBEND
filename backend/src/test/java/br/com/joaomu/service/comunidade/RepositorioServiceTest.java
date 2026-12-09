package br.com.joaomu.service.comunidade;

import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.entity.repositorio.*;
import br.com.joaomu.entity.trilha.ItemTrilha;
import br.com.joaomu.entity.trilha.Trilha;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.repository.questao.QuestaoRepository;
import br.com.joaomu.repository.repositorio.RepositorioMembroRepository;
import br.com.joaomu.repository.repositorio.RepositorioQuestaoRepository;
import br.com.joaomu.repository.repositorio.RepositorioRepository;
import br.com.joaomu.repository.repositorio.RepositorioTrilhaRepository;
import br.com.joaomu.repository.trilha.ItemTrilhaRepository;
import br.com.joaomu.repository.trilha.TrilhaRepository;
import br.com.joaomu.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepositorioServiceTest {

    @Mock private RepositorioRepository repositorioRepository;
    @Mock private RepositorioQuestaoRepository repositorioQuestaoRepository;
    @Mock private RepositorioTrilhaRepository repositorioTrilhaRepository;
    @Mock private RepositorioMembroRepository repositorioMembroRepository;
    @Mock private QuestaoRepository questaoRepository;
    @Mock private TrilhaRepository trilhaRepository;
    @Mock private ItemTrilhaRepository itemTrilhaRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RepositorioService repositorioService;

    private Usuario dono;
    private Usuario externo;

    @BeforeEach
    void setup() {
        dono = new Usuario();
        dono.setId(1L);
        dono.setUsername("dono");

        externo = new Usuario();
        externo.setId(2L);
        externo.setUsername("externo");
    }

    @Test
    void deveBloquearExternoEmRepositorioPrivado() {
        Repositorio repo = new Repositorio("Calc I", "Desc", "calc-i", VisibilidadeRepositorio.PRIVADO, dono);
        repo.setId(10L);

        when(repositorioRepository.findWithCriadorById(10L)).thenReturn(Optional.of(repo));
        when(repositorioMembroRepository.findByRepositorioIdAndUsuarioId(10L, 2L)).thenReturn(Optional.empty());

        assertThrows(SecurityException.class,
                () -> repositorioService.buscarPorIdComAcesso(10L, null, externo));
    }

    @Test
    void devePermitirAcessoComTokenValidoEBloquearInvalidoEmRepositorioLink() {
        Repositorio repo = new Repositorio("Grafos", "Desc", "grafos", VisibilidadeRepositorio.LINK, dono);
        repo.setId(11L);
        repo.setTokenCompartilhamento("tok-secreto-123");

        when(repositorioRepository.findWithCriadorById(11L)).thenReturn(Optional.of(repo));
        when(repositorioMembroRepository.findByRepositorioIdAndUsuarioId(11L, 2L)).thenReturn(Optional.empty());

        Repositorio resultado = repositorioService.buscarPorIdComAcesso(11L, "tok-secreto-123", externo);
        assertEquals(11L, resultado.getId());

        assertThrows(SecurityException.class,
                () -> repositorioService.buscarPorIdComAcesso(11L, "tok-errado", externo));
    }

    @Test
    void deveRespeitarIsolamentoDeVisitanteMesmoEmRepositorioPublico() {
        dono.setVisitor(true);
        Repositorio repo = new Repositorio("Demo Visitante", null, "demo", VisibilidadeRepositorio.PUBLICO, dono);
        repo.setId(12L);

        when(repositorioRepository.findWithCriadorById(12L)).thenReturn(Optional.of(repo));

        assertThrows(SecurityException.class,
                () -> repositorioService.buscarPorIdComAcesso(12L, null, externo));
    }

    @Test
    void deveBloquearLeitorAoAdicionarQuestao() {
        Repositorio repo = new Repositorio("ED", null, "ed", VisibilidadeRepositorio.PRIVADO, dono);
        repo.setId(13L);

        RepositorioMembro leitor = new RepositorioMembro(repo, externo, PapelRepositorio.LEITOR);
        when(repositorioRepository.findWithCriadorById(13L)).thenReturn(Optional.of(repo));
        when(repositorioMembroRepository.findByRepositorioIdAndUsuarioId(13L, 2L)).thenReturn(Optional.of(leitor));

        assertThrows(SecurityException.class,
                () -> repositorioService.adicionarQuestao(13L, 99L, externo));
    }

    @Test
    void deveClonarTrilhaComItensNaMesmaOrdem() {
        Repositorio repo = new Repositorio("Algoritmos", null, "algoritmos", VisibilidadeRepositorio.PUBLICO, dono);
        repo.setId(14L);

        Trilha origem = new Trilha("DP Base", "Prog Dinamica", dono, true);
        origem.setId(50L);

        Questao q1 = new Questao();
        q1.setId(101L);
        Questao q2 = new Questao();
        q2.setId(102L);

        when(repositorioRepository.findWithCriadorById(14L)).thenReturn(Optional.of(repo));
        when(repositorioTrilhaRepository.existsByRepositorioIdAndTrilhaId(14L, 50L)).thenReturn(true);
        when(trilhaRepository.findById(50L)).thenReturn(Optional.of(origem));
        when(itemTrilhaRepository.findByTrilhaIdOrderByOrdemAsc(50L)).thenReturn(List.of(
                new ItemTrilha(origem, q1, 1),
                new ItemTrilha(origem, q2, 2)
        ));
        when(trilhaRepository.save(any(Trilha.class))).thenAnswer(inv -> inv.getArgument(0));

        Trilha copia = repositorioService.clonarTrilhaParaUsuario(14L, 50L, null, externo);

        assertEquals("DP Base (Cópia)", copia.getTitulo());
        assertEquals(externo, copia.getAutor());
        assertFalse(copia.isPublica());
        assertEquals(2, copia.getItens().size());
        assertEquals(101L, copia.getItens().get(0).getQuestao().getId());
        assertEquals(102L, copia.getItens().get(1).getQuestao().getId());
    }
}
