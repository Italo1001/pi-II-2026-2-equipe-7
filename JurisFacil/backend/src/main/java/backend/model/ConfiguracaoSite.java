package backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Ajustes visuais do site editáveis pelo painel, guardados como chave e valor. */
@Entity
@Table(name = "configuracao_site")
public class ConfiguracaoSite {

    public static final String HERO_IMAGEM_URL = "hero_imagem_url";
    /** E-mail que recebe os pedidos de novos termos; sem valor, vai para o administrador master. */
    public static final String EMAIL_PEDIDOS = "email_pedidos";

    @Id
    @Column(length = 50)
    private String chave;

    @Column(length = 500)
    private String valor;

    public ConfiguracaoSite() {
    }

    public ConfiguracaoSite(String chave, String valor) {
        this.chave = chave;
        this.valor = valor;
    }

    public String getChave() {
        return chave;
    }

    public String getValor() {
        return valor;
    }

    public void setValor(String valor) {
        this.valor = valor;
    }
}
