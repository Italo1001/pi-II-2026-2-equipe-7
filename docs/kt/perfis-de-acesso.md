# Perfis de acesso — JurisFácil

## 1. Objetivo

Definir a separação entre recursos públicos e operações administrativas, mantendo o princípio do menor privilégio.

## 2. Perfis

| Perfil | Autenticação | Permissões documentadas |
|---|---|---|
| Visitante | Não | Pesquisar termos, consultar significados, visualizar exemplos disponíveis, navegar por categorias, filtrar termos e acessar a página sobre o projeto. |
| Administrador autenticado/autorizado | Sim | Acessar a área administrativa e executar operações de manutenção de termos e categorias conforme permissões concedidas. |

> A documentação pública consultada confirma a existência de acesso público e operações administrativas protegidas. Não foi possível confirmar uma hierarquia adicional de papéis (por exemplo, editor, revisor ou superadministrador). Não criar esses perfis sem confirmação no código e na regra aprovada.

## 3. Matriz de permissões

| Funcionalidade | Visitante | Administrador |
|---|---:|---:|
| Pesquisar termos | Permitido | Permitido |
| Consultar significado | Permitido | Permitido |
| Visualizar exemplos | Permitido | Permitido |
| Visualizar categorias | Permitido | Permitido |
| Filtrar por categoria | Permitido | Permitido |
| Acessar página sobre | Permitido | Permitido |
| Fazer login administrativo | Não se aplica | Permitido |
| Cadastrar termos | Negado | Permitido |
| Editar termos | Negado | Permitido |
| Excluir termos | Negado | Permitido |
| Gerenciar categorias | Negado | Permitido |

## 4. Requisitos de segurança

1. A API deve validar o token JWT nas rotas protegidas.
2. A autorização deve ser aplicada no backend, mesmo quando o frontend oculta controles administrativos.
3. Tokens expirados ou inválidos não devem permitir operações administrativas.
4. Credenciais e segredos não devem ser registrados em logs nem versionados.
5. Contas administrativas devem ser entregues por canal seguro e não compartilhadas publicamente.

## 5. Pontos a confirmar na implementação

- Nome exato do papel/authority configurado no Spring Security.
- Existência de mais de um perfil administrativo.
- Política de criação, bloqueio e recuperação de contas.
- Duração do token e procedimento de renovação/logout.
- Rotas públicas e protegidas conforme Swagger e configuração de segurança.

## 6. Referências

- `docs/transferencia-conhecimento.md`
- `docs/manual-do-usuario.md`
- Issue [#224 — documentar telas, rotas, perfil e requisitos](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/224)
