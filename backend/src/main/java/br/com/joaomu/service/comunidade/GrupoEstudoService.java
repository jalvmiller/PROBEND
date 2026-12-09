package br.com.joaomu.service.comunidade;

import br.com.joaomu.entity.grupo.GrupoEstudo;
import br.com.joaomu.repository.grupo.GrupoEstudoRepository;
import br.com.joaomu.entity.grupo.GrupoMembro;
import br.com.joaomu.repository.grupo.GrupoMembroRepository;
import br.com.joaomu.entity.grupo.GrupoTrilha;
import br.com.joaomu.repository.grupo.GrupoTrilhaRepository;
import br.com.joaomu.entity.trilha.ItemTrilha;
import br.com.joaomu.repository.trilha.ItemTrilhaRepository;
import br.com.joaomu.entity.grupo.PapelGrupo;
import br.com.joaomu.entity.trilha.ProgressoItemTrilha;
import br.com.joaomu.repository.trilha.ProgressoItemTrilhaRepository;
import br.com.joaomu.entity.trilha.Trilha;
import br.com.joaomu.repository.trilha.TrilhaRepository;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.repository.usuario.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class GrupoEstudoService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String ALFABETO_CONVITE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public record ProgressoTrilhaResumo(Long trilhaId, int concluidas, int total) {}

    private final GrupoEstudoRepository grupoEstudoRepository;
    private final GrupoMembroRepository grupoMembroRepository;
    private final GrupoTrilhaRepository grupoTrilhaRepository;
    private final TrilhaRepository trilhaRepository;
    private final ItemTrilhaRepository itemTrilhaRepository;
    private final ProgressoItemTrilhaRepository progressoItemTrilhaRepository;
    private final UsuarioRepository usuarioRepository;

    public GrupoEstudoService(GrupoEstudoRepository grupoEstudoRepository,
                              GrupoMembroRepository grupoMembroRepository,
                              GrupoTrilhaRepository grupoTrilhaRepository,
                              TrilhaRepository trilhaRepository,
                              ItemTrilhaRepository itemTrilhaRepository,
                              ProgressoItemTrilhaRepository progressoItemTrilhaRepository,
                              UsuarioRepository usuarioRepository) {
        this.grupoEstudoRepository = grupoEstudoRepository;
        this.grupoMembroRepository = grupoMembroRepository;
        this.grupoTrilhaRepository = grupoTrilhaRepository;
        this.trilhaRepository = trilhaRepository;
        this.itemTrilhaRepository = itemTrilhaRepository;
        this.progressoItemTrilhaRepository = progressoItemTrilhaRepository;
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
    public List<GrupoEstudo> listarMeusGrupos(Usuario usuario) {
        exigirAutenticado(usuario);
        return grupoEstudoRepository.listarDoUsuario(usuario.getId());
    }

    @Transactional(readOnly = true)
    public GrupoEstudo buscarComAcesso(Long grupoId, Usuario usuario) {
        exigirAutenticado(usuario);
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarMembro(grupo, usuario);
        return grupo;
    }

    @Transactional
    public GrupoEstudo criar(String nome, String descricao, Usuario usuario) {
        exigirAutenticado(usuario);
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do grupo de estudo é obrigatório.");
        }

        GrupoEstudo grupo = new GrupoEstudo(
                nome.trim(),
                descricao,
                gerarCodigoConviteUnico(),
                usuario
        );
        GrupoEstudo salvo = grupoEstudoRepository.save(grupo);
        grupoMembroRepository.save(new GrupoMembro(salvo, usuario, PapelGrupo.LIDER));
        return salvo;
    }

    @Transactional
    public GrupoEstudo atualizar(Long grupoId, String nome, String descricao, Usuario usuario) {
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarLider(grupo, usuario);

        if (nome != null && !nome.isBlank()) {
            grupo.setNome(nome.trim());
        }
        if (descricao != null) {
            grupo.setDescricao(descricao);
        }
        return grupoEstudoRepository.save(grupo);
    }

    @Transactional
    public GrupoEstudo regenerarCodigoConvite(Long grupoId, Usuario usuario) {
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarLider(grupo, usuario);
        grupo.setCodigoConvite(gerarCodigoConviteUnico());
        return grupoEstudoRepository.save(grupo);
    }

    @Transactional
    public GrupoEstudo entrarPorCodigo(String codigoConvite, Usuario usuario) {
        exigirAutenticado(usuario);
        if (codigoConvite == null || codigoConvite.isBlank()) {
            throw new IllegalArgumentException("Código de convite é obrigatório.");
        }

        GrupoEstudo grupo = grupoEstudoRepository.findByCodigoConvite(codigoConvite.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Grupo não encontrado para o código informado."));

        if (grupo.getLider() != null && grupo.getLider().isVisitor()
                && !grupo.getLider().getId().equals(usuario.getId())) {
            throw new SecurityException("Não é possível ingressar em um grupo de sessão visitante.");
        }

        boolean jaMembro = grupoMembroRepository.existsByGrupoIdAndUsuarioId(grupo.getId(), usuario.getId());
        if (!jaMembro) {
            grupoMembroRepository.save(new GrupoMembro(grupo, usuario, PapelGrupo.MEMBRO));
        }
        return grupo;
    }

    @Transactional
    public void sairDoGrupo(Long grupoId, Usuario usuario) {
        exigirAutenticado(usuario);
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);

        if (grupo.getLider().getId().equals(usuario.getId())) {
            throw new IllegalArgumentException("O líder não pode sair do grupo; exclua o grupo se desejar encerrá-lo.");
        }

        grupoMembroRepository.findByGrupoIdAndUsuarioId(grupoId, usuario.getId())
                .ifPresent(grupoMembroRepository::delete);
    }

    @Transactional
    public void excluirGrupo(Long grupoId, Usuario usuario) {
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarLider(grupo, usuario);
        grupoEstudoRepository.delete(grupo);
    }

    @Transactional
    public void removerMembro(Long grupoId, Long membroUsuarioId, Usuario usuario) {
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarLider(grupo, usuario);

        if (grupo.getLider().getId().equals(membroUsuarioId)) {
            throw new IllegalArgumentException("O líder não pode remover a si mesmo do grupo.");
        }

        grupoMembroRepository.findByGrupoIdAndUsuarioId(grupoId, membroUsuarioId)
                .ifPresent(grupoMembroRepository::delete);
    }

    @Transactional
    public GrupoTrilha atribuirTrilha(Long grupoId, Long trilhaId, LocalDateTime prazo, Usuario usuario) {
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarLider(grupo, usuario);

        Optional<GrupoTrilha> existente = grupoTrilhaRepository.findByGrupoIdAndTrilhaId(grupoId, trilhaId);
        if (existente.isPresent()) {
            GrupoTrilha gt = existente.get();
            gt.setPrazo(prazo);
            return grupoTrilhaRepository.save(gt);
        }

        Trilha trilha = trilhaRepository.findById(trilhaId)
                .orElseThrow(() -> new IllegalArgumentException("Trilha não encontrada com ID: " + trilhaId));

        if (!trilha.isPublica() && !trilha.getAutor().getId().equals(usuario.getId())) {
            throw new SecurityException("Você não tem permissão para atribuir uma trilha privada de outro autor.");
        }

        return grupoTrilhaRepository.save(new GrupoTrilha(grupo, trilha, prazo));
    }

    @Transactional
    public void removerTrilha(Long grupoId, Long trilhaId, Usuario usuario) {
        GrupoEstudo grupo = buscarGrupoOuErro(grupoId);
        validarLider(grupo, usuario);

        grupoTrilhaRepository.findByGrupoIdAndTrilhaId(grupoId, trilhaId)
                .ifPresent(grupoTrilhaRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<GrupoMembro> listarMembros(Long grupoId) {
        return grupoMembroRepository.findByGrupoIdOrderByEntrouEmAsc(grupoId);
    }

    @Transactional(readOnly = true)
    public List<GrupoTrilha> listarTrilhas(Long grupoId) {
        return grupoTrilhaRepository.findByGrupoIdOrderByAtribuidaEmDesc(grupoId);
    }

    @Transactional(readOnly = true)
    public long contarMembros(Long grupoId) {
        return grupoMembroRepository.countByGrupoId(grupoId);
    }

    @Transactional(readOnly = true)
    public long contarTrilhas(Long grupoId) {
        return grupoTrilhaRepository.countByGrupoId(grupoId);
    }

    /**
     * Calcula o progresso de cada membro nas trilhas atribuídas ao grupo em consultas em lote (sem N+1).
     * Retorna mapa: usuarioId -> lista de ProgressoTrilhaResumo por trilha do grupo.
     */
    @Transactional(readOnly = true)
    public Map<Long, List<ProgressoTrilhaResumo>> calcularProgressoMembros(Long grupoId, Usuario usuario) {
        GrupoEstudo grupo = buscarComAcesso(grupoId, usuario);

        List<GrupoMembro> membros = grupoMembroRepository.findByGrupoIdOrderByEntrouEmAsc(grupo.getId());
        List<GrupoTrilha> trilhasGrupo = grupoTrilhaRepository.findByGrupoIdOrderByAtribuidaEmDesc(grupo.getId());

        if (membros.isEmpty() || trilhasGrupo.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Long> usuarioIds = membros.stream().map(m -> m.getUsuario().getId()).toList();
        List<Long> trilhaIds = trilhasGrupo.stream().map(gt -> gt.getTrilha().getId()).toList();

        // 1 consulta em lote para contar total de itens por trilha
        Map<Long, Integer> totalPorTrilha = new HashMap<>();
        for (ItemTrilha item : itemTrilhaRepository.findByTrilhaIdIn(trilhaIds)) {
            totalPorTrilha.merge(item.getTrilha().getId(), 1, Integer::sum);
        }

        // 1 consulta em lote para contar itens concluídos por (usuarioId, trilhaId)
        Map<Long, Map<Long, Integer>> concluidasPorUsuarioTrilha = new HashMap<>();
        List<ProgressoItemTrilha> progressos = progressoItemTrilhaRepository
                .findByUsuarioIdInAndItemTrilhaTrilhaIdInAndConcluidoTrue(usuarioIds, trilhaIds);

        for (ProgressoItemTrilha p : progressos) {
            Long uid = p.getUsuario().getId();
            Long tid = p.getItemTrilha().getTrilha().getId();
            concluidasPorUsuarioTrilha
                    .computeIfAbsent(uid, k -> new HashMap<>())
                    .merge(tid, 1, Integer::sum);
        }

        Map<Long, List<ProgressoTrilhaResumo>> resultado = new LinkedHashMap<>();
        for (Long uid : usuarioIds) {
            Map<Long, Integer> porTrilha = concluidasPorUsuarioTrilha.getOrDefault(uid, Collections.emptyMap());
            List<ProgressoTrilhaResumo> lista = trilhaIds.stream()
                    .map(tid -> new ProgressoTrilhaResumo(
                            tid,
                            porTrilha.getOrDefault(tid, 0),
                            totalPorTrilha.getOrDefault(tid, 0)))
                    .toList();
            resultado.put(uid, lista);
        }
        return resultado;
    }

    @Transactional(readOnly = true)
    public PapelGrupo obterPapelUsuario(GrupoEstudo grupo, Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        if (grupo.getLider() != null && grupo.getLider().getId().equals(usuario.getId())) {
            return PapelGrupo.LIDER;
        }
        return grupoMembroRepository.findByGrupoIdAndUsuarioId(grupo.getId(), usuario.getId())
                .map(GrupoMembro::getPapel)
                .orElse(null);
    }

    // ── Validações de Acesso ────────────────────────────────────────────────

    private void exigirAutenticado(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalStateException("Usuário precisa estar autenticado para esta operação.");
        }
    }

    private GrupoEstudo buscarGrupoOuErro(Long grupoId) {
        return grupoEstudoRepository.findWithLiderById(grupoId)
                .orElseThrow(() -> new IllegalArgumentException("Grupo de estudo não encontrado com ID: " + grupoId));
    }

    private void validarMembro(GrupoEstudo grupo, Usuario usuario) {
        exigirAutenticado(usuario);
        if (obterPapelUsuario(grupo, usuario) == null) {
            throw new SecurityException("Apenas membros deste grupo podem visualizar seus dados.");
        }
    }

    private void validarLider(GrupoEstudo grupo, Usuario usuario) {
        exigirAutenticado(usuario);
        if (obterPapelUsuario(grupo, usuario) != PapelGrupo.LIDER) {
            throw new SecurityException("Apenas o líder do grupo pode realizar esta ação.");
        }
    }

    private String gerarCodigoConviteUnico() {
        String codigo;
        do {
            StringBuilder sb = new StringBuilder(8);
            for (int i = 0; i < 8; i++) {
                sb.append(ALFABETO_CONVITE.charAt(SECURE_RANDOM.nextInt(ALFABETO_CONVITE.length())));
            }
            codigo = sb.toString();
        } while (grupoEstudoRepository.existsByCodigoConvite(codigo));
        return codigo;
    }
}
