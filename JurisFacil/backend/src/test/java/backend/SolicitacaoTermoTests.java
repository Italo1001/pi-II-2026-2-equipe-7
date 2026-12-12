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

/** Pedido de novo termo feito pelo visitante, painel de pedidos e e-mail de aviso (só o master configura). */
@SpringBootTest(properties = {
    "app.jwt.secret=integration-test-secret-with-at-least-32-bytes",
    "spring.datasource.url=jdbc:h2:mem:jurisfacil-pedidos;DB_CLOSE_DELAY=-1",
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
class SolicitacaoTermoTests {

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

    private ResultActions pedir(String json) throws Exception {
        return mockMvc.perform(post("/solicitacoes").contentType(MediaType.APPLICATION_JSON).content(json)
            .with(r -> { r.setRemoteAddr(ip); return r; }));
    }

    private String listar() throws Exception {
        return mockMvc.perform(get("/admin/solicitacoes").header("Authorization", token(master())))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void visitantePedeTermoQueApareceNoPainelEAvisaOMaster() throws Exception {
        Administrador master = master();
        pedir("""
            {"termo":"  Usucapião   familiar ","comentario":"Vi numa audiência."}
            """).andExpect(status().isAccepted());

        String lista = listar();
        List<String> termos = JsonPath.read(lista, "$[?(@.termo == 'Usucapião familiar')].status");
        org.junit.jupiter.api.Assertions.assertEquals(List.of("PENDENTE"), termos);
        verify(notificador).avisarNovoPedido(eq(master.getEmail()), eq("Usucapião familiar"), eq("Vi numa audiência."));
    }

    @Test
    void pedidoRepetidoSomaNaContagemSemNovoEmail() throws Exception {
        master();
        pedir("{\"termo\":\"Anticrese\"}").andExpect(status().isAccepted());
        pedir("{\"termo\":\"anticrese\"}").andExpect(status().isAccepted());
        pedir("{\"termo\":\" ANTICRESE \"}").andExpect(status().isAccepted());

        List<Integer> quantidades = JsonPath.read(listar(), "$[?(@.termo == 'Anticrese')].quantidade");
        org.junit.jupiter.api.Assertions.assertEquals(List.of(3), quantidades);
        verify(notificador, times(1)).avisarNovoPedido(anyString(), eq("Anticrese"), any());
    }

    @Test
    void termoQueJaEstaNoDicionarioRetorna409() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setNome("Área dos pedidos");
        area = areaRepository.saveAndFlush(area);
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria dos pedidos");
        categoria = categoriaRepository.saveAndFlush(categoria);
        Termo termo = new Termo();
        termo.setNome("Habeas data");
        termo.setSignificado("Garante acesso a informações pessoais.");
        termo.setAreaDireito(area);
        termo.setCategoria(categoria);
        termoRepository.saveAndFlush(termo);

        pedir("{\"termo\":\"habeas DATA\"}").andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensagem").value("Esse termo já está no dicionário."));
        verify(notificador, never()).avisarNovoPedido(anyString(), anyString(), any());
    }

    @Test
    void pedidoInvalidoRetorna400() throws Exception {
        pedir("{\"termo\":\"   \"}").andExpect(status().isBadRequest());
        pedir("{\"termo\":\"" + "a".repeat(121) + "\"}").andExpect(status().isBadRequest());
        pedir("{\"termo\":\"Termo\",\"comentario\":\"" + "a".repeat(501) + "\"}").andExpect(status().isBadRequest());
        verify(notificador, never()).avisarNovoPedido(anyString(), anyString(), any());
    }

    @Test
    void robosQuePreenchemOCampoEscondidoSaoIgnorados() throws Exception {
        pedir("{\"termo\":\"Termo de robô\",\"website\":\"http://spam.example\"}").andExpect(status().isAccepted());
        mockMvc.perform(get("/admin/solicitacoes").header("Authorization", token(master())))
            .andExpect(jsonPath("$[*].termo", not(hasItem("Termo de robô"))));
        verify(notificador, never()).avisarNovoPedido(anyString(), anyString(), any());
    }

    @Test
    void muitosPedidosDoMesmoIpRetornam429() throws Exception {
        for (int i = 1; i <= 5; i++) {
            pedir("{\"termo\":\"Pedido em série " + i + "\"}").andExpect(status().isAccepted());
        }
        pedir("{\"termo\":\"Pedido em série 6\"}").andExpect(status().isTooManyRequests());
    }

    @Test
    void painelDePedidosExigeLogin() throws Exception {
        mockMvc.perform(get("/admin/solicitacoes")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/admin/notificacoes")).andExpect(status().isUnauthorized());
    }

    @Test
    void administradorMarcaOPedidoComoAdicionadoOuDescartado() throws Exception {
        pedir("{\"termo\":\"Enfiteuse\"}").andExpect(status().isAccepted());
        List<Integer> ids = JsonPath.read(listar(), "$[?(@.termo == 'Enfiteuse')].id");
        String comum = token(administrador("comum.pedidos@example.test", false));

        mockMvc.perform(patch("/admin/solicitacoes/" + ids.get(0)).header("Authorization", comum)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"ADICIONADO\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ADICIONADO"));
        mockMvc.perform(patch("/admin/solicitacoes/" + ids.get(0)).header("Authorization", comum)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"QUALQUER\"}"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/admin/solicitacoes/999999").header("Authorization", comum)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DESCARTADO\"}"))
            .andExpect(status().isNotFound());

        // Já resolvido: um novo pedido do mesmo termo abre outro chamado e avisa de novo.
        pedir("{\"termo\":\"Enfiteuse\"}").andExpect(status().isAccepted());
        verify(notificador, times(2)).avisarNovoPedido(anyString(), eq("Enfiteuse"), any());
    }

    @Test
    void soOMasterVeEAlteraOEmailDosAvisos() throws Exception {
        Administrador master = master();
        String comum = token(administrador("outro.pedidos@example.test", false));

        mockMvc.perform(get("/admin/notificacoes").header("Authorization", comum)).andExpect(status().isForbidden());
        mockMvc.perform(put("/admin/notificacoes").header("Authorization", comum)
                .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"x@example.test\"}"))
            .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/notificacoes").header("Authorization", token(master)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(master.getEmail()))
            .andExpect(jsonPath("$.personalizado").value(false));

        mockMvc.perform(put("/admin/notificacoes").header("Authorization", token(master))
                .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"nao-e-email\"}"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(put("/admin/notificacoes").header("Authorization", token(master))
                .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\" Chamados@Example.test \"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("chamados@example.test"))
            .andExpect(jsonPath("$.personalizado").value(true));

        pedir("{\"termo\":\"Laudêmio\"}").andExpect(status().isAccepted());
        verify(notificador).avisarNovoPedido(eq("chamados@example.test"), eq("Laudêmio"), any());

        mockMvc.perform(post("/admin/notificacoes/teste").header("Authorization", token(master)))
            .andExpect(status().isNoContent());
        verify(notificador).enviarTeste("chamados@example.test");
        mockMvc.perform(post("/admin/notificacoes/teste").header("Authorization", comum))
            .andExpect(status().isForbidden());

        // Vazio volta a usar o e-mail do próprio master.
        mockMvc.perform(put("/admin/notificacoes").header("Authorization", token(master))
                .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(master.getEmail()))
            .andExpect(jsonPath("$.personalizado").value(false));
    }

    @Test
    void pedidosPendentesAntigosContinuamNoPainelMesmoComMuitosResolvidos() throws Exception {
        solicitacaoRepository.saveAndFlush(new SolicitacaoTermo("Pendente bem antigo", null));
        for (int i = 0; i < 320; i++) {
            SolicitacaoTermo resolvido = new SolicitacaoTermo("Resolvido " + i, null);
            resolvido.setStatus(StatusSolicitacao.DESCARTADO);
            solicitacaoRepository.save(resolvido);
        }
        solicitacaoRepository.flush();
        List<String> termos = JsonPath.read(listar(), "$[*].termo");
        org.junit.jupiter.api.Assertions.assertTrue(termos.contains("Pendente bem antigo"));
    }

    @Test
    void caracteresInvisiveisSaoRemovidosDoTermoEDoComentario() throws Exception {
        pedir("{\"termo\":\"Sub\\u200Brogação\\u202E\\u0000\",\"comentario\":\"\\u0000linha um\\nlinha\\u200B dois\"}")
            .andExpect(status().isAccepted());
        List<String> comentarios = JsonPath.read(listar(), "$[?(@.termo == 'Sub rogação' || @.termo == 'Subrogação')].comentario");
        org.junit.jupiter.api.Assertions.assertEquals(List.of("linha um\nlinha dois"), comentarios);
        List<String> termos = JsonPath.read(listar(), "$[?(@.termo == 'Subrogação')].termo");
        org.junit.jupiter.api.Assertions.assertEquals(1, termos.size());
    }

    @Test
    void administradorApagaPedidoResolvidoMasNaoPendente() throws Exception {
        pedir("{\"termo\":\"Anatocismo\"}").andExpect(status().isAccepted());
        List<Integer> ids = JsonPath.read(listar(), "$[?(@.termo == 'Anatocismo')].id");
        String comum = token(administrador("apaga.pedidos@example.test", false));
        String url = "/admin/solicitacoes/" + ids.get(0);

        mockMvc.perform(delete(url)).andExpect(status().isUnauthorized());
        mockMvc.perform(delete(url).header("Authorization", comum))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensagem").value("Só pedidos adicionados ou descartados podem ser apagados."));

        mockMvc.perform(patch(url).header("Authorization", comum)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DESCARTADO\"}"))
            .andExpect(status().isOk());
        mockMvc.perform(delete(url).header("Authorization", comum)).andExpect(status().isNoContent());
        mockMvc.perform(get("/admin/solicitacoes").header("Authorization", comum))
            .andExpect(jsonPath("$[*].termo", not(hasItem("Anatocismo"))));
        mockMvc.perform(delete(url).header("Authorization", comum)).andExpect(status().isNotFound());
    }
}
