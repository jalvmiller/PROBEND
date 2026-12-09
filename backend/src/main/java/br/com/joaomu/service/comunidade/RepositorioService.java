package br.com.joaomu.service.comunidade;

import br.com.joaomu.entity.trilha.ItemTrilha;
import br.com.joaomu.repository.trilha.ItemTrilhaRepository;
import br.com.joaomu.entity.repositorio.PapelRepositorio;
import br.com.joaomu.entity.questao.Questao;
import br.com.joaomu.repository.questao.QuestaoRepository;
import br.com.joaomu.entity.repositorio.Repositorio;
import br.com.joaomu.entity.repositorio.RepositorioMembro;
import br.com.joaomu.repository.repositorio.RepositorioMembroRepository;
import br.com.joaomu.entity.repositorio.RepositorioQuestao;
import br.com.joaomu.repository.repositorio.RepositorioQuestaoRepository;
import br.com.joaomu.repository.repositorio.RepositorioRepository;
import br.com.joaomu.entity.repositorio.RepositorioTrilha;
import br.com.joaomu.repository.repositorio.RepositorioTrilhaRepository;
import br.com.joaomu.entity.trilha.Trilha;
import br.com.joaomu.repository.trilha.TrilhaRepository;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.repository.usuario.UsuarioRepository;
import br.com.joaomu.entity.repositorio.VisibilidadeRepositorio;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class RepositorioService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RepositorioRepository repositorioRepository;
    private final RepositorioQuestaoRepository repositorioQuestaoRepository;
    private final RepositorioTrilhaRepository repositorioTrilhaRepository;
    private final RepositorioMembroRepository repositorioMembroRepository;
    private final QuestaoRepository questaoRepository;
    private final TrilhaRepository trilhaRepository;
    private final ItemTrilhaRepository itemTrilhaRepository;
    private final UsuarioRepository usuarioRepository;

    public RepositorioService(RepositorioRepository repositorioRepository,
                              RepositorioQuestaoRepository repositorioQuestaoRepository,
                              RepositorioTrilhaRepository repositorioTrilhaRepository,
                              RepositorioMembroRepository repositorioMembroRepository,
                              QuestaoRepository questaoRepository,
                              TrilhaRepository trilhaRepository,
                              ItemTrilhaRepository itemTrilhaRepository,
                              UsuarioRepository usuarioRepository) {
        this.repositorioRepository = repositorioRepository;
        this.repositorioQuestaoRepository = repositorioQuestaoRepository;
        this.repositorioTrilhaRepository = repositorioTrilhaRepository;
        this.repositorioMembroRepository = repositorioMembroRepository;
        this.questaoRepository = questaoRepository;
        this.trilhaRepository = trilhaRepository;
        this.itemTrilhaRepository = itemTrilhaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario resolverUsuarioAtual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        return usuarioRepository.findByUsername(auth.getName()).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Repositorio> listarPublicos(Usuario usuarioAtual) {
        return repositorioRepository.findByVisibilidadeOrderByCriadoEmDesc(VisibilidadeRepositorio.PUBLICO)
                .stream()
                .filter(repo -> visivelParaIsolamentoVisitante(repo, usuarioAtual))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Repositorio> listarMeusECompartilhados(Usuario usuario) {
        exigirAutenticado(usuario);
        return repositorioRepository.listarDoUsuarioOuMembro(usuario.getId());
    }

    @Transactional(readOnly = true)
    public Repositorio buscarPorIdComAcesso(Long id, String token, Usuario usuario) {
        Repositorio repo = repositorioRepository.findWithCriadorById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repositório não encontrado com ID: " + id));
        validarAcessoLeitura(repo, token, usuario);
        return repo;
    }

    @Transactional(readOnly = true)
    public Repositorio buscarPorSlugComAcesso(String slug, String token, Usuario usuario) {
        Repositorio repo = repositorioRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Repositório não encontrado: " + slug));
        validarAcessoLeitura(repo, token, usuario);
        return repo;
    }

    @Transactional(readOnly = true)
    public Repositorio buscarPorTokenCompartilhamento(String token, Usuario usuario) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token de compartilhamento inválido.");
        }
        Repositorio repo = repositorioRepository.findByTokenCompartilhamento(token.trim())
                .orElseThrow(() -> new IllegalArgumentException("Link de repositório inválido ou expirado."));
        validarAcessoLeitura(repo, token.trim(), usuario);
        return repo;
    }

    @Transactional
    public Repositorio criar(String titulo, String descricao, VisibilidadeRepositorio visibilidade, Usuario usuario) {
        exigirAutenticado(usuario);
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título do repositório é obrigatório.");
        }

        VisibilidadeRepositorio vis = visibilidade != null ? visibilidade : VisibilidadeRepositorio.PRIVADO;
        String slug = gerarSlugUnico(titulo);
        Repositorio repo = new Repositorio(titulo.trim(), descricao, slug, vis, usuario);
        if (vis == VisibilidadeRepositorio.LINK) {
            repo.setTokenCompartilhamento(gerarTokenSeguroUnico());
        }

        Repositorio salvo = repositorioRepository.save(repo);
        repositorioMembroRepository.save(new RepositorioMembro(salvo, usuario, PapelRepositorio.DONO));
        return salvo;
    }

    @Transactional
    public Repositorio atualizar(Long id, String titulo, String descricao, VisibilidadeRepositorio visibilidade, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(id);
        validarAcessoEdicao(repo, usuario);

        if (titulo != null && !titulo.isBlank()) {
            repo.setTitulo(titulo.trim());
        }
        if (descricao != null) {
            repo.setDescricao(descricao);
        }
        if (visibilidade != null) {
            repo.setVisibilidade(visibilidade);
            if (visibilidade == VisibilidadeRepositorio.LINK && repo.getTokenCompartilhamento() == null) {
                repo.setTokenCompartilhamento(gerarTokenSeguroUnico());
            }
        }
        return repositorioRepository.save(repo);
    }

    @Transactional
    public Repositorio regenerarToken(Long id, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(id);
        validarDono(repo, usuario);
        repo.setTokenCompartilhamento(gerarTokenSeguroUnico());
        return repositorioRepository.save(repo);
    }

    @Transactional
    public void excluir(Long id, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(id);
        validarDono(repo, usuario);
        repositorioRepository.delete(repo);
    }

    @Transactional
    public RepositorioQuestao adicionarQuestao(Long repoId, Long questaoId, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(repoId);
        validarAcessoEdicao(repo, usuario);

        Optional<RepositorioQuestao> existente = repositorioQuestaoRepository.findByRepositorioIdAndQuestaoId(repoId, questaoId);
        if (existente.isPresent()) {
            return existente.get();
        }

        Questao questao = questaoRepository.findById(questaoId)
                .orElseThrow(() -> new IllegalArgumentException("Questão não encontrada com ID: " + questaoId));

        return repositorioQuestaoRepository.save(new RepositorioQuestao(repo, questao));
    }

    @Transactional
    public void removerQuestao(Long repoId, Long questaoId, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(repoId);
        validarAcessoEdicao(repo, usuario);

        repositorioQuestaoRepository.findByRepositorioIdAndQuestaoId(repoId, questaoId)
                .ifPresent(repositorioQuestaoRepository::delete);
    }

    @Transactional
    public RepositorioTrilha adicionarTrilha(Long repoId, Long trilhaId, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(repoId);
        validarAcessoEdicao(repo, usuario);

        Optional<RepositorioTrilha> existente = repositorioTrilhaRepository.findByRepositorioIdAndTrilhaId(repoId, trilhaId);
        if (existente.isPresent()) {
            return existente.get();
        }

        Trilha trilha = trilhaRepository.findById(trilhaId)
                .orElseThrow(() -> new IllegalArgumentException("Trilha não encontrada com ID: " + trilhaId));

        if (!trilha.isPublica() && !trilha.getAutor().getId().equals(usuario.getId())) {
            throw new SecurityException("Você não tem permissão para vincular uma trilha privada de outro autor.");
        }

        return repositorioTrilhaRepository.save(new RepositorioTrilha(repo, trilha));
    }

    @Transactional
    public void removerTrilha(Long repoId, Long trilhaId, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(repoId);
        validarAcessoEdicao(repo, usuario);

        repositorioTrilhaRepository.findByRepositorioIdAndTrilhaId(repoId, trilhaId)
                .ifPresent(repositorioTrilhaRepository::delete);
    }

    @Transactional
    public RepositorioMembro adicionarOuAtualizarMembro(Long repoId, String username, PapelRepositorio papel, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(repoId);
        validarDono(repo, usuario);

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username do membro é obrigatório.");
        }
        Usuario alvo = usuarioRepository.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado: " + username));

        if (alvo.getId().equals(repo.getCriador().getId())) {
            throw new IllegalArgumentException("O criador do repositório já possui papel de DONO.");
        }

        PapelRepositorio papelEfetivo = (papel == null || papel == PapelRepositorio.DONO)
                ? PapelRepositorio.LEITOR
                : papel;

        RepositorioMembro membro = repositorioMembroRepository
                .findByRepositorioIdAndUsuarioId(repoId, alvo.getId())
                .orElseGet(() -> new RepositorioMembro(repo, alvo, papelEfetivo));

        membro.setPapel(papelEfetivo);
        return repositorioMembroRepository.save(membro);
    }

    @Transactional
    public void removerMembro(Long repoId, Long membroUsuarioId, Usuario usuario) {
        Repositorio repo = buscarRepositorioOuErro(repoId);
        validarDono(repo, usuario);

        if (repo.getCriador().getId().equals(membroUsuarioId)) {
            throw new IllegalArgumentException("Não é possível remover o dono do repositório.");
        }

        repositorioMembroRepository.findByRepositorioIdAndUsuarioId(repoId, membroUsuarioId)
                .ifPresent(repositorioMembroRepository::delete);
    }

    @Transactional
    public Trilha clonarTrilhaParaUsuario(Long repoId, Long trilhaId, String token, Usuario usuario) {
        exigirAutenticado(usuario);
        Repositorio repo = buscarPorIdComAcesso(repoId, token, usuario);

        if (!repositorioTrilhaRepository.existsByRepositorioIdAndTrilhaId(repo.getId(), trilhaId)) {
            throw new IllegalArgumentException("A trilha informada não pertence a este repositório.");
        }

        Trilha origem = trilhaRepository.findById(trilhaId)
                .orElseThrow(() -> new IllegalArgumentException("Trilha não encontrada com ID: " + trilhaId));

        Trilha copia = new Trilha(
                origem.getTitulo() + " (Cópia)",
                origem.getDescricao(),
                usuario,
                false
        );

        List<ItemTrilha> itensOrigem = itemTrilhaRepository.findByTrilhaIdOrderByOrdemAsc(origem.getId());
        for (ItemTrilha item : itensOrigem) {
            copia.adicionarItem(item.getQuestao(), item.getOrdem());
        }

        return trilhaRepository.save(copia);
    }

    @Transactional(readOnly = true)
    public List<RepositorioQuestao> listarQuestoes(Long repoId) {
        return repositorioQuestaoRepository.findByRepositorioIdOrderByAdicionadoEmDesc(repoId);
    }

    @Transactional(readOnly = true)
    public List<RepositorioTrilha> listarTrilhas(Long repoId) {
        return repositorioTrilhaRepository.findByRepositorioIdOrderByAdicionadoEmDesc(repoId);
    }

    @Transactional(readOnly = true)
    public List<RepositorioMembro> listarMembros(Long repoId) {
        return repositorioMembroRepository.findByRepositorioIdOrderByAdicionadoEmAsc(repoId);
    }

    @Transactional(readOnly = true)
    public long contarQuestoes(Long repoId) {
        return repositorioQuestaoRepository.countByRepositorioId(repoId);
    }

    @Transactional(readOnly = true)
    public long contarTrilhas(Long repoId) {
        return repositorioTrilhaRepository.countByRepositorioId(repoId);
    }

    @Transactional(readOnly = true)
    public long contarMembros(Long repoId) {
        return repositorioMembroRepository.countByRepositorioId(repoId);
    }

    @Transactional(readOnly = true)
    public PapelRepositorio obterPapelUsuario(Repositorio repo, Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        if (repo.getCriador() != null && repo.getCriador().getId().equals(usuario.getId())) {
            return PapelRepositorio.DONO;
        }
        return repositorioMembroRepository.findByRepositorioIdAndUsuarioId(repo.getId(), usuario.getId())
                .map(RepositorioMembro::getPapel)
                .orElse(null);
    }

    // ── Validações de Acesso ────────────────────────────────────────────────

    private void exigirAutenticado(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalStateException("Usuário precisa estar autenticado para esta operação.");
        }
    }

    private Repositorio buscarRepositorioOuErro(Long id) {
        return repositorioRepository.findWithCriadorById(id)
                .orElseThrow(() -> new IllegalArgumentException("Repositório não encontrado com ID: " + id));
    }

    private boolean visivelParaIsolamentoVisitante(Repositorio repo, Usuario usuarioAtual) {
        if (repo.getCriador() != null && repo.getCriador().isVisitor()) {
            return usuarioAtual != null && repo.getCriador().getId().equals(usuarioAtual.getId());
        }
        return true;
    }

    public void validarAcessoLeitura(Repositorio repo, String token, Usuario usuario) {
        if (!visivelParaIsolamentoVisitante(repo, usuario)) {
            throw new SecurityException("Você não tem permissão para acessar este repositório.");
        }

        if (repo.getVisibilidade() == VisibilidadeRepositorio.PUBLICO) {
            return;
        }

        PapelRepositorio papel = obterPapelUsuario(repo, usuario);
        if (papel != null) {
            return;
        }

        if (repo.getVisibilidade() == VisibilidadeRepositorio.LINK
                && token != null
                && !token.isBlank()
                && token.equals(repo.getTokenCompartilhamento())) {
            return;
        }

        throw new SecurityException("Você não tem permissão para acessar este repositório.");
    }

    private void validarAcessoEdicao(Repositorio repo, Usuario usuario) {
        exigirAutenticado(usuario);
        PapelRepositorio papel = obterPapelUsuario(repo, usuario);
        if (papel != PapelRepositorio.DONO && papel != PapelRepositorio.EDITOR) {
            throw new SecurityException("Apenas o dono ou editores podem modificar este repositório.");
        }
    }

    private void validarDono(Repositorio repo, Usuario usuario) {
        exigirAutenticado(usuario);
        PapelRepositorio papel = obterPapelUsuario(repo, usuario);
        if (papel != PapelRepositorio.DONO) {
            throw new SecurityException("Apenas o dono do repositório pode realizar esta ação.");
        }
    }

    private String gerarSlugUnico(String titulo) {
        String semAcento = Normalizer.normalize(titulo, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String base = semAcento.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (base.isEmpty()) {
            base = "repositorio";
        }
        if (base.length() > 100) {
            base = base.substring(0, 100).replaceAll("-+$", "");
        }

        String candidato = base;
        int tentativas = 0;
        while (repositorioRepository.existsBySlug(candidato)) {
            tentativas++;
            String sufixo = gerarCodigoCurto(5).toLowerCase(Locale.ROOT);
            candidato = base + "-" + sufixo;
            if (tentativas > 10) {
                candidato = base + "-" + System.currentTimeMillis();
                break;
            }
        }
        return candidato;
    }

    private String gerarTokenSeguroUnico() {
        byte[] bytes = new byte[24];
        String token;
        do {
            SECURE_RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } while (repositorioRepository.existsByTokenCompartilhamento(token));
        return token;
    }

    private String gerarCodigoCurto(int tamanho) {
        final String alfabeto = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(tamanho);
        for (int i = 0; i < tamanho; i++) {
            sb.append(alfabeto.charAt(SECURE_RANDOM.nextInt(alfabeto.length())));
        }
        return sb.toString();
    }
}
