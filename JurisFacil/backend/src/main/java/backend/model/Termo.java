package backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "termo")
public class Termo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "definicao_tecnica", nullable = false, columnDefinition = "TEXT")
    private String significado;

    // A coluna foi criada sem aspas no schema.sql, por isso o PostgreSQL a guarda em minúsculas.
    @Column(name = "explicacaoclara", columnDefinition = "TEXT")
    private String explicacaoClara;

    @Column(name = "fonte", length = 255)
    private String fonte;

    // Termos inativos não aparecem nas rotas públicas.
    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_direito_id", nullable = false)
    private AreaDireito area;

    // Opcional desde que o painel passou a usar só as áreas do Direito (migração 006).
    @ManyToOne
    @jakarta.persistence.JoinTable(name = "termo_categoria",
            joinColumns = @JoinColumn(name = "termo_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id"))
    private Categoria categoria;

    public Termo() {
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSignificado() {
        return significado;
    }

    public String getExplicacaoClara() {
        return explicacaoClara;
    }

    public String getFonte() {
        return fonte;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    // Identificadores usados pelo formulário de edição do painel.
    public Long getAreaId() {
        return area != null ? area.getId() : null;
    }

    public Long getCategoriaId() {
        return categoria != null ? categoria.getId() : null;
    }

    public String getArea() {
        return area != null ? area.getNome() : null;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setSignificado(String significado) {
        this.significado = significado;
    }

    public void setExplicacaoClara(String explicacaoClara) {
        this.explicacaoClara = explicacaoClara;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }

    @JsonIgnore
    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    @JsonIgnore
    public AreaDireito getAreaDireito() {
        return area;
    }

    public void setAreaDireito(AreaDireito areaDireito) {
        this.area = areaDireito;
    }
}
