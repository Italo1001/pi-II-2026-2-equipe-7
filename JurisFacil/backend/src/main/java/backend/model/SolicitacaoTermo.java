package backend.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Pedido de um visitante para incluir um termo que ele não encontrou. */
@Entity
@Table(name = "solicitacao_termo")
public class SolicitacaoTermo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String termo;

    @Column(length = 500)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSolicitacao status = StatusSolicitacao.PENDENTE;

    /** Quantas vezes o mesmo termo foi pedido enquanto o chamado está pendente. */
    @Column(nullable = false)
    private int quantidade = 1;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm = Instant.now();

    public SolicitacaoTermo() {
    }

    public SolicitacaoTermo(String termo, String comentario) {
        this.termo = termo;
        this.comentario = comentario;
    }

    public Long getId() { return id; }
    public String getTermo() { return termo; }
    public String getComentario() { return comentario; }
    public StatusSolicitacao getStatus() { return status; }
    public int getQuantidade() { return quantidade; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }

    public void setStatus(StatusSolicitacao status) {
        this.status = status;
        this.atualizadoEm = Instant.now();
    }

    public void contarNovoPedido() {
        this.quantidade++;
        this.atualizadoEm = Instant.now();
    }
}
