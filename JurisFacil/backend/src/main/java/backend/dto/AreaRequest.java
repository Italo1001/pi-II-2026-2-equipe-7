package backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Criar ou editar área do Direito: nome e descrição curta exibida no cartão da página inicial. */
public record AreaRequest(
    @NotBlank @Size(max = 100) String nome,
    @Size(max = 200) String descricao
) {
}
