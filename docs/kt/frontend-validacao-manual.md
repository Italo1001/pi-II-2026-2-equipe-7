# KT — Validação manual do frontend do JurisFácil

Sprint 6 · Frontend 3 · Responsável: Rykelme Gonçalves. Ambiente local com Docker. Commit testado: **[preencher com git rev-parse --short HEAD no PC usado]**. Data da rodada: **[confirmar]**. PC: **[sistema, navegador e versão]**. Celular físico: **[modelo, sistema, navegador e versão]**.

## Resultados informados pelo responsável

| Cenário | Resultado observado | Evidência |
|---|---|---|
| Login no PC, senha vazia | Passou. Solicitou a senha e bloqueou o acesso. | [Print](evidencias/manuais/LoginPC-senha-vazia.png) |
| Login no PC, ambos os campos vazios | Passou. Solicitou e-mail e senha e bloqueou o acesso. | [Print](evidencias/manuais/LoginPC-campos-vazios.png) |
| Login no PC, e-mail malformado | Passou. Solicitou um endereço válido e bloqueou o acesso. | [Print](evidencias/manuais/LoginPC-email-malformatado.png) |
| Login no PC, credenciais válidas | Passou. Permitiu o acesso ao painel. | [Print](evidencias/manuais/LoginPC-valido.png) |
| Cadastro no PC, campos vazios | Passou. Impediu salvar e direcionou o foco ao nome. | [Print](evidencias/manuais/Teste-cadastro-termo-vaziopng.png) |
| Cadastro no PC, campos habilitados preenchidos | Falhou. Solicitou revisão dos campos e não permitiu salvar. Causa não confirmada. | [Print](evidencias/manuais/Teste-cadastro-termo-preenchidos.png) |
| Layout no celular, retrato e paisagem | Passou nas telas verificadas pelo responsável. Não foram percebidos cortes ou inconsistências. | [Início](evidencias/manuais/Layout-inicio-celular.jpeg) · [Login](evidencias/manuais/Layout-login-celular.jpeg) · [Detalhes](evidencias/manuais/Layout-detalhes-celular.jpeg) · [Termo inexistente](evidencias/manuais/Layout-termoInesistente-celular.jpeg) |

## Limitações e próximos testes

- O erro de cadastro bloqueou a verificação de persistência, duplicidade e consulta do termo novo pelo celular. Após a correção, cadastrar um termo sintético único, recarregar, conferir a quantidade e abrir o detalhe no celular.
- Rejeição de senha incorreta com e-mail válido: sem resultado manual informado.
- Busca por termo existente seguida de abertura do detalhe: confirmar o percurso; o print do detalhe isoladamente não demonstra como a página foi acessada.
- Aprovação do layout não equivale a validação integral de acessibilidade. Na rodada automatizada anterior houve falha de foco ao abrir o diálogo de exclusão, sem reteste manual informado. VoiceOver, teclado virtual e percurso completo por teclado não avaliados nesta rodada.
