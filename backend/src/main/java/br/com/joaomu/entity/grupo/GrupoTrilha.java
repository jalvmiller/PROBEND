package br.com.joaomu.entity.grupo;

import br.com.joaomu.entity.trilha.Trilha;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "grupo_trilhas", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"grupo_id", "trilha_id"})
})
public class GrupoTrilha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoEstudo grupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trilha_id", nullable = false)
    private Trilha trilha;

    @Column(name = "prazo")
    private LocalDateTime prazo;

    @Column(name = "atribuida_em", nullable = false)
    private LocalDateTime atribuidaEm;

    public GrupoTrilha() {
    }

    public GrupoTrilha(GrupoEstudo grupo, Trilha trilha, LocalDateTime prazo) {
        this.grupo = grupo;
        this.trilha = trilha;
        this.prazo = prazo;
        this.atribuidaEm = LocalDateTime.now();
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

    public Trilha getTrilha() {
        return trilha;
    }

    public void setTrilha(Trilha trilha) {
        this.trilha = trilha;
    }

    public LocalDateTime getPrazo() {
        return prazo;
    }

    public void setPrazo(LocalDateTime prazo) {
        this.prazo = prazo;
    }

    public LocalDateTime getAtribuidaEm() {
        return atribuidaEm;
    }

    public void setAtribuidaEm(LocalDateTime atribuidaEm) {
        this.atribuidaEm = atribuidaEm;
    }
}
