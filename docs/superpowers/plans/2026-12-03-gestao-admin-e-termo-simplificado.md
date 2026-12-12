# Gestão pelo painel admin e botão "Termo simplificado" — plano de implementação

> **Para agentes:** sub-skill obrigatória: superpowers:subagent-driven-development ou superpowers:executing-plans. Os passos usam checkbox (`- [ ]`).

**Objetivo:** permitir que administradores editem, excluam e desativem termos e gerenciem áreas e categorias pelo painel, e mostrar a explicação simplificada no site só quando o visitante pedir.

**Arquitetura:** coluna `termo.ativo` no PostgreSQL; o backend Spring Boot filtra os termos ativos nas rotas públicas e expõe rotas `/admin/*` e de escrita protegidas por `ROLE_ADMIN` (via `anyRequest().hasRole("ADMIN")`, que já existe). O frontend React ganha um formulário único de criar e editar, ações na lista de termos, CRUD de áreas e categorias e um botão na página pública do termo.

**Tecnologias:** Spring Boot 4.1 / Java 21 / JPA, PostgreSQL (Supabase), React 19 + Vite + Tailwind, testes com JUnit e Mockito e com `node --test`.

**Spec:** `docs/superpowers/specs/2026-12-03-gestao-admin-e-termo-simplificado-design.md`

## Restrições globais
- Somente ADMIN escreve: toda rota nova de escrita ou `/admin/*` fica fora da lista de `permitAll` do `SecurityConfig`.
- O público nunca recebe um termo com `ativo = false` (nem em lista, busca, detalhe ou filtro por área ou categoria).
- `explicacaoClara` com até 10000 caracteres e opcional; `fonte` com até 255 e opcional; nome de área ou categoria obrigatório, com até 100.
- Excluir área ou categoria com termos vinculados → 409, mensagem "possui termos vinculados".
- Botão público: texto "Termo simplificado" (aberto: "Ocultar termo simplificado"), à direita na mesma linha do título "Definição jurídica", com as cores do site (`#8C7356`, `#EEEAE4`, `#D4D1CC`, `#1A1C1E`) e transição suave; não aparece quando o termo não tem explicação simples.
- A migração no banco só acrescenta: `ADD COLUMN ativo BOOLEAN NOT NULL DEFAULT true`.

## Pontos de atenção na revisão
1. Termo inativo aberto pelo link direto `/termo/:id` → 404 ("Termo não encontrado"), e não a página.
2. Renomear área ou categoria para um nome que já existe → 409, mensagem amigável no painel, e o nome antigo continua.
3. `explicacaoClara` ou `fonte` enviadas vazias ou só com espaços → gravadas como `null` (o botão não aparece).
4. Desativar o último termo de uma área → a área continua listada e `/areas/{id}/termos` devolve a lista vazia, não 404.
5. Excluir um termo que tem exemplos → os exemplos são apagados junto (cascade, ou `deleteByTermoId`, que já existe).

---

### Tarefa 1: Coluna `ativo` no banco
**Arquivos:** criar `JurisFacil/bancoDados/migracoes/002_termo_ativo.sql`; alterar `JurisFacil/bancoDados/schema.sql` (tabela `termo`).
- [ ] `ALTER TABLE termo ADD COLUMN IF NOT EXISTS ativo BOOLEAN NOT NULL DEFAULT true;` e o índice `ix_termo_ativo` em `(ativo)`.
- [ ] Verificar no Postgres local: o schema mais o seed carregam, a migração roda duas vezes sem erro e todos os termos ficam com `ativo = true`.
- [ ] Commit.

### Tarefa 2: Termos no backend (ativo, campos novos, rotas admin)
**Arquivos:** `model/Termo.java`, `dto/TermoRequest.java`, `dto/TermoResponse.java`, `repository/TermoRepository.java`, `service/TermoService.java`, `service/AreaDireitoService.java`, `service/CategoriaService.java`, `controller/TermoController.java`, criar `controller/AdminTermoController.java`, criar `dto/AtivoRequest.java`; testes em `TermoServiceTest`, `TermoControllerTest`, `DadosFixosApiTests`, `BackendApplicationTests`.

**Interfaces produzidas:**
- `Termo`: `boolean ativo` (padrão `true`), `isAtivo()` e `setAtivo(boolean)`; `getCategoriaId()` e `getAreaId()` serializados, para o formulário de edição.
- `TermoRequest(String termo, String significado, String explicacaoClara, String fonte, Long categoriaId, Long areaId, Boolean ativo)`.
- `TermoResponse(Long id, String termo, String significado, String explicacaoClara, String fonte, Long categoriaId, Long areaId, boolean ativo)`.
- `AtivoRequest(@NotNull Boolean ativo)`.
- `TermoRepository`: `findByAtivoTrue()`, `findByAtivoTrueAndNomeContainingIgnoreCase(String)`, `findByIdAndAtivoTrue(Long)`, `findByAtivoTrueAndArea_Id(Long)`, `findByAtivoTrueAndCategoriaId(Long)`, `existsByArea_Id(Long)`, `existsByCategoriaId(Long)`.
- `TermoService`: `listarTermos()` e `buscarPorId(Long)` passam a ser só para os ativos; novos `listarTodos()`, `buscarQualquer(Long)` e `alterarAtivo(Long, boolean): TermoResponse`; `criar` e `atualizar` gravam `explicacaoClara` e `fonte` (vazio → `null`) e `ativo` (`null` → `true`); `excluir` e `atualizar` usam `buscarQualquer`.
- Rotas: `GET /admin/termos`, `GET /admin/termos/{id}` e `PATCH /termos/{id}/ativo` (corpo `{"ativo": false}`).

