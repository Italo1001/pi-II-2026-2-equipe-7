package backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import backend.model.AreaDireito;
import backend.model.Categoria;
import backend.model.Exemplo;
import backend.model.Termo;
import backend.repository.AreaDireitoRepository;
import backend.repository.CategoriaRepository;
import backend.repository.ExemploRepository;
import backend.repository.TermoRepository;

/** Exemplos de uso mostrados na página pública de cada termo. */
@SpringBootTest(properties = {
    "app.jwt.secret=integration-test-secret-with-at-least-32-bytes",
    "spring.datasource.url=jdbc:h2:mem:jurisfacil-exemplos;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.supabase.url=",
    "app.supabase.service-role-key="
})
class ExemplosPublicosTests {

    @Autowired private WebApplicationContext contexto;
    @Autowired private FilterChainProxy filtros;
    @Autowired private AreaDireitoRepository areaRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private TermoRepository termoRepository;
    @Autowired private ExemploRepository exemploRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).addFilters(filtros).build();
    }

    private Termo termo(String nome, boolean ativo, String... exemplos) {
        AreaDireito area = new AreaDireito();
        area.setNome("Área " + nome);
        area = areaRepository.saveAndFlush(area);
        Categoria categoria = new Categoria();
        categoria.setNome("Categoria " + nome);
        categoria = categoriaRepository.saveAndFlush(categoria);
        Termo termo = new Termo();
        termo.setNome(nome);
        termo.setSignificado("Definição de " + nome);
        termo.setAreaDireito(area);
        termo.setCategoria(categoria);
        termo.setAtivo(ativo);
        termo = termoRepository.saveAndFlush(termo);
        for (String texto : exemplos) {
            Exemplo exemplo = new Exemplo();
            exemplo.setTexto(texto);
            exemplo.setTermo(termo);
            exemploRepository.saveAndFlush(exemplo);
        }
        return termo;
    }

    @Test
    void visitanteVeOsExemplosDoTermoSemLogin() throws Exception {
        Termo t = termo("Preclusão", true, "A parte perdeu o prazo e ocorreu a preclusão.", "Segundo exemplo.");
        mockMvc.perform(get("/termos/" + t.getId() + "/exemplos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].texto").value("A parte perdeu o prazo e ocorreu a preclusão."))
            .andExpect(jsonPath("$[1].texto").value("Segundo exemplo."));
    }

    @Test
    void termoSemExemplosDevolveListaVazia() throws Exception {
        Termo t = termo("Deferir", true);
        mockMvc.perform(get("/termos/" + t.getId() + "/exemplos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void termoInativoOuInexistenteNaoMostraExemplos() throws Exception {
        Termo t = termo("Termo escondido", false, "Não deve aparecer.");
        mockMvc.perform(get("/termos/" + t.getId() + "/exemplos")).andExpect(status().isNotFound());
        mockMvc.perform(get("/termos/999999/exemplos")).andExpect(status().isNotFound());
    }
}
