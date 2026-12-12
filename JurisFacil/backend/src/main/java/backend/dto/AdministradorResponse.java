package backend.dto;

public record AdministradorResponse(Long id, String nome, String email, boolean master) {

    public AdministradorResponse(Long id, String nome, String email) {
        this(id, nome, email, false);
    }
}