- [ ] Testes (devem falhar antes): `listarTermosRetornaSomenteAtivos`, `buscarTermoInativoLancaNaoEncontrado`, `alterarAtivoDesativaTermo`, `criarGravaExplicacaoEFonteENormalizaVazioParaNull`, `atualizarTermoInativoFunciona`; no controller, `patchAtivoRetornaTermoAtualizado`; na integração, `adminTermosSemTokenRetornaUnauthorized`, `patchAtivoSemTokenRetornaUnauthorized` e `termoDesativadoSomeDaRotaPublica` (cria um termo pelo repositório com `ativo=false` e verifica 404 em `GET /termos/{id}`).
- [ ] Implementar; ajustar os testes existentes aos novos construtores de `TermoRequest` e `TermoResponse`.
- [ ] Ajustar `AreaDireitoService` e `CategoriaService` para usar as consultas `AtivoTrue`.
- [ ] Commit.

### Tarefa 3: CRUD de áreas e categorias no backend
**Arquivos:** criar `dto/NomeRequest.java` (`@NotBlank @Size(max=100) String nome`), criar `exception/RecursoEmUsoException.java` (RuntimeException → 409 no `GlobalExceptionHandler`); alterar `AreaDireitoService`, `CategoriaService`, `AreaDireitoController` e `CategoriaController`; testes nos testes de controller e de service.

**Interfaces:** `criar(NomeRequest)`, `renomear(Long, NomeRequest)` e `excluir(Long)` em cada service (o `excluir` lança `RecursoEmUsoException("Área possui termos vinculados.")` ou `("Categoria possui termos vinculados.")` quando `existsBy...` é verdadeiro); rotas `POST /areas` (201), `PUT /areas/{id}` (200), `DELETE /areas/{id}` (204) e o mesmo em `/categorias`.
- [ ] Testes: `excluirAreaComTermosLancaEmUso`, `excluirCategoriaComTermosRetorna409`, `criarAreaRetorna201`, `renomearAreaInexistenteRetorna404` e, na integração, `criarAreaSemTokenRetornaUnauthorized`.
- [ ] Implementar e rodar o CI (o Maven Central está bloqueado neste ambiente: validar pelo PR).
- [ ] Commit.

### Tarefa 4: Painel — lista e formulário de termos
**Arquivos:** `src/api/api.js`, `src/App.jsx`, `src/pages/admin/AdminTerms.jsx`, `src/pages/admin/AdminTermForm.jsx`, `src/components/admin/AdminLayout.jsx` (se precisar), `src/auth/session.js` (`safeAdminDestination`), `tests/api.test.mjs`.

**Interfaces:** em `api.js`: `listarTermosAdmin`, `buscarTermoAdmin(id)`, `alterarAtivoTermo(id, ativo)`, `cadastrarTermo` e `editarTermo` (enviando `termo`, `significado`, `explicacaoClara`, `fonte`, `categoriaId`, `areaId` e `ativo`); rota `/admin/previa/termos/:id/editar`.
- [ ] Teste: `alterarAtivoTermo envia PATCH autenticado com {ativo}` e `listarTermosAdmin usa /admin/termos com token`.
- [ ] A lista usa `listarTermosAdmin`, mostra a etiqueta "Inativo" e ganha os botões Editar e Desativar/Reativar (a exclusão continua com confirmação).
- [ ] Formulário único: modo edição quando há `:id`, carrega com `buscarTermoAdmin`; campos habilitados para explicação simples, fonte e a chave "Termo ativo"; o campo duplicado "Explicação simplificada" e o "Exemplo de uso" saem.
- [ ] `npm test`, `npm run lint` e `npm run build` passando; commit.

### Tarefa 5: Painel — áreas e categorias
**Arquivos:** `src/api/api.js` (`criarArea`, `renomearArea`, `excluirArea`, `criarCategoria`, `renomearCategoria`, `excluirCategoria`), `src/pages/admin/AdminTaxonomy.jsx`, `src/utils/requestMessages.js` (`inUse` para 409).
- [ ] Teste: `excluirArea com 409 gera mensagem de vínculo` (via `getRequestMessage`).
- [ ] Tela: formulário "Adicionar"; cada item com Renomear (edição inline, Salvar/Cancelar) e Excluir com confirmação; recarrega depois de cada ação.
- [ ] Testes, lint e build; commit.

### Tarefa 6: Página pública — botão "Termo simplificado"
**Arquivos:** `src/pages/TermDetail.jsx`.
- [ ] Cabeçalho da seção como `flex items-center justify-between`: `h2` "Definição jurídica" à esquerda e um botão à direita (`aria-expanded`, `aria-controls`), visível só quando houver `explicacaoClara`.
- [ ] Painel da explicação simples recolhido por padrão, com transição suave (`grid-rows-[0fr]` → `grid-rows-[1fr]` mais opacidade, `transition-all duration-300`, respeitando `motion-reduce`).
- [ ] Build e lint; commit.

### Tarefa 7: Publicação
- [ ] Revisão do branch inteiro por um revisor novo.
- [ ] Aplicar a `002_termo_ativo.sql` no Supabase (`buugowflhmrhwfjgakuz`) antes do merge (é compatível com a versão no ar).
- [ ] Push e PR para a `master`; CI verde; o usuário leva para a `main` e o Render e o Vercel publicam.
