package br.com.joaomu.entity.repositorio;

import br.com.joaomu.entity.questao.Questao;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "repositorio_questoes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"repositorio_id", "questao_id"})
})
public class RepositorioQuestao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repositorio_id", nullable = false)
    private Repositorio repositorio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "questao_id", nullable = false)
    private Questao questao;

    @Column(name = "adicionado_em", nullable = false)
    private LocalDateTime adicionadoEm;

    public RepositorioQuestao() {
    }

    public RepositorioQuestao(Repositorio repositorio, Questao questao) {
        this.repositorio = repositorio;
        this.questao = questao;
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

    public Questao getQuestao() {
        return questao;
    }

    public void setQuestao(Questao questao) {
        this.questao = questao;
    }

    public LocalDateTime getAdicionadoEm() {
        return adicionadoEm;
    }

    public void setAdicionadoEm(LocalDateTime adicionadoEm) {
        this.adicionadoEm = adicionadoEm;
    }
}
