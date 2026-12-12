package backend.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import backend.dto.AreaDireitoComTermosDTO;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.Termo;
import backend.model.AreaDireito;
import backend.repository.AreaDireitoRepository;
import backend.repository.TermoRepository;

class AreaDireitoServiceTest {

    private final AreaDireitoRepository areaDireitoRepository = mock(AreaDireitoRepository.class);
    private final TermoRepository termoRepository = mock(TermoRepository.class);
    private final ArmazenamentoImagemService armazenamento = mock(ArmazenamentoImagemService.class);
    private final AreaDireitoService areaDireitoService = new AreaDireitoService(
            areaDireitoRepository, termoRepository, armazenamento);

    @Test
    void listarAreasRetornaAreasDoRepositorio() {
        List<AreaDireito> areas = List.of(new AreaDireito());
        when(areaDireitoRepository.findAll()).thenReturn(areas);

        assertEquals(areas, areaDireitoService.listarAreas());
        verify(areaDireitoRepository).findAll();
    }

    @Test
    void listarTermosPorAreaRetornaDadosDaAreaETermosVinculados() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        area.setNome("Direito Civil");
        List<Termo> termos = List.of(new Termo());
        when(areaDireitoRepository.findById(4L)).thenReturn(Optional.of(area));
        when(termoRepository.findByAtivoTrueAndArea_Id(4L)).thenReturn(termos);

        AreaDireitoComTermosDTO resposta = areaDireitoService.listarTermosPorArea(4L);

        assertEquals(4L, resposta.id());
        assertEquals("Direito Civil", resposta.nome());
        assertEquals(termos, resposta.termos());
        verify(termoRepository).findByAtivoTrueAndArea_Id(4L);
    }

    @Test
    void listarTermosPorAreaInexistenteRetornaNotFoundSemConsultarTermos() {
        when(areaDireitoRepository.findById(99L)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException excecao = assertThrows(
                RecursoNaoEncontradoException.class,
                () -> areaDireitoService.listarTermosPorArea(99L));

        assertEquals("Área do Direito não encontrada com id 99", excecao.getMessage());
        verifyNoInteractions(termoRepository);
    }

    @Test
    void excluirAreaComTermosLancaEmUso() {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        when(areaDireitoRepository.findById(4L)).thenReturn(java.util.Optional.of(area));
        when(termoRepository.existsByArea_Id(4L)).thenReturn(true);

        org.junit.jupiter.api.Assertions.assertThrows(
                backend.exception.RecursoEmUsoException.class, () -> areaDireitoService.excluir(4L));
        org.mockito.Mockito.verify(areaDireitoRepository, org.mockito.Mockito.never()).delete(area);
    }

    @Test
    void renomearAreaRemoveEspacos() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        area.setNome("Antigo");
        when(areaDireitoRepository.findById(4L)).thenReturn(java.util.Optional.of(area));
        when(areaDireitoRepository.saveAndFlush(area)).thenReturn(area);

        assertEquals("Direito Digital",
                areaDireitoService.renomear(4L, new backend.dto.AreaRequest("  Direito Digital ", null)).getNome());
    }

    @Test
    void renomearGravaDescricaoENormalizaVazio() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        when(areaDireitoRepository.findById(4L)).thenReturn(java.util.Optional.of(area));
        when(areaDireitoRepository.saveAndFlush(area)).thenReturn(area);

        areaDireitoService.renomear(4L, new backend.dto.AreaRequest("Civil", "  Contratos e família.  "));
        assertEquals("Contratos e família.", area.getDescricao());

        areaDireitoService.renomear(4L, new backend.dto.AreaRequest("Civil", "   "));
        assertEquals(null, area.getDescricao());
    }

    @Test
    void trocarImagemNaoAlteraAreaQuandoEnvioFalha() {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        area.setImagemUrl("https://antiga");
        when(areaDireitoRepository.findById(4L)).thenReturn(java.util.Optional.of(area));
        when(armazenamento.enviar(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("areas")))
                .thenThrow(new backend.exception.ArmazenamentoIndisponivelException(
                        org.springframework.http.HttpStatus.BAD_GATEWAY, "falhou", null));

        assertThrows(backend.exception.ArmazenamentoIndisponivelException.class,
                () -> areaDireitoService.trocarImagem(4L, null));
        assertEquals("https://antiga", area.getImagemUrl());
        org.mockito.Mockito.verify(areaDireitoRepository, org.mockito.Mockito.never()).save(area);
    }

    @Test
    void trocarImagemNaoAbreTransacaoDuranteEnvio() throws Exception {
        // O envio pode demorar; ele não pode segurar uma conexão do banco aberta.
        assertEquals(null, AreaDireitoService.class
                .getMethod("trocarImagem", Long.class, org.springframework.web.multipart.MultipartFile.class)
                .getAnnotation(org.springframework.transaction.annotation.Transactional.class));
        assertEquals(null, SiteService.class
                .getMethod("trocarHero", org.springframework.web.multipart.MultipartFile.class)
                .getAnnotation(org.springframework.transaction.annotation.Transactional.class));
    }
}
