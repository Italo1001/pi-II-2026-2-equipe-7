# JurisFácil | KT de validação do frontend — Sprint 6

**Resultado: aprovação parcial.** O login funcionou nos cenários manuais avaliados. As telas verificadas no celular mantiveram o layout em retrato e paisagem. O cadastro de um termo com os campos editáveis preenchidos falhou, impedindo a verificação da persistência.

## 1. Ambiente e alcance

| Rodada | Ambiente | Identificação |
|---|---|---|
| Manual no PC | Aplicação executada com Docker local | Navegador, versão, data e commit da rodada não informados |
| Manual no celular físico | Verificação visual em retrato e paisagem | Modelo, sistema, navegador e versão não informados |
| Automatizada de referência | Clone da branch master; Chromium em Linux, com respostas de API controladas nos testes de interface | Commit `275e833`, 06/12/2026 |

## 2. Resultados manuais

| Cenário | Resultado | Comportamento observado |
|---|---|---|
| Login no PC: senha vazia | Passou | Exibiu “informe sua senha” e bloqueou o acesso. |
| Login no PC: e-mail e senha vazios | Passou | Solicitou o preenchimento dos dois campos e bloqueou o acesso. |
| Login no PC: e-mail malformado | Passou | Solicitou um e-mail válido e bloqueou o acesso. |
| Login no PC: credenciais válidas | Passou | Permitiu o acesso ao sistema. |
| Novo termo no PC: formulário vazio | Passou | Impediu o salvamento e direcionou o foco ao campo nome. |
| Novo termo no PC: campos editáveis preenchidos | Falhou | Pediu a revisão dos campos e não salvou o termo. A causa não foi determinada. |
| Consulta do termo após recarregar ou em outro aparelho | Bloqueado | O cadastro não foi concluído; não foi possível verificar se o registro persistiria. |
| Layout no celular físico | Passou nas telas verificadas | Em retrato e paisagem, não foram observados cortes, sobreposições ou inconsistências de layout. |

Os [registros manuais por cenário e os respectivos prints](./frontend-validacao-manual.md) complementam esta seção. As imagens ficam em [evidencias/manuais/](./evidencias/manuais/).

## 3. Reteste automatizado de referência

| Verificação | Resultado registrado no commit 275e833 |
|---|---|
| [Build](evidencias/automaticas/build.txt) | Concluído com sucesso. |
| [Lint](evidencias/automaticas/lint.txt) | Dois erros nos componentes de busca. |
| [Testes automatizados](evidencias/automaticas/testes.txt) | Oito testes passaram. Duas suítes não iniciaram por tentarem ler `import.meta.env` fora do Vite. |
| [Interface no Chromium](evidencias/automaticas/navegador.txt) | Dez telas abertas em três larguras. Os cenários registrados de carregamento, vazio, erro, recuperação e formulário passaram com respostas de API controladas. |
| Foco na confirmação de exclusão | Escape fechou o diálogo, mas o foco inicial permaneceu fora dele. |

Evidências visuais: [detalhe a 360 px](evidencias/automaticas/detalhe-360.png) e [Home com erro de API simulado](evidencias/automaticas/home-503.png).

## 4. Limitações e continuidade

- **Cadastro:** reproduzir a falha com dados sintéticos, identificar a causa e retestar. O critério de aprovação é salvar um termo, recarregar a lista e abrir o mesmo registro em outro aparelho.
- **Acessibilidade:** o teste visual no celular não cobre leitor de tela, navegação manual por teclado nem zoom de 200% no PC. Esses itens não têm resultado manual registrado. O foco inicial do diálogo de exclusão permanece como achado do reteste automatizado.
- **Login e busca:** não há resultado manual registrado para e-mail válido com senha incorreta nem para o fluxo completo de buscar um termo existente no celular e abrir seu detalhe.
- **Limites da emulação:** as respostas controladas permitiram verificar os estados da interface. Elas não comprovam persistência no PostgreSQL nem execução no Safari de um iPhone.
- **Rastreabilidade:** o commit identificado acima pertence à rodada automatizada. Não foi confirmada a equivalência entre essa versão e a usada na rodada manual.
