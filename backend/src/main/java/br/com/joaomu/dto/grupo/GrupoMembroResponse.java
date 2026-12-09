package br.com.joaomu.dto.grupo;

import br.com.joaomu.entity.grupo.GrupoMembro;
import br.com.joaomu.entity.grupo.PapelGrupo;
import br.com.joaomu.entity.usuario.Usuario;

import java.time.LocalDateTime;
import java.util.List;

public record GrupoMembroResponse(
        Long usuarioId,
        String username,
        String nome,
        String avatar,
        PapelGrupo papel,
        LocalDateTime entrouEm,
        List<GrupoProgressoTrilhaResponse> progressos
) {
    public static GrupoMembroResponse fromEntity(GrupoMembro membro, List<GrupoProgressoTrilhaResponse> progressos) {
        Usuario u = membro.getUsuario();
        return new GrupoMembroResponse(
                u.getId(),
                u.getUsername(),
                u.getNome(),
                u.getAvatar(),
                membro.getPapel(),
                membro.getEntrouEm(),
                progressos != null ? progressos : List.of()
        );
    }
}
