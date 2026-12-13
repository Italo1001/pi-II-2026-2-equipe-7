package backend.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TermoRequest(
    @NotBlank @Size(max = 150) String termo,
    @NotBlank @Size(max = 10000) String significado,
    @Size(max = 10000) String explicacaoClara,
    @Size(max = 255) String fonte,
    // Opcional: o painel usa só as áreas do Direito. Ao editar sem categoria, o termo mantém a que já tinha.
    @Positive Long categoriaId,
    @NotNull @Positive Long areaId,
    // Opcional: ao criar, ausente significa ativo; ao editar, mantém o estado atual.
    Boolean ativo,
    @Size(max = 100) List<@NotNull @Valid AlteracaoExemplo> exemplos
) {
    // Apenas mudanças explícitas: itens omitidos permanecem intactos.
    public record AlteracaoExemplo(@Positive Long id, @Size(max = 5000) String texto, Boolean remover) {}

    public TermoRequest(String termo, String significado, String explicacaoClara, String fonte,
                        Long categoriaId, Long areaId, Boolean ativo) {
        this(termo, significado, explicacaoClara, fonte, categoriaId, areaId, ativo, null);
    }

    public TermoRequest(String termo, String significado, Long categoriaId, Long areaId) {
        this(termo, significado, null, null, categoriaId, areaId, null);
    }
}
