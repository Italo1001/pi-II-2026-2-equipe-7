package backend;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import backend.model.Administrador;
import backend.repository.AdministradorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = {
		"app.jwt.secret=integration-test-secret-with-at-least-32-bytes",
		"spring.datasource.url=jdbc:h2:mem:jurisfacil-test;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		// Sem Storage configurado: os testes nunca enviam para o bucket real.
		"app.supabase.url=",
		// Permite contar quantas consultas SQL cada rota faz.
		"spring.jpa.properties.hibernate.generate_statistics=true",
		"app.supabase.service-role-key="
})
class BackendApplicationTests {

	@Autowired
	private WebApplicationContext applicationContext;

	@Autowired
	private JwtEncoder jwtEncoder;

	@Autowired
	private FilterChainProxy springSecurityFilterChain;

    @Autowired
    private AdministradorRepository administradorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

	private MockMvc mockMvc;

	@BeforeEach
        @SuppressWarnings("unused")
	void configurarMockMvc() {
		mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext)
				.addFilters(springSecurityFilterChain)
				.build();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void listarAreasSemAutenticacaoRetornaOk() throws Exception {
		mockMvc.perform(get("/areas"))
				.andExpect(status().isOk());
	}

	@Test
	void listarTermosPorAreaInexistenteSemAutenticacaoRetornaNotFound() throws Exception {
		mockMvc.perform(get("/areas/999/termos"))
				.andExpect(status().isNotFound());
	}

