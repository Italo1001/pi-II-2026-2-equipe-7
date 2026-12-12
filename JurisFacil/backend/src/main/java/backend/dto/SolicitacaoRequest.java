package backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** {@code website} é um campo escondido no formulário: pessoas não o veem, robôs costumam preenchê-lo. */
public record SolicitacaoRequest(
    @NotBlank(message = "Informe o termo.") @Size(max = 120, message = "O termo deve ter no máximo 120 caracteres.") String termo,
    @Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres.") String comentario,
    String website) {
}
