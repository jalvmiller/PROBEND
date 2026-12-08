package br.com.joaomu.controller.comunidade;

import br.com.joaomu.dto.questao.QuestaoResponse;
import br.com.joaomu.dto.repositorio.*;
import br.com.joaomu.dto.trilha.TrilhaResponse;
import br.com.joaomu.entity.repositorio.PapelRepositorio;
import br.com.joaomu.entity.repositorio.Repositorio;
import br.com.joaomu.entity.repositorio.RepositorioMembro;
import br.com.joaomu.entity.trilha.Trilha;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.service.comunidade.RepositorioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/repositorios")
public class RepositorioRestController {

    private final RepositorioService repositorioService;

    public RepositorioRestController(RepositorioService repositorioService) {
        this.repositorioService = repositorioService;
    }

    @GetMapping("/publicos")
    public ResponseEntity<List<RepositorioResumoResponse>> listarPublicos() {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        List<RepositorioResumoResponse> resumos = repositorioService.listarPublicos(usuario).stream()
                .map(repo -> montarResumo(repo, usuario))
                .toList();
        return ResponseEntity.ok(resumos);
    }

    @GetMapping("/meus")
    public ResponseEntity<List<RepositorioResumoResponse>> listarMeus() {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        List<RepositorioResumoResponse> resumos = repositorioService.listarMeusECompartilhados(usuario).stream()
                .map(repo -> montarResumo(repo, usuario))
                .toList();
        return ResponseEntity.ok(resumos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepositorioDetalheResponse> buscarPorId(
            @PathVariable Long id,
            @RequestParam(required = false) String token) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Repositorio repo = repositorioService.buscarPorIdComAcesso(id, token, usuario);
        return ResponseEntity.ok(montarDetalhe(repo, usuario));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<RepositorioDetalheResponse> buscarPorSlug(
            @PathVariable String slug,
            @RequestParam(required = false) String token) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Repositorio repo = repositorioService.buscarPorSlugComAcesso(slug, token, usuario);
        return ResponseEntity.ok(montarDetalhe(repo, usuario));
    }

    @GetMapping("/link/{token}")
    public ResponseEntity<RepositorioDetalheResponse> buscarPorLink(@PathVariable String token) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Repositorio repo = repositorioService.buscarPorTokenCompartilhamento(token, usuario);
        return ResponseEntity.ok(montarDetalhe(repo, usuario));
    }

    @PostMapping
    public ResponseEntity<RepositorioResumoResponse> criar(@Valid @RequestBody RepositorioRequest request) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Repositorio criado = repositorioService.criar(
                request.titulo(),
                request.descricao(),
                request.visibilidade(),
                usuario
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(montarResumo(criado, usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepositorioResumoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody RepositorioRequest request) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Repositorio atualizado = repositorioService.atualizar(
                id,
                request.titulo(),
                request.descricao(),
                request.visibilidade(),
                usuario
        );
        return ResponseEntity.ok(montarResumo(atualizado, usuario));
    }

    @PostMapping("/{id}/regenerar-token")
    public ResponseEntity<RepositorioResumoResponse> regenerarToken(@PathVariable Long id) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Repositorio atualizado = repositorioService.regenerarToken(id, usuario);
        return ResponseEntity.ok(montarResumo(atualizado, usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        repositorioService.excluir(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/questoes/{questaoId}")
    public ResponseEntity<Void> adicionarQuestao(@PathVariable Long id, @PathVariable Long questaoId) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        repositorioService.adicionarQuestao(id, questaoId, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}/questoes/{questaoId}")
    public ResponseEntity<Void> removerQuestao(@PathVariable Long id, @PathVariable Long questaoId) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        repositorioService.removerQuestao(id, questaoId, usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/trilhas/{trilhaId}")
    public ResponseEntity<Void> adicionarTrilha(@PathVariable Long id, @PathVariable Long trilhaId) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        repositorioService.adicionarTrilha(id, trilhaId, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{id}/trilhas/{trilhaId}")
    public ResponseEntity<Void> removerTrilha(@PathVariable Long id, @PathVariable Long trilhaId) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        repositorioService.removerTrilha(id, trilhaId, usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/trilhas/{trilhaId}/clonar")
    public ResponseEntity<TrilhaResponse> clonarTrilha(
            @PathVariable Long id,
            @PathVariable Long trilhaId,
            @RequestParam(required = false) String token) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        Trilha copia = repositorioService.clonarTrilhaParaUsuario(id, trilhaId, token, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(TrilhaResponse.fromEntity(copia, null));
    }

    @PostMapping("/{id}/membros")
    public ResponseEntity<RepositorioMembroResponse> adicionarMembro(
            @PathVariable Long id,
            @Valid @RequestBody RepositorioMembroRequest request) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        RepositorioMembro membro = repositorioService.adicionarOuAtualizarMembro(
                id,
                request.username(),
                request.papel(),
                usuario
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(RepositorioMembroResponse.fromEntity(membro));
    }

    @DeleteMapping("/{id}/membros/{usuarioId}")
    public ResponseEntity<Void> removerMembro(@PathVariable Long id, @PathVariable Long usuarioId) {
        Usuario usuario = repositorioService.resolverUsuarioAtual();
        repositorioService.removerMembro(id, usuarioId, usuario);
        return ResponseEntity.noContent().build();
    }

    private RepositorioResumoResponse montarResumo(Repositorio repo, Usuario usuario) {
        PapelRepositorio papel = repositorioService.obterPapelUsuario(repo, usuario);
        return RepositorioResumoResponse.fromEntity(
                repo,
                papel,
                repositorioService.contarQuestoes(repo.getId()),
                repositorioService.contarTrilhas(repo.getId()),
                repositorioService.contarMembros(repo.getId())
        );
    }

    private RepositorioDetalheResponse montarDetalhe(Repositorio repo, Usuario usuario) {
        PapelRepositorio papel = repositorioService.obterPapelUsuario(repo, usuario);
        List<QuestaoResponse> questoes = repositorioService.listarQuestoes(repo.getId()).stream()
                .map(rq -> QuestaoResponse.fromEntity(rq.getQuestao()))
                .toList();
        List<TrilhaResponse> trilhas = repositorioService.listarTrilhas(repo.getId()).stream()
                .map(rt -> TrilhaResponse.fromEntity(rt.getTrilha(), null))
                .toList();
        List<RepositorioMembroResponse> membros = papel != null
                ? repositorioService.listarMembros(repo.getId()).stream()
                        .map(RepositorioMembroResponse::fromEntity)
                        .toList()
                : List.of();
        return RepositorioDetalheResponse.fromEntity(repo, papel, questoes, trilhas, membros);
    }
}
