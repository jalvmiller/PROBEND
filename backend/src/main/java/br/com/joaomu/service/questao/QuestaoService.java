package br.com.joaomu.service.questao;

import br.com.joaomu.service.resolucao.ResolucaoService;
import br.com.joaomu.service.common.CrudService;
import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.repository.questao.QuestaoRepository;
import br.com.joaomu.entity.resolucao.Resolucao;
import br.com.joaomu.repository.resolucao.ResolucaoRepository;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.repository.usuario.UsuarioRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class QuestaoService implements CrudService<Questao, Long> {

    // QuestaoService recebe dados brutos do Controller
    // Realiza validações de negócio
    // Interage com o banco de dados via repository
    // Retorna os dados para o Controller
    private final QuestaoRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final ResolucaoRepository resolucaoRepository;

    private final ResolucaoService resolucaoService;

    public QuestaoService(QuestaoRepository repository, UsuarioRepository usuarioRepository,
            ResolucaoRepository resolucaoRepository, ResolucaoService resolucaoService) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.resolucaoRepository = resolucaoRepository;
        this.resolucaoService = resolucaoService;
    }

    // Helper: resolve o usuário autenticado no contexto atual.
    // Retorna null se não houver autenticação ou for anonymousUser.
    private Usuario resolverUsuarioAtual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        return usuarioRepository.findByUsername(auth.getName()).orElse(null);
    }

    // Cadastrar nova questão com as regras de negócio, exceções
    @Transactional
    public Questao validarQuestao(Questao questao) {
        if (questao.getEnunciado() == null || questao.getEnunciado().isBlank()) {
            throw new IllegalArgumentException("Uso de enunciado é obrigatório");
        }

        // VALIDAÇÃO 4: Matéria obrigatória
        if (questao.getMateria() == null || questao.getMateria().isBlank()) {
            throw new IllegalArgumentException("Matéria é obrigatória!");
        }

        // VALIDAÇÃO 5: Questões difíceis precisam ter fonte
        if (questao.getDificuldade() != null && questao.getDificuldade() == 2) {
            if (questao.getFonte() == null || questao.getFonte().isBlank()) {
                throw new IllegalArgumentException("Questões de dificuldade alta precisam ter fonte!");
            }
        }

        // SEGURANÇA: Nunca confiar no valor de seederContent vindo do cliente.
        // Somente o DatabaseSeeder define seederContent=true internamente.
        questao.setSeederContent(false);

        // Atribuir autor logado se não estiver explicitado
        if (questao.getAutor() == null) {
            questao.setAutor(resolverUsuarioAtual());
        }

        // Se passou todas as validações, salva
        return repository.save(questao);
    }

    @Transactional
    public Questao marcarComoSolucionada(Long id, boolean status) {
        Questao questao = buscarPorId(id);

        Usuario usuarioLogado = resolverUsuarioAtual();
        if (usuarioLogado == null) {
            throw new IllegalStateException("Usuário não autenticado");
        }

        if (questao.getAutor() == null || !questao.getAutor().getUsername().equals(usuarioLogado.getUsername())) {
            throw new SecurityException("Usuário não autorizado!");
        }

        questao.setSolucionada(status);
        if (!status) {
            questao.setResolucaoAceitaId(null);
        }
        return repository.save(questao);
    }

    @Transactional
    public Questao selecionarResolucaoAceita(Long questaoId, Long resolucaoId) {
        Questao questao = buscarPorId(questaoId);

        Usuario usuarioLogado = resolverUsuarioAtual();
        if (usuarioLogado == null) {
            throw new IllegalStateException("Usuário não autenticado");
        }

        if (questao.getAutor() == null || !questao.getAutor().getUsername().equals(usuarioLogado.getUsername())) {
            throw new SecurityException("Apenas o autor da questão pode selecionar a resolução aceita.");
        }

        if (resolucaoId == null) {
            questao.setResolucaoAceitaId(null);
            return repository.save(questao);
        }

        boolean pertenceAQuestao = questao.getResolucoes() != null &&
                questao.getResolucoes().stream().anyMatch(r -> resolucaoId.equals(r.getId()));
        if (!pertenceAQuestao) {
            throw new IllegalArgumentException("Resolução não pertence a esta questão.");
        }

        // Toggle: clicar novamente na mesma resolução desmarca como aceita
        if (resolucaoId.equals(questao.getResolucaoAceitaId())) {
            questao.setResolucaoAceitaId(null);
        } else {
            questao.setResolucaoAceitaId(resolucaoId);
            questao.setSolucionada(true);
        }
        return repository.save(questao);
    }

    @Transactional
    public Questao atualizarQuestao(Questao questao) {
        Questao existente = repository.findById(questao.getId())
                .orElseThrow(() -> new IllegalArgumentException("Questão não encontrada com ID: " + questao.getId()));

        Usuario usuarioLogado = resolverUsuarioAtual();
        if (usuarioLogado == null) {
            throw new SecurityException("Usuário não autenticado");
        }

        if (existente.getAutor() == null || !existente.getAutor().getUsername().equals(usuarioLogado.getUsername())) {
            throw new SecurityException("Você não tem permissão para alterar esta questão");
        }

        existente.setEnunciado(questao.getEnunciado());
        existente.setImagemUrl(questao.getImagemUrl());
        existente.setAnexoPdfUrl(questao.getAnexoPdfUrl());
        existente.setMateria(questao.getMateria());
        existente.setAssunto(questao.getAssunto());
        existente.setDificuldade(questao.getDificuldade());
        existente.setFonte(questao.getFonte());
        existente.setTrechoCodigo(questao.getTrechoCodigo());
        existente.setLinguagemCodigo(questao.getLinguagemCodigo());
        // SEGURANÇA: seederContent do existente permanece intacto (nunca atualizar via PUT)

        return repository.save(existente);
    }

    @Override
    @Transactional
    public Questao salvar(Questao entity) {
        return validarQuestao(entity);
    }

    @Override
    @Transactional
    public Questao atualizar(Long id, Questao entity) {
        entity.setId(id);
        return atualizarQuestao(entity);
    }

    // Leitura com filtro de visibilidade:
    // Se houver usuário autenticado: retorna seeder content + conteúdo do próprio usuário.
    // Se for anônimo: retorna apenas seeder content.
    @Override
    public List<Questao> listarTodos() {
        Usuario atual = resolverUsuarioAtual();
        if (atual != null) {
            return repository.findVisibleToUser(atual.getId());
        }
        return repository.findAll().stream().filter(Questao::isSeederContent).toList();
    }

    // método ficou bem mais compacto
    @Override
    public Questao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Questão não encontrada com ID: " + id));
    }

    @Override
    @Transactional
    public void remover(Long id) {
        Questao questao = buscarPorId(id);

        Usuario usuarioLogado = resolverUsuarioAtual();
        if (usuarioLogado == null) {
            throw new SecurityException("Usuário não autenticado");
        }

        boolean isAdmin = usuarioLogado.isAdministrador();

        if (!isAdmin && (questao.getAutor() == null || !questao.getAutor().getUsername().equals(usuarioLogado.getUsername()))) {
            throw new SecurityException("Você não tem permissão para remover esta questão");
        }

        repository.delete(questao);
    }

    public List<Questao> buscarPorMateria(String materia) {
        if (materia == null || materia.isBlank()) {
            throw new IllegalArgumentException("Matéria inválida");
        }
        Usuario atual = resolverUsuarioAtual();
        if (atual != null) {
            return repository.findByMateriaVisibleToUser(materia, atual.getId());
        }
        return repository.findByMateriaIgnoreCase(materia).stream().filter(Questao::isSeederContent).toList();
    }

    public List<Questao> buscarPorDificuldade(Integer dificuldade) {
        if (dificuldade == null || dificuldade < 0 || dificuldade > 2) {
            throw new IllegalArgumentException("A dificuldade deve estar entre: 0 (fácil) - 1 (média) - 2 (difícil");
        }
        Usuario atual = resolverUsuarioAtual();
        if (atual != null) {
            return repository.findByDificuldadeVisibleToUser(dificuldade, atual.getId());
        }
        return repository.findByDificuldade(dificuldade).stream().filter(Questao::isSeederContent).toList();
    }

    public List<Questao> buscarPorAssunto(String assunto) {
        if (assunto == null || assunto.isBlank()) {
            throw new IllegalArgumentException("Assunto inválido");
        }
        Usuario atual = resolverUsuarioAtual();
        if (atual != null) {
            return repository.findByAssuntoVisibleToUser(assunto, atual.getId());
        }
        return repository.findByAssuntoIgnoreCase(assunto).stream().filter(Questao::isSeederContent).toList();
    }

    @Override
    public List<Questao> buscarPorTermo(String termo) {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String termoNormalizado = normalizarTermoBusca(termo);
        if (termoNormalizado.isBlank()) {
            return listarTodos();
        }
        Usuario atual = resolverUsuarioAtual();
        if (atual != null) {
            return repository.findByTermoVisibleToUser(termoNormalizado, atual.getId());
        }
        return repository.findTop200ByEnunciadoContainingIgnoreCaseOrMateriaContainingIgnoreCaseOrAssuntoContainingIgnoreCaseOrFonteContainingIgnoreCase(
                termoNormalizado, termoNormalizado, termoNormalizado, termoNormalizado)
                .stream().filter(Questao::isSeederContent).toList();
    }

    public List<Resolucao> listarResolucoes(Long questaoId) {
        Usuario atual = resolverUsuarioAtual();
        if (atual != null) {
            return resolucaoRepository.findByQuestaoVisibleToUser(questaoId, atual.getId());
        }
        return resolucaoRepository.findByQuestao_Id(questaoId).stream().filter(Resolucao::isSeederContent).toList();
    }

    private String normalizarTermoBusca(String termo) {
        String termoLimpo = termo.trim().replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "");

        if (termoLimpo.length() > 80) {
            throw new IllegalArgumentException("Termo de busca excede o limite de 80 caracteres");
        }

        return termoLimpo;
    }

    @Transactional
    public Resolucao salvarResolucao(Long questaoId, Resolucao resolucao) {
        Questao questao = buscarPorId(questaoId);
        resolucao.setQuestao(questao);

        // SEGURANÇA: nunca confiar no seederContent vindo do cliente.
        resolucao.setSeederContent(false);

        resolucao.setAutor(resolverUsuarioAtual());

        Resolucao resolucaoSalva = resolucaoRepository.save(resolucao);

        resolucaoService.salvarResolucaoNotificar(resolucaoSalva, questao);

        return resolucaoSalva;
    }
}