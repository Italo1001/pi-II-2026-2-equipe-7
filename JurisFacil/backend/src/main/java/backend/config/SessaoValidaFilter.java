package backend.config;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import backend.model.Administrador;
import backend.repository.AdministradorRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Encerra na hora as sessões que deixaram de valer: administrador removido, senha trocada depois da emissão do
 * token, ou token completo de alguém que precisa trocar a senha (redefinida pelo master).
 * Não é um @Component: é registrado só na cadeia do Spring Security (SecurityConfig).
 */
public class SessaoValidaFilter extends OncePerRequestFilter {

    private final AdministradorRepository administradorRepository;

    public SessaoValidaFilter(AdministradorRepository administradorRepository) {
        this.administradorRepository = administradorRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao instanceof JwtAuthenticationToken jwt && !sessaoValida(jwt)) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"status\":401,\"mensagem\":\"Sessão encerrada. Entre novamente.\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean sessaoValida(JwtAuthenticationToken jwt) {
        Optional<Administrador> administrador;
        try {
            administrador = administradorRepository.findById(Long.valueOf(jwt.getToken().getSubject()));
        } catch (NumberFormatException ex) {
            return false;
        }
        if (administrador.isEmpty()) {
            return false;
        }
        Instant emitidoEm = jwt.getToken().getIssuedAt();
        Instant senhaAlteradaEm = administrador.get().getSenhaAlteradaEm();
        if (senhaAlteradaEm != null && (emitidoEm == null || emitidoEm.isBefore(senhaAlteradaEm))) {
            return false;
        }
        boolean tokenCompleto = jwt.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return !(tokenCompleto && administrador.get().isTrocarSenha());
    }
}
