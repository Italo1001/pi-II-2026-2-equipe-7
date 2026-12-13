package backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ExemploRequest(
    @NotBlank @Size(max = 5000) String texto
) {
}
