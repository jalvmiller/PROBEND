package br.com.joaomu.entity.repositorio;

import br.com.joaomu.entity.usuario.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "repositorio_membros", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"repositorio_id", "usuario_id"})
})
public class RepositorioMembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repositorio_id", nullable = false)
    private Repositorio repositorio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PapelRepositorio papel = PapelRepositorio.LEITOR;

    @Column(name = "adicionado_em", nullable = false)
    private LocalDateTime adicionadoEm;

    public RepositorioMembro() {
    }

    public RepositorioMembro(Repositorio repositorio, Usuario usuario, PapelRepositorio papel) {
        this.repositorio = repositorio;
        this.usuario = usuario;
        this.papel = papel != null ? papel : PapelRepositorio.LEITOR;
        this.adicionadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Repositorio getRepositorio() {
        return repositorio;
    }

    public void setRepositorio(Repositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public PapelRepositorio getPapel() {
        return papel;
    }

    public void setPapel(PapelRepositorio papel) {
        this.papel = papel;
    }

    public LocalDateTime getAdicionadoEm() {
        return adicionadoEm;
    }

    public void setAdicionadoEm(LocalDateTime adicionadoEm) {
        this.adicionadoEm = adicionadoEm;
    }
}
