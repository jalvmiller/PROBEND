package br.com.joaomu.entity.repositorio;

import br.com.joaomu.entity.trilha.Trilha;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "repositorio_trilhas", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"repositorio_id", "trilha_id"})
})
public class RepositorioTrilha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repositorio_id", nullable = false)
    private Repositorio repositorio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trilha_id", nullable = false)
    private Trilha trilha;

    @Column(name = "adicionado_em", nullable = false)
    private LocalDateTime adicionadoEm;

    public RepositorioTrilha() {
    }

    public RepositorioTrilha(Repositorio repositorio, Trilha trilha) {
        this.repositorio = repositorio;
        this.trilha = trilha;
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

    public Trilha getTrilha() {
        return trilha;
    }

    public void setTrilha(Trilha trilha) {
        this.trilha = trilha;
    }

    public LocalDateTime getAdicionadoEm() {
        return adicionadoEm;
    }

    public void setAdicionadoEm(LocalDateTime adicionadoEm) {
        this.adicionadoEm = adicionadoEm;
    }
}
