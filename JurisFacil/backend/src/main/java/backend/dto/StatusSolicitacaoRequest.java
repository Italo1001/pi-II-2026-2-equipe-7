package backend.dto;

import backend.model.StatusSolicitacao;
import jakarta.validation.constraints.NotNull;

public record StatusSolicitacaoRequest(@NotNull(message = "Informe a situação.") StatusSolicitacao status) {
}
