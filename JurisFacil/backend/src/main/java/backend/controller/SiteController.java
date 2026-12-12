package backend.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import backend.dto.SiteResponse;
import backend.service.SiteService;

@RestController
@RequestMapping("/site")
public class SiteController {

    private final SiteService siteService;

    public SiteController(SiteService siteService) {
        this.siteService = siteService;
    }

    // Público: imagens configuradas para o site
    @GetMapping
    public SiteResponse obter() {
        return new SiteResponse(siteService.heroImagemUrl());
    }

    // Somente administradores (fora da lista pública do SecurityConfig)
    @PostMapping(path = "/imagem-hero", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SiteResponse trocarHero(@RequestParam("arquivo") MultipartFile arquivo) {
        return new SiteResponse(siteService.trocarHero(arquivo));
    }
}
