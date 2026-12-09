package br.com.joaomu.entity.repositorio;

import br.com.joaomu.entity.usuario.Usuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "repositorios")
public class Repositorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VisibilidadeRepositorio visibilidade = VisibilidadeRepositorio.PRIVADO;

    @Column(name = "token_compartilhamento", unique = true, length = 64)
    private String tokenCompartilhamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario criador;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @OneToMany(mappedBy = "repositorio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RepositorioQuestao> questoes = new ArrayList<>();

    @OneToMany(mappedBy = "repositorio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RepositorioTrilha> trilhas = new ArrayList<>();

    @OneToMany(mappedBy = "repositorio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RepositorioMembro> membros = new ArrayList<>();

    public Repositorio() {
    }

    public Repositorio(String titulo, String descricao, String slug, VisibilidadeRepositorio visibilidade, Usuario criador) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.slug = slug;
        this.visibilidade = visibilidade != null ? visibilidade : VisibilidadeRepositorio.PRIVADO;
        this.criador = criador;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public VisibilidadeRepositorio getVisibilidade() {
        return visibilidade;
    }

    public void setVisibilidade(VisibilidadeRepositorio visibilidade) {
        this.visibilidade = visibilidade;
    }

    public String getTokenCompartilhamento() {
        return tokenCompartilhamento;
    }

    public void setTokenCompartilhamento(String tokenCompartilhamento) {
        this.tokenCompartilhamento = tokenCompartilhamento;
    }

    public Usuario getCriador() {
        return criador;
    }

    public void setCriador(Usuario criador) {
        this.criador = criador;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public List<RepositorioQuestao> getQuestoes() {
        return questoes;
    }

    public void setQuestoes(List<RepositorioQuestao> questoes) {
        this.questoes = questoes;
    }

    public List<RepositorioTrilha> getTrilhas() {
        return trilhas;
    }

    public void setTrilhas(List<RepositorioTrilha> trilhas) {
        this.trilhas = trilhas;
    }

    public List<RepositorioMembro> getMembros() {
        return membros;
    }

    public void setMembros(List<RepositorioMembro> membros) {
        this.membros = membros;
    }
}
