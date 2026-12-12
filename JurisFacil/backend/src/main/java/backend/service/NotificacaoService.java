package backend.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.dto.NotificacaoResponse;
import backend.exception.AcessoNegadoException;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.Administrador;
import backend.model.ConfiguracaoSite;
import backend.repository.AdministradorRepository;
import backend.repository.ConfiguracaoSiteRepository;

/** Para qual e-mail vão os avisos de pedidos. Só o administrador master vê e altera. */
@Service
public class NotificacaoService {

    private final ConfiguracaoSiteRepository configuracaoRepository;
    private final AdministradorRepository administradorRepository;
    private final NotificadorEmail notificador;

    public NotificacaoService(ConfiguracaoSiteRepository configuracaoRepository,
            AdministradorRepository administradorRepository, NotificadorEmail notificador) {
        this.configuracaoRepository = configuracaoRepository;
        this.administradorRepository = administradorRepository;
        this.notificador = notificador;
    }

    /** E-mail escolhido pelo master ou, sem escolha, o do próprio master. Nulo se não houver master. */
    @Transactional(readOnly = true)
    public String destino() {
        return emailPersonalizado().orElseGet(() -> administradorRepository.findFirstByMasterTrueOrderByIdAsc()
            .map(Administrador::getEmail).orElse(null));
    }

    @Transactional(readOnly = true)
    public NotificacaoResponse consultar(Long idSolicitante) {
        exigirMaster(idSolicitante);
        return resposta();
    }

    @Transactional
    public NotificacaoResponse alterar(Long idSolicitante, String email) {
        exigirMaster(idSolicitante);
        String limpo = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (limpo.isEmpty()) {
            configuracaoRepository.deleteById(ConfiguracaoSite.EMAIL_PEDIDOS);
        } else {
            ConfiguracaoSite config = configuracaoRepository.findById(ConfiguracaoSite.EMAIL_PEDIDOS)
                .orElseGet(() -> new ConfiguracaoSite(ConfiguracaoSite.EMAIL_PEDIDOS, null));
            config.setValor(limpo);
            configuracaoRepository.save(config);
        }
        configuracaoRepository.flush();
        return resposta();
    }

    public void enviarTeste(Long idSolicitante) throws RecursoNaoEncontradoException {
        exigirMaster(idSolicitante);
        String destino = destino();
        if (destino == null) {
            throw new RecursoNaoEncontradoException("Nenhum e-mail definido para os avisos.");
        }
        notificador.enviarTeste(destino);
    }

    private NotificacaoResponse resposta() {
        boolean personalizado = emailPersonalizado().isPresent();
        return new NotificacaoResponse(destino(), personalizado, notificador.configurado());
    }

    private java.util.Optional<String> emailPersonalizado() {
        return configuracaoRepository.findById(ConfiguracaoSite.EMAIL_PEDIDOS)
            .map(ConfiguracaoSite::getValor)
            .filter(v -> v != null && !v.isBlank());
    }

    private void exigirMaster(Long idSolicitante) {
        boolean master = administradorRepository.findById(idSolicitante).map(Administrador::isMaster).orElse(false);
        if (!master) {
            throw new AcessoNegadoException("Somente o administrador master pode fazer isso.");
        }
    }
}
