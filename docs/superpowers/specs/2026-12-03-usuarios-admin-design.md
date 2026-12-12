# Usuários do painel — design

## Intenção
Dar acesso ao painel a outras pessoas sem mexer no banco: um admin cadastra o e-mail com uma senha provisória, e
a pessoa troca a senha no primeiro acesso. Cada um pode trocar a própria senha.

## Decisões (aprovadas pelo usuário)
- Todos são administradores (mesmo poder sobre o conteúdo). Existe um **admin master**: o administrador atual
  (it4l0s0us42020@gmail.com, o de menor id), que não pode ser removido.
- Qualquer admin cadastra usuários: nome, e-mail e senha provisória.
- Senha provisória: o login devolve um token restrito (papel `SENHA_PROVISORIA`), que só serve para trocar a
  senha; o painel inteiro fica bloqueado até a troca.
- Só o master redefine a senha de outro (gera uma nova senha provisória) e remove usuários. Ninguém remove a si
  mesmo nem o master.
- Trocar a própria senha exige a senha atual. Regra: no mínimo 12 caracteres, no máximo 72 bytes (limite do
  BCrypt), diferente da atual.
- Remover alguém ou trocar a senha encerra na hora as sessões antigas daquela pessoa: cada requisição autenticada
  confere se o administrador ainda existe e se o token foi emitido depois da última troca de senha
  (`senha_alterada_em`).

## Dados
`administrador` ganha `master BOOLEAN NOT NULL DEFAULT false`, `trocar_senha BOOLEAN NOT NULL DEFAULT false` e
`senha_alterada_em TIMESTAMPTZ`. A migração 004 marca como master o administrador de menor id.
`AdministradorInicial` cria o primeiro admin já como master.

## Rotas
- `GET /admin/usuarios` e `POST /admin/usuarios` (ADMIN).
- `POST /admin/usuarios/{id}/senha` e `DELETE /admin/usuarios/{id}` (só o master; conferido no servidor).
- `PUT /auth/senha` (ADMIN ou SENHA_PROVISORIA): `{senhaAtual, novaSenha}`; devolve um novo login (token).
- O login devolve `administrador.master` e `trocarSenha`.

## Fora do escopo
Convite por e-mail, recuperação de senha por e-mail, perfis diferentes de administrador, troca de master.
