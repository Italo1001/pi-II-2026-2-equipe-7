package backend.dto;

public record TermoResponse(
    Long id,
    String termo,
    String significado,
    String explicacaoClara,
    String fonte,
    Long categoriaId,
    Long areaId,
    boolean ativo
) {
    public TermoResponse(Long id, String termo, String significado, Long categoriaId, Long areaId) {
        this(id, termo, significado, null, null, categoriaId, areaId, true);
    }
}
