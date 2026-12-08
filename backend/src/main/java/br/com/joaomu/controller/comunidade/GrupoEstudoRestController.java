package br.com.joaomu.controller.comunidade;

import br.com.joaomu.dto.grupo.*;
import br.com.joaomu.entity.grupo.GrupoEstudo;
import br.com.joaomu.entity.grupo.GrupoTrilha;
import br.com.joaomu.entity.grupo.PapelGrupo;
import br.com.joaomu.entity.usuario.Usuario;
import br.com.joaomu.service.comunidade.GrupoEstudoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/grupos")
public class GrupoEstudoRestController {

    private final GrupoEstudoService grupoEstudoService;

    public GrupoEstudoRestController(GrupoEstudoService grupoEstudoService) {
        this.grupoEstudoService = grupoEstudoService;
    }

    @GetMapping
    public ResponseEntity<List<GrupoEstudoResumoResponse>> listarMeusGrupos() {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        List<GrupoEstudoResumoResponse> resumos = grupoEstudoService.listarMeusGrupos(usuario).stream()
                .map(g -> montarResumo(g, usuario))
                .toList();
        return ResponseEntity.ok(resumos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrupoEstudoDetalheResponse> buscarPorId(@PathVariable Long id) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        GrupoEstudo grupo = grupoEstudoService.buscarComAcesso(id, usuario);
        return ResponseEntity.ok(montarDetalhe(grupo, usuario));
    }

    @PostMapping
    public ResponseEntity<GrupoEstudoResumoResponse> criar(@Valid @RequestBody GrupoEstudoRequest request) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        GrupoEstudo criado = grupoEstudoService.criar(request.nome(), request.descricao(), usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(montarResumo(criado, usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GrupoEstudoResumoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody GrupoEstudoRequest request) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        GrupoEstudo atualizado = grupoEstudoService.atualizar(id, request.nome(), request.descricao(), usuario);
        return ResponseEntity.ok(montarResumo(atualizado, usuario));
    }

    @PostMapping("/{id}/regenerar-codigo")
    public ResponseEntity<GrupoEstudoResumoResponse> regenerarCodigo(@PathVariable Long id) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        GrupoEstudo atualizado = grupoEstudoService.regenerarCodigoConvite(id, usuario);
        return ResponseEntity.ok(montarResumo(atualizado, usuario));
    }

    @PostMapping("/entrar")
    public ResponseEntity<GrupoEstudoResumoResponse> entrar(@Valid @RequestBody GrupoEntrarRequest request) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        GrupoEstudo grupo = grupoEstudoService.entrarPorCodigo(request.codigoConvite(), usuario);
        return ResponseEntity.ok(montarResumo(grupo, usuario));
    }

    @PostMapping("/{id}/sair")
    public ResponseEntity<Void> sair(@PathVariable Long id) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        grupoEstudoService.sairDoGrupo(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        grupoEstudoService.excluirGrupo(id, usuario);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/membros/{usuarioId}")
    public ResponseEntity<Void> removerMembro(@PathVariable Long id, @PathVariable Long usuarioId) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        grupoEstudoService.removerMembro(id, usuarioId, usuario);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/trilhas")
    public ResponseEntity<GrupoTrilhaResponse> atribuirTrilha(
            @PathVariable Long id,
            @Valid @RequestBody GrupoTrilhaRequest request) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        GrupoTrilha atribuida = grupoEstudoService.atribuirTrilha(id, request.trilhaId(), request.prazo(), usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(GrupoTrilhaResponse.fromEntity(atribuida));
    }

    @DeleteMapping("/{id}/trilhas/{trilhaId}")
    public ResponseEntity<Void> removerTrilha(@PathVariable Long id, @PathVariable Long trilhaId) {
        Usuario usuario = grupoEstudoService.resolverUsuarioAtual();
        grupoEstudoService.removerTrilha(id, trilhaId, usuario);
        return ResponseEntity.noContent().build();
    }

    private GrupoEstudoResumoResponse montarResumo(GrupoEstudo grupo, Usuario usuario) {
        PapelGrupo papel = grupoEstudoService.obterPapelUsuario(grupo, usuario);
        return GrupoEstudoResumoResponse.fromEntity(
                grupo,
                papel,
                grupoEstudoService.contarMembros(grupo.getId()),
                grupoEstudoService.contarTrilhas(grupo.getId())
        );
    }

    private GrupoEstudoDetalheResponse montarDetalhe(GrupoEstudo grupo, Usuario usuario) {
        PapelGrupo papel = grupoEstudoService.obterPapelUsuario(grupo, usuario);
        Map<Long, List<GrupoEstudoService.ProgressoTrilhaResumo>> progressos =
                grupoEstudoService.calcularProgressoMembros(grupo.getId(), usuario);

        List<GrupoMembroResponse> membros = grupoEstudoService.listarMembros(grupo.getId()).stream()
                .map(m -> {
                    List<GrupoProgressoTrilhaResponse> progUsuario = progressos
                            .getOrDefault(m.getUsuario().getId(), Collections.emptyList())
                            .stream()
                            .map(p -> new GrupoProgressoTrilhaResponse(p.trilhaId(), p.concluidas(), p.total()))
                            .toList();
                    return GrupoMembroResponse.fromEntity(m, progUsuario);
                })
                .toList();

        List<GrupoTrilhaResponse> trilhas = grupoEstudoService.listarTrilhas(grupo.getId()).stream()
                .map(GrupoTrilhaResponse::fromEntity)
                .toList();

        return GrupoEstudoDetalheResponse.fromEntity(grupo, papel, membros, trilhas);
    }
}
