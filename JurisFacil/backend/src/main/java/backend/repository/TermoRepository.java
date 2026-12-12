package backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import backend.model.Termo;

/**
 * Toda busca de termos traz área e categoria na mesma consulta (@EntityGraph). Sem isso o Hibernate faz
 * uma consulta extra para cada área e categoria, e cada uma atravessa a distância até o banco.
 */
public interface TermoRepository extends JpaRepository<Termo, Long> {

    // Consultas públicas: somente termos ativos.
    @EntityGraph(attributePaths = {"area", "categoria"})
    List<Termo> findByAtivoTrue();

    @EntityGraph(attributePaths = {"area", "categoria"})
    List<Termo> findByAtivoTrueAndNomeContainingIgnoreCase(String busca);

    @EntityGraph(attributePaths = {"area", "categoria"})
    Optional<Termo> findByIdAndAtivoTrue(Long id);

    @EntityGraph(attributePaths = {"area", "categoria"})
    List<Termo> findByAtivoTrueAndArea_Id(Long areaId);

    @EntityGraph(attributePaths = {"area", "categoria"})
    List<Termo> findByAtivoTrueAndCategoriaId(Long categoriaId);

    // Painel administrativo: todos os termos, ativos ou não.
    @Override
    @EntityGraph(attributePaths = {"area", "categoria"})
    List<Termo> findAll();

    // Usadas para impedir a exclusão de área ou categoria com termos vinculados (ativos ou não).
    boolean existsByArea_Id(Long areaId);

    boolean existsByCategoriaId(Long categoriaId);
    boolean existsByAtivoTrueAndNomeIgnoreCase(String nome);
}
