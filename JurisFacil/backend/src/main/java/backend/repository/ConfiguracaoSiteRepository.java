package backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import backend.model.ConfiguracaoSite;

public interface ConfiguracaoSiteRepository extends JpaRepository<ConfiguracaoSite, String> {
}
