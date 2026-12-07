# Situação final dos requisitos funcionais — JurisFácil

**Versão:** documentação de encerramento  
**Data de referência:** 04/12/2026  
**Repositório:** https://github.com/Italo1001/pi-II-2026-2-equipe-7

## Critério de classificação

- **Implementado:** funcionalidade disponível na versão entregue e validada por teste ou demonstração registrada.
- **Parcial:** existe implementação ou evidência de desenvolvimento, mas há lacunas funcionais, de integração, teste, autorização ou documentação.
- **Não implementado:** funcionalidade não está disponível na versão entregue.

## Quadro de situação

> **Nota de auditoria:** a consulta pública ao repositório confirma os identificadores e descrições RF01–RF14, a arquitetura e a existência de tarefas de implementação/correção. Ela não fornece, por si só, evidência de execução de todos os cenários nem o registro de aceite individual de cada RF. Por isso, os estados abaixo são uma avaliação documental conservadora e devem ser confrontados com a versão implantada e com os testes da equipe antes de serem apresentados como aceite definitivo.

| RF | Descrição | Situação documental | Motivo / evidência a conferir |
|---|---|---|---|
| RF01 | Pesquisa de termos jurídicos | Parcial | A pesquisa é uma funcionalidade central documentada no README e no manual. Confirmar busca por texto, retorno de resultados e cenários de teste na versão final. |
| RF02 | Apresentação do significado simplificado | Parcial | O detalhe do termo e seu significado simplificado constam do escopo e do manual. Confirmar renderização dos campos e conteúdo real cadastrado. |
| RF03 | Apresentação de exemplos | Parcial | O manual prevê exemplos quando cadastrados. Confirmar persistência, retorno pela API e exibição para termos com e sem exemplos. |
| RF04 | Organização por categorias | Parcial | Categorias fazem parte das funcionalidades públicas e administrativas. Confirmar associação termo-categoria e consistência dos dados. |
| RF05 | Visualização dos termos cadastrados | Parcial | A listagem/consulta está descrita no README e no manual. Confirmar paginação, estados vazios e carregamento na interface entregue. |
| RF06 | Login do administrador | Parcial | A documentação técnica registra Spring Security e JWT. Confirmar login válido/inválido, emissão/expiração do token e fluxo de logout, se aplicável. |
| RF07 | Cadastro de novos termos | Parcial | O manual descreve cadastro administrativo. A issue #208 (“Implementar requisitos importantes pendentes”) permaneceu em Backlog na consulta realizada; validar se esse RF foi incluído entre as pendências. |
| RF08 | Edição de termos | Parcial | O manual descreve edição administrativa. Confirmar atualização persistida, validações e bloqueio para usuário não autenticado. |
| RF09 | Exclusão de termos | Parcial | O manual descreve exclusão administrativa. Confirmar regra de exclusão, integridade referencial e confirmação na interface. |
| RF10 | Gerenciamento de categorias | Parcial | O escopo prevê criação/gerenciamento de categorias. Confirmar operações disponíveis e proteção por autorização. |
| RF11 | Aviso de termo não cadastrado | Parcial | O manual descreve mensagem quando a pesquisa não encontra resultado. Confirmar comportamento para consulta sem correspondência e erro de API. |
| RF12 | Filtragem por categoria | Parcial | O manual descreve filtro por categoria. Confirmar combinação com pesquisa, seleção/limpeza do filtro e resultados vazios. |
| RF13 | Página sobre o projeto | Parcial | O README lista a página “Sobre o projeto”. Confirmar sua presença e conteúdo na versão implantada. |
| RF14 | Controle de acesso administrativo | Parcial | A documentação registra autenticação/autorização no backend e consulta pública sem login. Confirmar autorização por endpoint, tentativa sem token e tentativa com perfil inadequado. |

## Pendências para fechar a classificação

1. Executar os cenários de aceite dos RF01–RF14 na versão final publicada.
2. Registrar evidência por RF: captura de tela, resposta da API, teste automatizado ou roteiro de demonstração.
3. Conferir as issues de implementação e correção do Sprint 6, especialmente #208, #209, #217–#224.
4. Substituir “Parcial” pelo estado real após a validação conjunta com QA e cliente.
5. Registrar a data, versão/commit e responsável pela validação.

## Evidências consultadas

- README principal do repositório: lista RF01–RF14 e funcionalidades.
- `docs/manual-do-usuario.md`: descreve os fluxos públicos e administrativos.
- `docs/transferencia-conhecimento.md`: registra arquitetura, execução e segurança.
- Issue #208: https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/208
- Issue #221: https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/221
- Issue #224: https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/224
