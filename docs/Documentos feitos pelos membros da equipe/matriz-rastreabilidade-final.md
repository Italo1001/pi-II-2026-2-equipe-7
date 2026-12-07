# Matriz de rastreabilidade final — JurisFácil

**Data de referência:** 04/12/2026

> **Importante sobre a estrutura:** a versão original da matriz não foi localizada entre os arquivos acessíveis durante a preparação deste pacote. Para não afirmar que a estrutura original foi preservada sem conferi-la, esta é uma matriz de trabalho com os campos de rastreabilidade identificados nas issues do projeto: RF, tela, rota/API, regra de negócio, perfil e issue. Ao integrar no repositório, transpor os dados para a mesma ordem, nomenclatura e formatação do arquivo original, sem eliminar colunas existentes.

## Matriz

| RF | Requisito funcional | Tela / componente | Rota / API | Regra de negócio | Perfil autorizado | Issue / evidência | Situação documental |
|---|---|---|---|---|---|---|---|
| RF01 | Pesquisa de termos jurídicos | Tela pública de pesquisa | A confirmar em `docs/kt/telas.md` e Swagger | RN01, RN02 (proposta de vínculo; confirmar texto oficial) | Visitante | README; manual do usuário | Parcial — validar fluxo |
| RF02 | Apresentação do significado simplificado | Detalhe do termo | A confirmar | RN01, RN02 (confirmar) | Visitante | README; manual do usuário | Parcial — validar retorno |
| RF03 | Apresentação de exemplos | Detalhe do termo | A confirmar | RN01 (confirmar) | Visitante | README; manual do usuário | Parcial — validar presença de exemplos |
| RF04 | Organização por categorias | Listagem/categorias | A confirmar | RN03 (confirmar) | Visitante | README; manual do usuário | Parcial — validar associação |
| RF05 | Visualização dos termos cadastrados | Listagem pública | A confirmar | RN01, RN03 (confirmar) | Visitante | README; manual do usuário | Parcial — validar listagem |
| RF06 | Login do administrador | Tela de login | A confirmar | RN04, RN05 (confirmar) | Administrador | KT; issue #207 | Parcial — validar autenticação |
| RF07 | Cadastro de novos termos | Formulário administrativo | A confirmar | RN01, RN06 (confirmar) | Administrador autorizado | Issue #208; manual | Parcial — issue de requisitos pendentes |
| RF08 | Edição de termos | Formulário administrativo | A confirmar | RN01, RN06 (confirmar) | Administrador autorizado | Manual; issue #208 | Parcial — validar persistência |
| RF09 | Exclusão de termos | Área administrativa | A confirmar | RN07 (confirmar) | Administrador autorizado | Manual; issue #208 | Parcial — validar integridade |
| RF10 | Gerenciamento de categorias | Área administrativa de categorias | A confirmar | RN03, RN06 (confirmar) | Administrador autorizado | README; manual | Parcial — validar operações |
| RF11 | Aviso de termo não cadastrado | Pesquisa/estado vazio | A confirmar | RN02 (confirmar) | Visitante | Manual do usuário | Parcial — validar mensagem |
| RF12 | Filtragem por categoria | Listagem pública/filtros | A confirmar | RN03 (confirmar) | Visitante | Manual do usuário | Parcial — validar filtro |
| RF13 | Página sobre o projeto | Página “Sobre” | A confirmar | Não identificada | Visitante | README do repositório | Parcial — validar página |
| RF14 | Controle de acesso administrativo | Login, rotas protegidas e componentes administrativos | A confirmar | RN04, RN05 (confirmar) | Administrador autenticado/autorizado | KT; issues #207, #220, #224 | Parcial — validar autorização no backend |

## Regras de preenchimento e fechamento

- Substituir cada “A confirmar” pela rota HTTP real, método, tela e identificador da regra de negócio existente.
- Os códigos RN acima são referências provisórias para organização; não devem ser tratados como códigos oficiais sem confronto com o documento original de regras de negócio.
- Para cada linha, anexar evidência de teste, captura de tela ou execução de API e apontar o commit/PR correspondente.
- Manter rastreabilidade bidirecional: uma alteração em RF deve permitir localizar telas, endpoints, regras, testes e issues afetados.
- A situação documental deve ser substituída pelo resultado validado na versão entregue.

## Fontes do projeto

- [README do repositório](https://github.com/Italo1001/pi-II-2026-2-equipe-7)
- [KT — transferência de conhecimento](https://github.com/Italo1001/pi-II-2026-2-equipe-7/blob/master/docs/transferencia-conhecimento.md)
- [Issue #224 — telas, rotas, perfil e requisitos](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/224)
- [Issue #208 — requisitos importantes pendentes](https://github.com/Italo1001/pi-II-2026-2-equipe-7/issues/208)
