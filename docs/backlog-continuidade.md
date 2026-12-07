# Backlog de continuidade — JurisFácil

**Objetivo:** orientar a equipe que assumirá a manutenção após a entrega acadêmica.  
**Priorização:** risco para operação e segurança, impacto no usuário e dependências técnicas.

> Os itens abaixo são recomendações de continuidade derivadas das lacunas documentais e das issues abertas/em andamento observadas no repositório. Não representam novas solicitações formalmente aprovadas pelo cliente. A prioridade deve ser confirmada com o responsável da FPJ.

## Backlog priorizado

| Prioridade | Item | Justificativa | Critério de conclusão sugerido |
|---|---|---|---|
| P0 — Crítica | Validar e corrigir autorização de todas as rotas administrativas | A área administrativa manipula o conteúdo do dicionário. A proteção não pode depender apenas de esconder telas no frontend. | Testes automatizados comprovam que chamadas sem token ou sem permissão são recusadas e chamadas autorizadas funcionam. |
| P0 — Crítica | Revisar segredos e configurações do ambiente de produção | JWT, banco e CORS precisam estar configurados sem credenciais de desenvolvimento. | Segredos fora do Git; variáveis documentadas; rotação de chave possível; configuração de produção revisada. |
| P0 — Crítica | Validar backup e restauração do PostgreSQL | A perda do banco compromete o conteúdo jurídico cadastrado. | Backup gerado, restaurado em ambiente isolado e procedimento documentado com data e responsável. |
| P1 — Alta | Fechar os requisitos funcionais classificados como parciais | A classificação final precisa ser confirmada com testes e demonstração de cada RF. | Matriz atualizada com evidência, commit, teste e responsável para RF01–RF14. |
| P1 — Alta | Resolver e reavaliar a issue #208 — requisitos importantes pendentes | A issue aparece no quadro como Backlog na consulta realizada. | Requisitos pendentes identificados, priorizados com o cliente e implementados ou formalmente adiados. |
| P1 — Alta | Concluir validação integrada das telas, rotas e perfis | A issue #224 foi fechada, mas o histórico registra link para `docs/kt/telas.md`; conferir o conteúdo final e sua atualização. | Cada tela aponta para rota/API, perfil autorizado e RF correspondente. |
| P1 — Alta | Executar testes ponta a ponta dos fluxos principais | Reduz risco de regressão entre frontend, API e banco. | Testes cobrem consulta, filtro, detalhes, login e operações administrativas. |
| P2 — Média | Melhorar acessibilidade e responsividade | A issue #223 trata responsividade e acessibilidade. | Verificações em larguras móveis/desktop, navegação por teclado, contraste e rótulos acessíveis. |
| P2 — Média | Consolidar documentação de API/Swagger | Facilita integração e manutenção por novos desenvolvedores. | Endpoints, parâmetros, respostas, erros e requisitos de autenticação documentados e coerentes com a implementação. |
| P2 — Média | Revisar dados de demonstração e qualidade do conteúdo | Exemplos e significados precisam ser claros, consistentes e revisados por responsável indicado pelo cliente. | Conteúdo validado, sem duplicatas e com categoria correta. |
| P3 — Baixa | Evoluir busca e filtros conforme uso real | Melhorias devem ser guiadas por feedback e métricas, não por suposição. | Requisitos refinados e aceitos pelo cliente antes do desenvolvimento. |

## Issues do GitHub relacionadas

- [#208 — Implementar requisitos importantes pendentes](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/208)
- [#209 — Corrigir defeitos indicados pelo QA](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/209)
- [#213 — Validar execução do sistema a partir de um clone novo](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/213)
- [#214 — Medir requisitos não funcionais](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/214)
- [#223 — Responsividade e acessibilidade](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/223)
- [#224 — Documentar telas, rotas, perfil e requisitos](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/224)

## Processo recomendado para a equipe mantenedora

1. Confirmar com a FPJ quem será o responsável funcional pelo sistema.
2. Revalidar prioridades e escopo antes de iniciar novos desenvolvimentos.
3. Criar uma issue para cada alteração, com critério de aceite e RF/RNF relacionado.
4. Desenvolver em branch própria e integrar por pull request revisado.
5. Atualizar matriz, README, KT e testes na mesma entrega.
6. Não alterar regras de negócio ou conteúdo jurídico sem validação do responsável designado.
