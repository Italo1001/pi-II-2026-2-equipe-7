# Frontend do JurisFácil

Este guia descreve o frontend da branch `master`, no commit [`91f6d2f`](https://github.com/Italo1001/pi-II-2026-2-equipe-7/commit/91f6d2f0fa4100722c391aafcb14c8b1bd786603). O projeto usa React com JSX, Vite, React Router, Tailwind CSS e Lucide React. O backend é uma API HTTP em Spring Boot.

## Organização das pastas

Os caminhos da tabela são relativos a `JurisFacil/frontend/`.

| Caminho | Responsabilidade |
|---|---|
| `src/main.jsx` | Inicializa o React, monta o `BrowserRouter` e carrega o CSS global. |
| `src/App.jsx` | Registra as rotas públicas e administrativas e a página de rota inexistente. |
| `src/pages/` | Telas públicas, como `Home.jsx` e `TermDetail.jsx`, e o login em `AdminLogin.jsx`. |
| `src/pages/admin/` | Visão geral, listagem e cadastro de termos e consultas de categorias e áreas. |
| `src/components/` | Componentes reutilizáveis, como cabeçalho, índice de termos, conteúdo do termo e estados de requisição. |
| `src/components/admin/` | Layout, navegação e verificação de acesso do painel administrativo. |
| `src/api/api.js` | Funções que chamam a API e tratamento comum das respostas HTTP. |
| `src/auth/` | Leitura, armazenamento, expiração e encerramento da sessão administrativa. |
| `src/hooks/useApiResource.js` | Carregamento de dados com sessão, cancelamento de requisições e nova tentativa, usado no painel. |
| `src/utils/` | Funções de busca, validação de login e mensagens de requisição. |
| `src/data/` | Arquivos de dados locais, como `legalTerms.js`. A listagem pública atual vem da API. |
| `src/assets/` e `public/` | Recursos estáticos. Os de `src/assets/` podem ser importados no código. Os de `public/` são servidos diretamente. |
| `tests/` | Testes do frontend executados com `npm test`. |
| `vite.config.js`, `Dockerfile`, `nginx.conf` | Configuração do Vite, empacotamento e entrega do frontend com Nginx. |

As rotas públicas principais são `/` para consulta, `/termo/:id` para detalhes e `/admin/login` para autenticação. A rota `/teste` abre a tela de teste do backend. Sob `/admin/previa` ficam a visão geral e as subrotas `termos`, `termos/novo`, `categorias` e `areas`.

## Como o frontend se comunica com o backend

As telas importam funções de `src/api/api.js`. Internamente, `requestJson()` usa `fetch` para montar a requisição, serializar o corpo em JSON quando necessário e interpretar a resposta. Respostas `204` produzem `null`. A camada usa `ApiError` para identificar erros HTTP, falhas de rede e respostas inválidas. O componente `RequestState` e o arquivo `utils/requestMessages.js` concentram a exibição de carregamento, erros, listas vazias e novas tentativas quando aplicáveis.

- **Docker com Nginx.** Na configuração padrão, a URL base é `/api`. O navegador pede, por exemplo, `/api/termos`, e o Nginx encaminha para `http://backend:8080/termos`. O Nginx também serve `index.html` para rotas do React abertas diretamente.
- **Vite em desenvolvimento.** Com o backend disponível na porta 8080, crie `JurisFacil/frontend/.env.local` com `VITE_API_URL=http://localhost:8080`. Execute `npm ci` e `npm run dev` dentro de `JurisFacil/frontend/`. A configuração atual do Vite não tem proxy de API. Para acesso direto, a origem do frontend precisa estar na configuração de CORS do backend.
- **Fluxo público.** `Home.jsx` chama `listarTermos()` e adapta os dados para os componentes de exibição. A busca visual e os filtros da página operam sobre os dados carregados. `TermDetail.jsx` lê o ID da rota e chama `buscarTermo(id)` para carregar os detalhes.

| Função do frontend | Caminho no Spring Boot | Uso |
|---|---|---|
| `listarTermos(options)` | `GET /termos` | Carregar a lista. |
| `buscarTermo(id, options)` | `GET /termos/{id}` | Consultar os detalhes. |
| `pesquisarTermo(q, options)` | `GET /termos/busca?q=...` | Consultar pela API com um texto de busca. |
| `listarCategorias(options)` e `listarAreas(options)` | `GET /categorias` e `GET /areas` | Carregar as classificações. |
| `realizarLogin(email, senha, options)` | `POST /auth/login` | Obter os dados da sessão administrativa. |
| `cadastrarTermo(dados, options)` e `editarTermo(id, dados, options)` | `POST /termos` e `PUT /termos/{id}` | Enviar alterações autenticadas. A função de edição existe na camada de API, mas a revisão documentada só registra a tela de cadastro no roteador. |

## Autenticação no frontend

1. `AdminLogin.jsx` chama `realizarLogin()`, que envia `{ email, senha }` ao backend. Após uma resposta válida, a tela chama `startSession()`.
2. `auth/session.js` lê os campos do JWT, confere a expiração e exige a presença de `ADMIN` em `roles`. A sessão é armazenada no `localStorage` nas chaves `token` e `user`. A validação da assinatura do JWT e a autorização das operações protegidas ficam no backend.
3. As rotas do painel passam por `ProtectedRoute` e `RequireAdmin`. Sem sessão válida, o usuário é redirecionado para `/admin/login`, com a rota anterior no estado da navegação. Depois do login, `safeAdminDestination()` permite voltar a um caminho administrativo conhecido ou abre `/admin/previa`.
4. Operações autenticadas usam `Authorization: Bearer <token>`, inserido por `requestJson()`. Se o backend responder `401` para o token da sessão atual, a sessão é encerrada. A expiração e o botão **Sair da conta** também encerram a sessão, e o painel volta ao login.

## Como adicionar uma nova tela

1. Crie um componente em `src/pages/` para uma tela pública ou em `src/pages/admin/` para uma tela administrativa.
2. Importe o componente em `src/App.jsx` e registre a rota. Por exemplo, dentro da rota de `AdminLayout`, adicione `<Route path="relatorios" element={<AdminReports />} />` para servir o componente importado `AdminReports` em `/admin/previa/relatorios`.
3. Se a tela precisar aparecer no menu, acrescente um item ao array `navigation` em `src/components/admin/AdminLayout.jsx`. Para permitir o retorno à rota após o login, acrescente seu caminho em `safeAdminDestination()`.
4. Reutilize as funções de `src/api/api.js`. Se houver um novo endpoint, confira método, caminho, corpo e requisitos de autenticação no backend e siga o padrão de `requestJson()`. Para leituras administrativas, reutilize `useApiResource` e `RequestState`. Para leituras públicas, siga o padrão de `Home.jsx` ou `TermDetail.jsx`.
5. Confira a navegação pelo menu e pela URL direta. Teste carregamento, sucesso, lista vazia e erro. Em uma tela administrativa, abra a URL sem sessão e confira o retorno após o login. Valide as requisições na aba **Network** do navegador e execute `npm test`.

## Exemplos de integração

### Consultar os detalhes de um termo

Este trecho pode ser usado dentro de uma tela pública em `src/pages/` com a rota `/termo/:id`. Ele usa o ID da URL e cancela a requisição ao sair da tela ou mudar de termo.

```jsx
import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { buscarTermo } from '../api/api';
import RequestState from '../components/RequestState';

export default function ConsultaTermo() {
  const { id } = useParams();
  const [resposta, setResposta] = useState(null);
  const atual = resposta?.id === id ? resposta : null;

  useEffect(() => {
    const controller = new AbortController();

    buscarTermo(id, { signal: controller.signal })
      .then(termo => {
        if (!controller.signal.aborted) setResposta({ id, termo });
      })
      .catch(error => {
        if (!controller.signal.aborted) setResposta({ id, error });
      });

    return () => controller.abort();
  }, [id]);

  return (
    <>
      <RequestState
        loading={!atual}
        loadingMessage="Carregando termo..."
        error={atual?.error}
      />
      {atual?.termo && (
        <article>
          <h1>{atual.termo.nome}</h1>
          <p>{atual.termo.significado}</p>
        </article>
      )}
    </>
  );
}
```

### Cadastrar um termo no painel

Trecho para o manipulador de envio de `src/pages/admin/AdminTermForm.jsx`, com `cadastrarTermo` importada de `../../api/api`. Valide os campos e confirme que os IDs correspondem às opções carregadas antes do envio.

```jsx
try {
  await cadastrarTermo({
    termo: nome.trim(),
    significado: tecnica.trim(),
    categoriaId: Number(categoriaId),
    areaId: Number(area),
  });

  setMessage(requestMessages.saved);
} catch (error) {
  setMessage(getRequestMessage(error));
} finally {
  setLoading(false);
}
```

A função envia `POST /termos` com o corpo em JSON e o token da sessão. No formulário existente, as opções vêm de `listarCategorias()` e `listarAreas()`. Os valores dos seletores são convertidos para números, e o formulário preserva os dados preenchidos se o envio falhar.

Para conferir o contrato e o caminho de publicação, consulte [contrato da API](../Documentos%20feitos%20pelos%20membros%20da%20equipe/api/contrato_api.md) e [guia de deploy](deploy.md).