	@Test
	void atualizarExemploExigeAutenticacao() throws Exception {
		mockMvc.perform(put("/termos/10/exemplos/25")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"texto":"Texto atualizado."}
								"""))
				.andExpect(status().isUnauthorized());
	}
	// Os tokens precisam pertencer a um administrador que existe: o filtro de sessão confere no banco.
	private Long idAdministradorDeTeste() {
		return administradorRepository.findByEmailIgnoreCase("token.teste@example.test")
				.orElseGet(() -> {
					Administrador a = new Administrador();
					a.setNome("Admin dos testes");
					a.setEmail("token.teste@example.test");
					a.setSenha(passwordEncoder.encode("senha-dos-testes-123"));
					return administradorRepository.saveAndFlush(a);
				}).getId();
	}

	private String gerarToken(String perfil) {
		return gerarToken(perfil, idAdministradorDeTeste(), Instant.now());
	}

	private String gerarToken(String perfil, Long idAdministrador, Instant agora) {

    JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("jurisfacil")
            .issuedAt(agora)
            .expiresAt(agora.plusSeconds(300))
            .subject(idAdministrador.toString())
            .claim("roles", List.of(perfil))
            .build();

    return jwtEncoder.encode(
            JwtEncoderParameters.from(
                    JwsHeader.with(MacAlgorithm.HS256).build(),
                    claims
            )
    ).getTokenValue();
		}

		@Test
		void listarTermosSemAutenticacaoRetornaOk() throws Exception {
			mockMvc.perform(get("/termos"))
					.andExpect(status().isOk());
		}

		@Test
		void cadastrarTermoSemAutenticacaoRetornaUnauthorized() throws Exception {
			mockMvc.perform(post("/termos")
							.contentType(MediaType.APPLICATION_JSON)
							.content("{}"))
					.andExpect(status().isUnauthorized());
		}

		@Test
		void cadastrarTermoComTokenSemPerfilAdminRetornaForbidden() throws Exception {
			String token = gerarToken("VISITANTE");

			mockMvc.perform(post("/termos")
							.header("Authorization", "Bearer " + token)
							.contentType(MediaType.APPLICATION_JSON)
							.content("{}"))
					.andExpect(status().isForbidden());
		}

		@Test
		void excluirTermoComTokenAdminAcessaOperacaoProtegida() throws Exception {
			String token = gerarToken("ADMIN");

			mockMvc.perform(delete("/termos/999999")
							.header("Authorization", "Bearer " + token))
					.andExpect(status().isNotFound());
		}

		@Test
		void acessarRotaProtegidaComTokenInvalidoRetornaUnauthorized() throws Exception {
			mockMvc.perform(delete("/termos/999999")
							.header("Authorization", "Bearer token-invalido"))
					.andExpect(status().isUnauthorized());
		}


    @Test
    @Transactional
    void loginComBCryptEmiteTokenAceitoPelaRotaProtegida() throws Exception {
        Administrador administrador = new Administrador();
        administrador.setNome("Admin de integração");
        administrador.setEmail("login.integracao@example.test");
        administrador.setSenha(passwordEncoder.encode("senha-somente-para-teste"));
        administradorRepository.saveAndFlush(administrador);

        var result = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"login.integracao@example.test","senha":"senha-somente-para-teste"}
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.administrador.email").value("login.integracao@example.test"))
                .andExpect(jsonPath("$.administrador.senha").doesNotExist())
                .andReturn();

        String token = JsonPath.read(result.getResponse().getContentAsString(), "$.token");
        // 404 prova que o token passou pela autenticação e chegou à consulta do termo.
        mockMvc.perform(delete("/termos/999999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void tokenExpiradoRetornaUnauthorized() throws Exception {
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("jurisfacil")
                .issuedAt(agora.minusSeconds(600))
                .expiresAt(agora.minusSeconds(300))
                .subject("999")
                .claim("roles", List.of("ADMIN"))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        mockMvc.perform(delete("/termos/999999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void buscaVaziaRetornaBadRequest() throws Exception {
        mockMvc.perform(get("/termos/busca").param("q", "   "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscaSemParametroRetornaBadRequest() throws Exception {
        mockMvc.perform(get("/termos/busca"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarTermosPorCategoriaInexistenteRetornaNotFound() throws Exception {
        mockMvc.perform(get("/categorias/999/termos"))
                .andExpect(status().isNotFound());
    }

    @Test
    void respostaDaApiTrazCabecalhosDeSeguranca() throws Exception {
        mockMvc.perform(get("/termos"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"));
    }

    @Autowired
    private backend.repository.TermoRepository termoRepository;

    @Autowired
    private backend.repository.AreaDireitoRepository areaDireitoRepository;

    @Autowired
    private backend.repository.CategoriaRepository categoriaRepository;

    @Test
    void adminTermosSemTokenRetornaUnauthorized() throws Exception {
        mockMvc.perform(get("/admin/termos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patchAtivoSemTokenRetornaUnauthorized() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/termos/1/ativo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ativo\":false}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void criarAreaSemTokenRetornaUnauthorized() throws Exception {
        mockMvc.perform(post("/areas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Direito Digital\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Transactional
    void termoDesativadoSomeDaRotaPublicaMasApareceNoAdmin() throws Exception {
        backend.model.AreaDireito area = new backend.model.AreaDireito();
        area.setNome("Área de teste inativo");
        area = areaDireitoRepository.saveAndFlush(area);
        backend.model.Categoria categoria = new backend.model.Categoria();
        categoria.setNome("Categoria de teste inativo");
        categoria = categoriaRepository.saveAndFlush(categoria);

        backend.model.Termo termo = new backend.model.Termo();
        termo.setNome("Termo inativo");
        termo.setSignificado("Não deve aparecer ao público.");
        termo.setAreaDireito(area);
        termo.setCategoria(categoria);
        termo.setAtivo(false);
        termo = termoRepository.saveAndFlush(termo);

        mockMvc.perform(get("/termos/" + termo.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/areas/" + area.getId() + "/termos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.termos.length()").value(0));
        mockMvc.perform(get("/admin/termos/" + termo.getId())
                        .header("Authorization", "Bearer " + gerarToken("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void getSiteEPublico() throws Exception {
        mockMvc.perform(get("/site"))
                .andExpect(status().isOk());
    }

    @Test
    void enviarHeroSemTokenRetornaUnauthorized() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/site/imagem-hero")
                        .file(new org.springframework.mock.web.MockMultipartFile("arquivo", "x.png", "image/png", new byte[] {1})))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enviarImagemDeAreaSemTokenRetornaUnauthorized() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/areas/1/imagem")
                        .file(new org.springframework.mock.web.MockMultipartFile("arquivo", "x.png", "image/png", new byte[] {1})))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enviarImagemSemSupabaseConfiguradoRetorna503ParaAdmin() throws Exception {
        backend.model.AreaDireito area = new backend.model.AreaDireito();
        area.setNome("Área para teste de imagem");
        area = areaDireitoRepository.saveAndFlush(area);
        byte[] png = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/areas/" + area.getId() + "/imagem")
                        .file(new org.springframework.mock.web.MockMultipartFile("arquivo", "x.png", "image/png", png))
                        .header("Authorization", "Bearer " + gerarToken("ADMIN")))
                .andExpect(status().isServiceUnavailable());
        areaDireitoRepository.delete(area);
    }

    @Test
    void exemplosDoFormularioSaoAtomicosEPreservamIds() throws Exception {
        var area = new backend.model.AreaDireito();
        area.setNome("Área dos exemplos revisados");
        area = areaDireitoRepository.saveAndFlush(area);
        String token = "Bearer " + gerarToken("ADMIN");
        String base = "{\"termo\":\"Teste dos exemplos\",\"significado\":\"Teste\",\"areaId\":" + area.getId();
        for (String exemplos : new String[]{"", ",\"exemplos\":[]", ",\"exemplos\":[{\"texto\":\"   \"}]"}) {
            mockMvc.perform(post("/termos").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(base + exemplos + "}"))
                .andExpect(status().isBadRequest());
        }
        var criado = mockMvc.perform(post("/termos").header("Authorization", token)
            .contentType(MediaType.APPLICATION_JSON).content(base + ",\"ativo\":false,\"exemplos\":[{\"texto\":\"Primeiro\"}]}"))
            .andExpect(status().isCreated()).andReturn();
        Number id = JsonPath.read(criado.getResponse().getContentAsString(), "$.id");
        String publico = "/termos/" + id;
        String privado = "/admin" + publico + "/exemplos";
        mockMvc.perform(get(publico + "/exemplos")).andExpect(status().isNotFound());
        mockMvc.perform(get(privado)).andExpect(status().isUnauthorized());
        var lista = mockMvc.perform(get(privado).header("Authorization", token))
            .andExpect(status().isOk()).andReturn();
        Number ex = JsonPath.read(lista.getResponse().getContentAsString(), "$[0].id");
        mockMvc.perform(put(publico).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
            .content(base + ",\"ativo\":true,\"exemplos\":[{\"id\":" + ex + ",\"texto\":\"Alterado\"},{\"texto\":\"Segundo\"}]}"))
            .andExpect(status().isOk());
        mockMvc.perform(put(publico).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
            .content(base + ",\"exemplos\":[{\"id\":" + ex + ",\"remover\":true},{\"id\":999999,\"remover\":true}]}"))
            .andExpect(status().isBadRequest());
        mockMvc.perform(put(publico).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
            .content(base + "}")).andExpect(status().isOk());
        mockMvc.perform(get(publico + "/exemplos")).andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(ex.intValue())).andExpect(jsonPath("$[0].texto").value("Alterado"));
        mockMvc.perform(put(publico).header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
            .content(base + ",\"exemplos\":[{\"id\":" + ex + ",\"remover\":true}]}"))
            .andExpect(status().isOk());
        mockMvc.perform(get(publico + "/exemplos")).andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].texto").value("Segundo"));
        mockMvc.perform(delete(publico).header("Authorization", token)).andExpect(status().isNoContent());
        areaDireitoRepository.delete(area);
    }

    private Administrador novoAdministrador(String email, boolean master, boolean trocarSenha) {
        Administrador a = new Administrador();
        a.setNome("Usuário " + email);
        a.setEmail(email);
        a.setSenha(passwordEncoder.encode("senha-inicial-12345"));
        a.setMaster(master);
        a.setTrocarSenha(trocarSenha);
        return administradorRepository.saveAndFlush(a);
    }

    @Test
    void tokenDeUsuarioRemovidoRetornaUnauthorized() throws Exception {
        Administrador a = novoAdministrador("removido@example.test", false, false);
        String token = gerarToken("ADMIN", a.getId(), Instant.now());
        administradorRepository.delete(a);

        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenEmitidoAntesDaTrocaDeSenhaRetornaUnauthorized() throws Exception {
        Administrador a = novoAdministrador("trocou@example.test", false, false);
        String tokenAntigo = gerarToken("ADMIN", a.getId(), Instant.now().minusSeconds(60));
        a.setSenhaAlteradaEm(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
        administradorRepository.saveAndFlush(a);

        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + tokenAntigo))
                .andExpect(status().isUnauthorized());
        administradorRepository.delete(a);
    }

    @Test
    void trocaNoMesmoSegundoTambemInvalidaTokenAnterior() throws Exception {
        Administrador a = novoAdministrador("mesmo.segundo@example.test", false, false);
        Instant instante = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        String antigo = gerarToken("ADMIN", a.getId(), instante);
        a.setSenhaAlteradaEm(instante);
        administradorRepository.saveAndFlush(a);
        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + antigo))
                .andExpect(status().isUnauthorized());
        administradorRepository.delete(a);
    }

    @Test
    void tokenDeSenhaProvisoriaNaoAcessaOPainel() throws Exception {
        Administrador a = novoAdministrador("provisoria@example.test", false, true);
        String token = gerarToken("SENHA_PROVISORIA", a.getId(), Instant.now());

        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        administradorRepository.delete(a);
    }

    @Test
    void fluxoCompletoDeSenhaProvisoria() throws Exception {
        Administrador a = novoAdministrador("primeiro.acesso@example.test", false, true);

        var login = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"primeiro.acesso@example.test\",\"senha\":\"senha-inicial-12345\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trocarSenha").value(true))
                .andReturn();
        String provisorio = JsonPath.read(login.getResponse().getContentAsString(), "$.token");

        var troca = mockMvc.perform(put("/auth/senha").header("Authorization", "Bearer " + provisorio)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"senhaAtual\":\"senha-inicial-12345\",\"novaSenha\":\"minha-senha-definitiva\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trocarSenha").value(false))
                .andReturn();
        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + provisorio))
                .andExpect(status().isUnauthorized());
        String completo = JsonPath.read(troca.getResponse().getContentAsString(), "$.token");

        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + completo))
                .andExpect(status().isOk());
        administradorRepository.delete(administradorRepository.findById(a.getId()).orElseThrow());
    }

    @Test
    void adminComumNaoRemoveUsuario() throws Exception {
        Administrador alvo = novoAdministrador("alvo@example.test", false, false);

        mockMvc.perform(delete("/admin/usuarios/" + alvo.getId())
                        .header("Authorization", "Bearer " + gerarToken("ADMIN")))
                .andExpect(status().isForbidden());
        administradorRepository.delete(alvo);
    }

    @Test
    void listarUsuariosNaoExpoeSenha() throws Exception {
        mockMvc.perform(get("/admin/usuarios").header("Authorization", "Bearer " + gerarToken("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].senha").doesNotExist())
                .andExpect(jsonPath("$[0].email").isString());
    }

    @Test
    void tokenCompletoDeQuemPrecisaTrocarSenhaRetornaUnauthorized() throws Exception {
        // Ex.: o master redefiniu a senha de alguém que estava com o painel aberto.
        Administrador a = novoAdministrador("redefinido@example.test", false, true);
        String tokenCompleto = gerarToken("ADMIN", a.getId(), Instant.now());

        mockMvc.perform(get("/admin/termos").header("Authorization", "Bearer " + tokenCompleto))
                .andExpect(status().isUnauthorized());
        administradorRepository.delete(a);
    }

    @Test
    void muitasTentativasErradasNaTrocaDeSenhaRetornam429() throws Exception {
        Administrador a = novoAdministrador("forca.bruta@example.test", false, false);
        String token = gerarToken("ADMIN", a.getId(), Instant.now());
        String corpo = "{\"senhaAtual\":\"chute-errado-000\",\"novaSenha\":\"uma-senha-nova-longa\"}";

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(put("/auth/senha").header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON).content(corpo))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(put("/auth/senha").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isTooManyRequests());
        administradorRepository.delete(a);
    }

    @Test
    void cadastrarEmailRepetidoComMaiusculasRetorna409() throws Exception {
        String token = gerarToken("ADMIN");
        String corpo = "{\"nome\":\"X\",\"email\":\"TOKEN.Teste@example.test\",\"senhaProvisoria\":\"senha-provisoria-123\"}";

        mockMvc.perform(post("/admin/usuarios").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Já existe um usuário com esse e-mail."));
    }

    @Autowired
    private jakarta.persistence.EntityManagerFactory entityManagerFactory;

    @Autowired
    private org.springframework.cache.CacheManager cacheManager;

    private void limparMemoria() {
        cacheManager.getCacheNames().forEach(nome -> cacheManager.getCache(nome).clear());
    }

    @Test
    void listarTermosFazUmaConsultaEDepoisUsaAMemoria() throws Exception {
        backend.model.AreaDireito area1 = new backend.model.AreaDireito();
        area1.setNome("Área consulta 1");
        area1 = areaDireitoRepository.saveAndFlush(area1);
        backend.model.AreaDireito area2 = new backend.model.AreaDireito();
        area2.setNome("Área consulta 2");
        area2 = areaDireitoRepository.saveAndFlush(area2);
        backend.model.Categoria cat1 = new backend.model.Categoria();
        cat1.setNome("Categoria consulta 1");
        cat1 = categoriaRepository.saveAndFlush(cat1);
        backend.model.Categoria cat2 = new backend.model.Categoria();
        cat2.setNome("Categoria consulta 2");
        cat2 = categoriaRepository.saveAndFlush(cat2);
        java.util.List<backend.model.Termo> criados = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) {
            backend.model.Termo t = new backend.model.Termo();
            t.setNome("Termo consulta " + i);
            t.setSignificado("Definição " + i);
            t.setAreaDireito(i % 2 == 0 ? area1 : area2);
            t.setCategoria(i % 2 == 0 ? cat1 : cat2);
            criados.add(termoRepository.saveAndFlush(t));
        }
        limparMemoria();
        org.hibernate.stat.Statistics estatisticas =
                entityManagerFactory.unwrap(org.hibernate.SessionFactory.class).getStatistics();

        estatisticas.clear();
        mockMvc.perform(get("/termos")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Termo consulta 1')].area").value("Área consulta 2"));
        org.junit.jupiter.api.Assertions.assertEquals(1, estatisticas.getPrepareStatementCount(),
                "a lista de termos deve buscar área e categoria na mesma consulta");

        estatisticas.clear();
        mockMvc.perform(get("/termos")).andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertEquals(0, estatisticas.getPrepareStatementCount(),
                "a segunda chamada deve vir da memória");

        termoRepository.deleteAll(criados);
        areaDireitoRepository.deleteAll(java.util.List.of(area1, area2));
        categoriaRepository.deleteAll(java.util.List.of(cat1, cat2));
        limparMemoria();
    }

    @Test
    void editarPeloPainelAtualizaAsListasEmMemoria() throws Exception {
        String token = gerarToken("ADMIN");
        limparMemoria();
        mockMvc.perform(get("/areas")).andExpect(status().isOk());

        var criada = mockMvc.perform(post("/areas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nome\":\"Área recém-criada\"}"))
                .andExpect(status().isCreated()).andReturn();
        Number id = JsonPath.read(criada.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/areas")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Área recém-criada')]").isNotEmpty());

        mockMvc.perform(delete("/areas/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/areas")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Área recém-criada')]").isEmpty());
    }
}
