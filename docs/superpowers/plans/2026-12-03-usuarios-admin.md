# Usuários do painel — plano

**Spec:** `docs/superpowers/specs/2026-12-03-usuarios-admin-design.md`. Execução: executing-plans (inline).

## Restrições globais
- Senha nova: no mínimo 12 caracteres, no máximo 72 bytes (UTF-8), diferente da atual. Senha provisória: mesma regra.
- Papéis no JWT: `ADMIN` (normal) ou `SENHA_PROVISORIA` (só `PUT /auth/senha`).
- Master conferido no banco (não no token) em cada operação restrita a ele.

## Pontos de atenção na revisão
1. Um token emitido antes da troca de senha ou da remoção → 401 na próxima requisição.
2. Cadastrar um e-mail que já existe (com maiúsculas diferentes) → 409 com a mensagem "Já existe um usuário com esse e-mail."
3. O master tenta remover a si mesmo → 400 ou 409; um admin comum tenta remover → 403.
4. Um token `SENHA_PROVISORIA` tenta `GET /admin/termos` → 403.
5. O master redefine a senha de alguém que está logado → a sessão dele cai e o próximo login exige troca.

### T1 Banco: migração 004 e schema.
### T2 Backend: entidade, AuthService (token conforme trocarSenha, claim iat), filtro de sessão válida, UsuarioService e Controller, PUT /auth/senha, testes.
### T3 Frontend: sessão aceita SENHA_PROVISORIA, página /admin/trocar-senha, tela Usuários, "Minha senha", testes.
### T4 Publicação: migração no Supabase, revisão, PR.
