package backend.dto;

import java.time.Instant;

import backend.model.SolicitacaoTermo;
import backend.model.StatusSolicitacao;

public record SolicitacaoResponse(Long id, String termo, String comentario, StatusSolicitacao status,
        int quantidade, Instant criadoEm, Instant atualizadoEm) {

    public static SolicitacaoResponse de(SolicitacaoTermo s) {
        return new SolicitacaoResponse(s.getId(), s.getTermo(), s.getComentario(), s.getStatus(),
            s.getQuantidade(), s.getCriadoEm(), s.getAtualizadoEm());
    }
}
