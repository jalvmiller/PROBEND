package br.com.joaomu.entity.grupo;

import br.com.joaomu.entity.usuario.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grupo_membros", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"grupo_id", "usuario_id"})
})
public class GrupoMembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoEstudo grupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PapelGrupo papel = PapelGrupo.MEMBRO;

    @Column(name = "entrou_em", nullable = false)
    private LocalDateTime entrouEm;

    public GrupoMembro() {
    }

    public GrupoMembro(GrupoEstudo grupo, Usuario usuario, PapelGrupo papel) {
        this.grupo = grupo;
        this.usuario = usuario;
        this.papel = papel != null ? papel : PapelGrupo.MEMBRO;
        this.entrouEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GrupoEstudo getGrupo() {
        return grupo;
    }

    public void setGrupo(GrupoEstudo grupo) {
        this.grupo = grupo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public PapelGrupo getPapel() {
        return papel;
    }

    public void setPapel(PapelGrupo papel) {
        this.papel = papel;
    }

    public LocalDateTime getEntrouEm() {
        return entrouEm;
    }

    public void setEntrouEm(LocalDateTime entrouEm) {
        this.entrouEm = entrouEm;
    }
}
