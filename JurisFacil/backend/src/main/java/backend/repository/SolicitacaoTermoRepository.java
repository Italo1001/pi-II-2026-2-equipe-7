package backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import backend.model.SolicitacaoTermo;
import backend.model.StatusSolicitacao;

public interface SolicitacaoTermoRepository extends JpaRepository<SolicitacaoTermo, Long> {

    Optional<SolicitacaoTermo> findFirstByStatusAndTermoIgnoreCase(StatusSolicitacao status, String termo);

    List<SolicitacaoTermo> findByStatusOrderByCriadoEmDesc(StatusSolicitacao status);

    List<SolicitacaoTermo> findTop100ByStatusNotOrderByAtualizadoEmDesc(StatusSolicitacao status);
}
