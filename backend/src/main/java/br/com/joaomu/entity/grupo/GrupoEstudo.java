package br.com.joaomu.entity.grupo;

import br.com.joaomu.entity.usuario.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "grupos_estudo")
public class GrupoEstudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "codigo_convite", nullable = false, unique = true, length = 24)
    private String codigoConvite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lider_id", nullable = false)
    private Usuario lider;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @OneToMany(mappedBy = "grupo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrupoMembro> membros = new ArrayList<>();

    @OneToMany(mappedBy = "grupo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrupoTrilha> trilhas = new ArrayList<>();

    public GrupoEstudo() {
    }

    public GrupoEstudo(String nome, String descricao, String codigoConvite, Usuario lider) {
        this.nome = nome;
        this.descricao = descricao;
        this.codigoConvite = codigoConvite;
        this.lider = lider;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCodigoConvite() {
        return codigoConvite;
    }

    public void setCodigoConvite(String codigoConvite) {
        this.codigoConvite = codigoConvite;
    }

    public Usuario getLider() {
        return lider;
    }

    public void setLider(Usuario lider) {
        this.lider = lider;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public List<GrupoMembro> getMembros() {
        return membros;
    }

    public void setMembros(List<GrupoMembro> membros) {
        this.membros = membros;
    }

    public List<GrupoTrilha> getTrilhas() {
        return trilhas;
    }

    public void setTrilhas(List<GrupoTrilha> trilhas) {
        this.trilhas = trilhas;
    }
}
