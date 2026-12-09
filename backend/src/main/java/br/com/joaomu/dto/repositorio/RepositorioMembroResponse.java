package br.com.joaomu.dto.repositorio;

import br.com.joaomu.entity.repositorio.PapelRepositorio;
import br.com.joaomu.entity.repositorio.RepositorioMembro;
import br.com.joaomu.entity.usuario.Usuario;

import java.time.LocalDateTime;

public record RepositorioMembroResponse(
        Long usuarioId,
        String username,
        String nome,
        String avatar,
        PapelRepositorio papel,
        LocalDateTime adicionadoEm
) {
    public static RepositorioMembroResponse fromEntity(RepositorioMembro membro) {
        Usuario u = membro.getUsuario();
        return new RepositorioMembroResponse(
                u.getId(),
                u.getUsername(),
                u.getNome(),
                u.getAvatar(),
                membro.getPapel(),
                membro.getAdicionadoEm()
        );
    }
}
