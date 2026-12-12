# Imagens do site e áreas editáveis — plano de implementação

> **Para agentes:** sub-skill obrigatória: superpowers:executing-plans. Os passos usam checkbox (`- [ ]`).

**Objetivo:** permitir que o administrador envie a imagem de fundo da busca e, por área, a imagem e a descrição do cartão, com o site público usando esses dados.
**Arquitetura:** o backend recebe o multipart, valida e grava no Supabase Storage pela API REST (`POST {SUPABASE_URL}/storage/v1/object/{bucket}/{nome}` com service role), e guarda a URL pública no Postgres. O frontend lê `/areas` e `/site`.
**Tecnologias:** Spring Boot 4.1 (`RestClient`, `MultipartFile`), PostgreSQL/Supabase Storage, React 19.
**Spec:** `docs/superpowers/specs/2026-12-03-imagens-e-areas-design.md`

## Restrições globais
- Aceitos: `image/jpeg`, `image/png`, `image/webp`, até 5 MB, conferidos pelos primeiros bytes (JPEG `FF D8 FF`; PNG `89 50 4E 47`; WebP `RIFF....WEBP`).
- Nome do objeto: `{pasta}/{UUID}.{ext}`, com pasta `hero` ou `areas`.
- Sem `SUPABASE_URL`/`SUPABASE_SERVICE_ROLE_KEY` → 503 "Envio de imagens não configurado".
- `descricao` da área: opcional, até 200 caracteres (vazio vira null).
- Toda rota de escrita exige ADMIN (fica fora da lista de `permitAll`); `GET /site` é pública.

## Pontos de atenção na revisão
1. Arquivo com extensão `.jpg`, mas com conteúdo que não é imagem (ex.: HTML) → 400, nada é enviado ao Storage.
2. Arquivo acima de 5 MB → 400 ou 413 com mensagem clara no painel, sem 500.
3. Falha do Storage (chave errada, rede) → 502 com mensagem genérica; a URL antiga continua.
4. Área sem imagem ou descrição cadastrada → o cartão usa a imagem e o texto padrão atuais.
5. `GET /site` sem configuração → `{ "heroImagemUrl": null }`, e o site usa a imagem padrão.

### Tarefa 1: Banco e bucket
Arquivos: `bancoDados/migracoes/003_imagens_e_areas.sql`, `schema.sql`. Colunas `area_direito.descricao` e `imagem_url`; tabela `configuracao_site` com RLS e REVOKE para anon/authenticated. Bucket: `insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types) values ('jurisfacil-imagens', 'jurisfacil-imagens', true, 5242880, '{image/jpeg,image/png,image/webp}') on conflict do nothing`.
- [ ] Verificar no Postgres local: o schema mais o seed carregam e a migração roda duas vezes.

### Tarefa 2: Backend
Criar `service/ArmazenamentoImagemService.java` com `String enviar(MultipartFile arquivo, String pasta)` (valida e envia, devolve a URL pública `{SUPABASE_URL}/storage/v1/object/public/{bucket}/{nome}`); exceções `ImagemInvalidaException` (400), `ArmazenamentoIndisponivelException` (503 sem configuração, 502 em falha). Criar `model/ConfiguracaoSite`, `repository/ConfiguracaoSiteRepository`, `service/SiteService` (`heroImagemUrl()` e `trocarHero(MultipartFile)`), `controller/SiteController` (`GET /site`, `POST /site/imagem-hero`). `AreaDireito` com `descricao` e `imagemUrl`; `dto/AreaRequest(nome, descricao)` no `PUT/POST /areas`; `POST /areas/{id}/imagem`. Multipart com 5 MB (`spring.servlet.multipart.max-file-size=5MB`, `max-request-size=6MB`); handler para `MaxUploadSizeExceededException` → 413.
- [ ] Testes: `ArmazenamentoImagemServiceTest` (`rejeitaConteudoQueNaoEImagem`, `rejeitaTipoNaoPermitido`, `semConfiguracaoLanca503`, `aceitaPngEMontaUrlPublica` com RestClient falso), `SiteControllerTest` (`getSiteSemConfiguracaoRetornaNull`), integração (`enviarHeroSemTokenRetornaUnauthorized`, `getSiteEPublico`), `AreaDireitoControllerTest` (`renomearComDescricao`).

### Tarefa 3: Frontend do painel
`api.js`: `obterSite`, `enviarImagemHero(arquivo)`, `enviarImagemArea(id, arquivo)` (FormData, autenticado, sem Content-Type manual) e `renomearArea(id, nome, descricao)`. Tela `AdminAppearance.jsx` na rota `/admin/previa/aparencia` e item "Aparência do site" no menu. A tela de Áreas ganha miniatura, "Trocar imagem" (input de arquivo com accept) e descrição na edição. Mensagens para 400, 413 e 503.
- [ ] Teste: `enviarImagemArea envia FormData com token e sem Content-Type JSON`.

### Tarefa 4: Site público
`Home` busca `listarAreas` e `obterSite` junto com os termos (falha nesses dois não impede a página); `CategoryLibrary` usa `imagemUrl` e `descricao` da área, com o padrão atual como reserva; `SearchHero` recebe `heroImagem`. CSP: liberar `https://buugowflhmrhwfjgakuz.supabase.co` em `img-src` (vercel.json e nginx.conf).
- [ ] Build e lint; screenshot da home com uma imagem cadastrada (mock).

### Tarefa 5: Publicação
- [ ] Revisão do branch inteiro; aplicar a 003 e criar o bucket no Supabase; CI verde; instruções ao usuário para colocar `SUPABASE_URL` e `SUPABASE_SERVICE_ROLE_KEY` no Render.
