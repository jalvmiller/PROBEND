package br.com.joaomu.entity.questao;

import br.com.joaomu.entity.resolucao.Resolucao;
import br.com.joaomu.entity.usuario.Usuario;
import jakarta.persistence.*;
import java.util.List;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "questoes")
public class Questao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String enunciado;

    // Coluna que receberá a URL proxy da imagem
    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    // Coluna que receberá a URL proxy de um PDF genérico anexado à questão
    @Column(name = "anexo_pdf_url", length = 500)
    private String anexoPdfUrl;

    @Column(nullable = false)
    private String materia;

    private String assunto;

    @Column(nullable = false)
    private Integer dificuldade;

    private String fonte;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario autor;

    private Integer upvotes = 0;

    @Column(columnDefinition = "TEXT")
    private String trechoCodigo;

    @Column(length = 50)
    private String linguagemCodigo;

    private Boolean solucionada = false;

    @Column(name = "resolucao_aceita_id")
    private Long resolucaoAceitaId;

    @Column(name = "data_insercao")
    private java.time.LocalDateTime dataInsercao;

    // Flag de isolamento: TRUE = conteúdo do seeder (visível a todos);
    // FALSE = conteúdo de usuário/visitante (visível só ao autor)
    // NUNCA confiar no valor vindo do cliente, o service sempre força FALSE
    @Column(name = "is_seeder_content", nullable = false)
    private boolean seederContent = false;

    // Contagem otimizada de resoluções calculada diretamente no SELECT via subquery (evita N+1 e Lazy Loading)
    @org.hibernate.annotations.Formula("(SELECT COUNT(r.id) FROM resolucoes r WHERE r.questao_id = id)")
    private Integer numeroResolucoes = 0;

    // Cascade = todas as ações que acontecerem na
    // questão vão acontecer nas resoluções
    // orphanRemoval = true = se deletar uma questão, deleta as resoluções
    @OneToMany(mappedBy = "questao", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Resolucao> resolucoes = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.dataInsercao == null) {
            this.dataInsercao = java.time.LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public String getAnexoPdfUrl() {
        return anexoPdfUrl;
    }

    public void setAnexoPdfUrl(String anexoPdfUrl) {
        this.anexoPdfUrl = anexoPdfUrl;
    }

    public Long getResolucaoAceitaId() {
        return resolucaoAceitaId;
    }

    public void setResolucaoAceitaId(Long resolucaoAceitaId) {
        this.resolucaoAceitaId = resolucaoAceitaId;
    }

    public String getMateria() {
        return materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    public String getAssunto() {
        return assunto;
    }

    public void setAssunto(String assunto) {
        this.assunto = assunto;
    }

    public Integer getDificuldade() {
        return dificuldade;
    }

    public void setDificuldade(Integer dificuldade) {
        this.dificuldade = dificuldade;
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public Integer getUpvotes() {
        return upvotes;
    }

    public void setUpvotes(Integer upvotes) {
        this.upvotes = upvotes;
    }

    public String getTrechoCodigo() {
        return trechoCodigo;
    }

    public void setTrechoCodigo(String trechoCodigo) {
        this.trechoCodigo = trechoCodigo;
    }

    public String getLinguagemCodigo() {
        return linguagemCodigo;
    }

    public void setLinguagemCodigo(String linguagemCodigo) {
        this.linguagemCodigo = linguagemCodigo;
    }

    public Boolean isSolucionada() {
        return solucionada != null && solucionada;
    }

    public void setSolucionada(Boolean solucionada) {
        this.solucionada = solucionada;
    }

    public List<Resolucao> getResolucoes() {
        return resolucoes;
    }

    public void setResolucoes(List<Resolucao> resolucoes) {
        this.resolucoes = resolucoes;
    }

    public java.time.LocalDateTime getDataInsercao() {
        return dataInsercao;
    }

    public void setDataInsercao(java.time.LocalDateTime dataInsercao) {
        this.dataInsercao = dataInsercao;
    }

    public boolean isSeederContent() {
        return seederContent;
    }

    public void setSeederContent(boolean seederContent) {
        this.seederContent = seederContent;
    }

    public Integer getNumeroResolucoes() {
        return this.numeroResolucoes != null ? this.numeroResolucoes : 0;
    }

    public void setNumeroResolucoes(Integer numeroResolucoes) {
        this.numeroResolucoes = numeroResolucoes;
    }
}