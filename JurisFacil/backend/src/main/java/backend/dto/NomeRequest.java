package backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo para criar ou renomear área do Direito e categoria. */
public record NomeRequest(@NotBlank @Size(max = 100) String nome) {
}
