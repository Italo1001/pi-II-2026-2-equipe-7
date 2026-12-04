# Mapeamento de Telas, API e Requisitos Funcionais — JurisFácil

## 1. Objetivo

Documentar as telas do frontend do JurisFácil, relacionando suas rotas, endpoints da API, perfis de acesso, requisitos funcionais e restrições de acesso.

## 2. Perfis de acesso

- **Público:** pode acessar as páginas públicas do dicionário sem autenticação.
- **Administrador autenticado:** pode acessar as páginas administrativas após o login e a validação da sessão.
- **Visitante não autenticado:** ao tentar acessar uma rota administrativa protegida, é redirecionado para `/admin/login`.

O frontend verifica a presença de uma sessão administrativa válida. A autorização efetiva também deve ser garantida pelo backend.

## 3. Mapeamento das telas

### 3.1. Página inicial — `/`

- **Componente:** `Home`
- **Perfil autorizado:** público.
- **Endpoints:**
  - `GET /termos` — listagem de termos.
  - `GET /termos/busca?q={consulta}` — pesquisa de termos.
  - `GET /categorias` — consulta das categorias.
- **Requisitos relacionados:** RF-01, RF-04, RF-05, RF-11 e RF-12.
- **Restrições:** não exige login administrativo.

### 3.2. Detalhes do termo — `/termo/:id`

- **Componente:** `TermDetail`
- **Perfil autorizado:** público.
- **Endpoint:** `GET /termos/{id}`.
- **Requisito relacionado:** RF-05.
- **Comportamentos:** exibição dos dados do termo, carregamento, tratamento de erros e opção de retornar ao dicionário.

### 3.3. Login administrativo — `/admin/login`

- **Componente:** `AdminLogin`
- **Perfil autorizado:** público, para autenticação.
- **Endpoint:** `POST /auth/login`.
- **Requisitos relacionados:** RF-06 e RF-14.
- **Comportamentos:** validação de credenciais, exibição de erros, carregamento e criação da sessão após autenticação bem-sucedida.

### 3.4. Visão geral administrativa — `/admin/previa`

- **Componente:** `AdminOverview`
- **Perfil autorizado:** administrador autenticado.
- **Endpoints:** `GET /termos`, `GET /categorias` e `GET /areas`.
- **Requisitos relacionados:** RF-05 e RF-14.
- **Restrições:** rota protegida por `ProtectedRoute` e `RequireAdmin`.

### 3.5. Gerenciamento de termos — `/admin/previa/termos`

- **Componente:** `AdminTerms`
- **Perfil autorizado:** administrador autenticado.
- **Endpoints:** `GET /termos` e `DELETE /termos/{id}`.
- **Requisitos relacionados:** RF-05, RF-08, RF-09 e RF-14.
- **Comportamentos:** listagem e pesquisa de termos.
- **Observação:** a integração efetiva da edição (RF-08) e da exclusão (RF-09) precisa ser confirmada.

### 3.6. Cadastro de termos — `/admin/previa/termos/novo`

- **Componente:** `AdminTermForm`
- **Perfil autorizado:** administrador autenticado.
- **Endpoints:** `GET /categorias`, `GET /areas` e `POST /termos`.
- **Requisitos relacionados:** RF-07 e RF-14.
- **Comportamentos:** validação de campos, seleção de categoria e área e envio dos dados para a API.

### 3.7. Categorias — `/admin/previa/categorias`

- **Componente:** `AdminTaxonomy`, com `type="categorias"`.
- **Perfil autorizado:** administrador autenticado.
- **Endpoint:** `GET /categorias`.
- **Requisitos relacionados:** RF-04, RF-10 e RF-14.
- **Comportamento:** listagem de categorias.

### 3.8. Áreas do Direito — `/admin/previa/areas`

- **Componente:** `AdminTaxonomy`, com `type="areas"`.
- **Perfil autorizado:** administrador autenticado.
- **Endpoint:** `GET /areas`.
- **Requisito relacionado:** RF-14.
- **Comportamento:** listagem das áreas do Direito.

### 3.9. Teste do backend — `/teste`

- **Componente:** `TesteBackend`.
- **Perfil autorizado:** público.
- **Endpoints:** `GET /termos` e `GET /termos/{id}`.
- **Requisito funcional:** nenhum RF específico identificado.
- **Objetivo:** auxiliar na verificação da comunicação com o backend.

### 3.10. Página não encontrada — `*`

- **Componente:** `NotFound`.
- **Perfil autorizado:** público.
- **Endpoint:** nenhum endpoint de negócio.
- **Requisito funcional:** nenhum RF específico identificado.
- **Comportamento:** tratamento de rotas inexistentes.

## 4. Requisitos funcionais relacionados

| Requisito | Descrição | Tela relacionada |
|---|---|---|
| RF-01 | Pesquisa de termos jurídicos | Página inicial |
| RF-02 | Significado simplificado | Detalhes do termo |
| RF-03 | Exemplos de uso | Detalhes do termo |
| RF-04 | Organização por categorias | Página inicial e categorias |
| RF-05 | Visualização dos termos cadastrados | Página inicial, detalhes e administração |
| RF-06 | Login do administrador | Login administrativo |
| RF-07 | Cadastro de novos termos | Cadastro de termos |
| RF-08 | Edição de termos | Gerenciamento de termos; confirmar integração |
| RF-09 | Exclusão de termos | Gerenciamento de termos; confirmar integração |
| RF-10 | Gerenciamento de categorias | Categorias |
| RF-11 | Aviso de termo não cadastrado | Pesquisa |
| RF-12 | Filtragem por categoria | Página inicial |
| RF-13 | Página sobre o projeto | Rota não identificada no mapeamento |
| RF-14 | Controle de acesso administrativo | Login e painel administrativo |

## 5. API e integração

O módulo `frontend/src/api/api.js` centraliza as chamadas HTTP realizadas pelo frontend.

As operações identificadas incluem consultas por meio de `GET`, autenticação por `POST /auth/login` e cadastro por `POST /termos`.

As operações de edição e exclusão precisam ter sua integração efetiva confirmada. A existência de uma função no frontend não comprova, isoladamente, que o endpoint esteja disponível e funcionando no backend.

## 6. Restrições de acesso

As rotas administrativas são protegidas no frontend por mecanismos como `ProtectedRoute` e `RequireAdmin`.

A sessão administrativa exige as informações previstas pela aplicação, incluindo a identificação do administrador e a função `ADMIN`.

Visitantes sem uma sessão válida são redirecionados para `/admin/login`. A autorização efetiva das operações protegidas também deve ser validada pelo backend.

## 7. Considerações finais

Este documento relaciona as principais telas do frontend do JurisFácil às rotas da aplicação, aos endpoints da API, aos perfis de acesso e aos requisitos funcionais correspondentes.

A integração das operações de edição (RF-08) e exclusão (RF-09) permanece sujeita a confirmação.
