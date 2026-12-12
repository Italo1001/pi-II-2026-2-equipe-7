package backend.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.dto.CriarUsuarioRequest;
import backend.dto.UsuarioResponse;
import backend.exception.AcessoNegadoException;
import backend.exception.RecursoEmUsoException;
import backend.exception.RequisicaoInvalidaException;
import backend.model.Administrador;
import backend.repository.AdministradorRepository;

@Service
public class UsuarioService {

    private final AdministradorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(AdministradorRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll().stream()
            .sorted(Comparator.comparing(Administrador::isMaster).reversed()
                .thenComparing(a -> a.getNome().toLowerCase(Locale.ROOT)))
            .map(UsuarioResponse::de)
            .toList();
    }

    /** Qualquer administrador cadastra; a pessoa troca a senha provisória no primeiro acesso. */
    @Transactional
    public UsuarioResponse criar(CriarUsuarioRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new RecursoEmUsoException("Já existe um usuário com esse e-mail.");
        }
        PoliticaSenha.validar(request.senhaProvisoria());

        Administrador novo = new Administrador();
        novo.setNome(request.nome().trim());
        novo.setEmail(email);
        novo.setSenha(passwordEncoder.encode(request.senhaProvisoria()));
        novo.setTrocarSenha(true);
        return UsuarioResponse.de(repository.save(novo));
    }

    /** Só o master: define uma senha provisória e encerra as sessões abertas da pessoa. */
    @Transactional
    public UsuarioResponse redefinirSenha(Long idSolicitante, Long id, String senhaProvisoria) {
        exigirMaster(idSolicitante);
        if (idSolicitante.equals(id)) {
            throw new RequisicaoInvalidaException("Para trocar a sua própria senha, use \"Minha senha\".");
        }
        Administrador alvo = buscar(id);
        if (alvo.isMaster()) {
            throw new RequisicaoInvalidaException("A senha do administrador master só pode ser trocada por ele, em \"Minha senha\".");
        }
        PoliticaSenha.validar(senhaProvisoria);
        alvo.setSenha(passwordEncoder.encode(senhaProvisoria));
        alvo.setTrocarSenha(true);
        alvo.setSenhaAlteradaEm(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        repository.save(alvo);
        return UsuarioResponse.de(alvo);
    }

    /** Só o master; ninguém remove a si mesmo nem o master. */
    @Transactional
    public void remover(Long idSolicitante, Long id) {
        exigirMaster(idSolicitante);
        if (idSolicitante.equals(id)) {
            throw new RequisicaoInvalidaException("Você não pode remover o seu próprio acesso.");
        }
        Administrador alvo = buscar(id);
        if (alvo.isMaster()) {
            throw new RequisicaoInvalidaException("O administrador master não pode ser removido.");
        }
        repository.delete(alvo);
    }

    private void exigirMaster(Long idSolicitante) {
        boolean master = repository.findById(idSolicitante).map(Administrador::isMaster).orElse(false);
        if (!master) {
            throw new AcessoNegadoException("Somente o administrador master pode fazer isso.");
        }
    }

    private Administrador buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RequisicaoInvalidaException("Usuário não encontrado."));
    }
}
