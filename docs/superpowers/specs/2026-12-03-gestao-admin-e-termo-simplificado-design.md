# Gestão pelo painel admin e botão "Termo simplificado" — design

## Intenção
Os administradores precisam manter o dicionário sem mexer no banco: editar, excluir e desativar termos e
gerenciar áreas e categorias. Para o visitante, a página do termo mostra a definição jurídica e oferece a
explicação simplificada sob demanda.

## Objetivos
- Termos (somente ADMIN): editar todos os campos (nome, definição jurídica, explicação simples, fonte, área,
  categoria), excluir e desativar/reativar.
- Áreas e categorias (somente ADMIN): criar, renomear, excluir.
- Página pública do termo: a definição jurídica fica sempre visível. A explicação simplificada só aparece quando
  o visitante clica no botão "Termo simplificado", que fica à direita, na mesma linha do título "Definição
  jurídica", com as cores do site e uma transição suave. Sem explicação cadastrada, o botão não aparece.

## Fora do escopo
- Exemplos de uso (edição e exibição).
- Ativar ou desativar áreas e categorias.

## Decisões
- Coluna nova `termo.ativo BOOLEAN NOT NULL DEFAULT true`, só acrescentada, compatível com a versão no ar.
- As rotas públicas (`GET /termos`, `/termos/busca`, `/termos/{id}`, `/areas/{id}/termos`,
  `/categorias/{id}/termos`) mostram apenas termos ativos; um termo inativo responde 404 ao público.
- Rotas novas, protegidas por ADMIN: `GET /admin/termos` e `GET /admin/termos/{id}` (incluem os inativos),
  `PATCH /termos/{id}/ativo`, `POST/PUT/DELETE /areas` e `POST/PUT/DELETE /categorias`.
- `TermoRequest` ganha `explicacaoClara` (opcional, até 10000), `fonte` (opcional, até 255) e `ativo`
  (opcional, padrão true).
- Excluir área ou categoria com termos vinculados responde 409 com a mensagem "possui termos vinculados".
- Nomes de área e categoria são únicos: duplicado responde 409.
- Painel: um formulário único para criar e editar (`/admin/previa/termos/novo` e
  `/admin/previa/termos/:id/editar`); a lista de termos ganha Editar, Ativar/Desativar e a etiqueta "Inativo";
  as telas de áreas e categorias ganham adicionar, renomear e excluir, com confirmação.

## Abordagens consideradas
1. Coluna `ativo` mais rotas `/admin/*` para leitura completa (escolhida): o público nunca recebe termos inativos
   e o painel continua vendo tudo.
2. Exclusão lógica no lugar da exclusão: foi descartada porque o pedido pede excluir e desativar como coisas diferentes.
3. Filtrar os inativos só no frontend: descartada porque o termo inativo continuaria acessível pela API.
