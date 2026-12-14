package backend;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import backend.model.Administrador;
import backend.model.AreaDireito;
import backend.model.Categoria;
import backend.model.Termo;
import backend.repository.AdministradorRepository;
import backend.repository.AreaDireitoRepository;
import backend.repository.CategoriaRepository;
import backend.repository.SolicitacaoTermoRepository;
import backend.model.SolicitacaoTermo;
import backend.model.StatusSolicitacao;
import backend.repository.TermoRepository;
import backend.service.NotificadorEmail;

/** Termos sem categoria: o painel passou a usar só as áreas do Direito. */
@SpringBootTest(properties = {
    "app.jwt.secret=integration-test-secret-with-at-least-32-bytes",
    "spring.datasource.url=jdbc:h2:mem:jurisfacil-categoria-opcional;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.supabase.url=",
    "app.supabase.service-role-key=",
    // O limite de e-mails tem teste próprio; aqui ele não pode depender da ordem dos testes.
    "app.pedidos.max-emails-por-hora=1000",
    "app.pedidos.max-emails-por-dia=1000"
})
class CategoriaOpcionalTests {

    private static final AtomicInteger IPS = new AtomicInteger(1);

    @Autowired private WebApplicationContext contexto;
    @Autowired private FilterChainProxy filtros;
    @Autowired private JwtEncoder jwtEncoder;
    @Autowired private AdministradorRepository administradorRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private TermoRepository termoRepository;
    @Autowired private AreaDireitoRepository areaRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private SolicitacaoTermoRepository solicitacaoRepository;

    @MockitoBean private NotificadorEmail notificador;

    private MockMvc mockMvc;
    private String ip;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).addFilters(filtros).build();
        // Cada teste usa um IP próprio: o limite de pedidos por IP não vaza de um teste para outro.
        ip = "10.0.0." + IPS.getAndIncrement();
        clearInvocations(notificador);
    }

    private Administrador administrador(String email, boolean master) {
        return administradorRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Administrador a = new Administrador();
            a.setNome("Pessoa " + email);
            a.setEmail(email);
            a.setSenha(passwordEncoder.encode("senha-dos-testes-123"));
            a.setMaster(master);
            return administradorRepository.saveAndFlush(a);
        });
    }

    private Administrador master() {
        return administrador("master.pedidos@example.test", true);
    }

    private String token(Administrador a) {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("jurisfacil").issuedAt(agora)
            .expiresAt(agora.plusSeconds(300)).subject(a.getId().toString())
            .claim("roles", List.of("ADMIN")).build();
        return "Bearer " + jwtEncoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }


    private AreaDireito area(String nome) {
        AreaDireito area = new AreaDireito();
        area.setNome(nome);
        return areaRepository.saveAndFlush(area);
    }

    @Test
    void administradorCadastraTermoSemCategoria() throws Exception {
        AreaDireito area = area("Área sem categoria");
        String json = """
            {"termo":"Anticrese","significado":"Garantia real sobre frutos e rendimentos de imóvel.","exemplos":[{"texto":"Uso em contexto."}],"areaId":%d}
            """.formatted(area.getId());
        mockMvc.perform(post("/termos").header("Authorization", token(master()))
                .contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.categoriaId").doesNotExist());
        mockMvc.perform(get("/termos/busca").param("q", "Anticrese"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nome").value("Anticrese"));
    }

    @Test
    void editarSemCategoriaMantemACategoriaQueOTermoJaTinha() throws Exception {
        AreaDireito area = area("Área da edição");
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria antiga");
        categoria = categoriaRepository.saveAndFlush(categoria);
        Termo termo = new Termo();
        termo.setNome("Enfiteuse");
        termo.setSignificado("Direito real antigo.");
        termo.setAreaDireito(area);
        termo.setCategoria(categoria);
        termo = termoRepository.saveAndFlush(termo);

        String json = """
            {"termo":"Enfiteuse","significado":"Direito real sobre imóvel alheio.","areaId":%d}
            """.formatted(area.getId());
        mockMvc.perform(put("/termos/" + termo.getId()).header("Authorization", token(master()))
                .contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.categoriaId").value(categoria.getId().intValue()))
            .andExpect(jsonPath("$.significado").value("Direito real sobre imóvel alheio."));
    }
}
