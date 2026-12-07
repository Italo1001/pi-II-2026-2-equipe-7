# Regras de negócio — JurisFácil

## 1. Finalidade

Este documento consolida regras operacionais derivadas do escopo publicado e da documentação técnica. Como o texto oficial completo das regras numeradas não foi recuperado durante a preparação, as regras abaixo são apresentadas como **regras consolidadas para validação**. A equipe deve comparar este conteúdo com a especificação aprovada e preservar os identificadores oficiais existentes.

## 2. Regras consolidadas

| Código provisório | Regra | RF relacionado | Validação necessária |
|---|---|---|---|
| RN01 | Um termo exibido deve possuir conteúdo identificável e informações suficientes para apresentar sua definição ao visitante. | RF01, RF02, RF03, RF05 | Confirmar campos obrigatórios no modelo e validações da API. |
| RN02 | Quando a pesquisa não encontrar correspondência, o sistema deve informar que o termo não foi encontrado, sem apresentar resultado inexistente como válido. | RF01, RF11 | Confirmar mensagem e tratamento de resposta vazia/erro. |
| RN03 | Categorias devem ser utilizadas para organizar os termos e permitir filtragem coerente. | RF04, RF10, RF12 | Confirmar cardinalidade, categoria obrigatória/opcional e comportamento ao excluir categoria. |
| RN04 | A consulta pública de termos não exige autenticação. | RF01–RF05, RF11–RF13 | Confirmar que endpoints públicos não exigem token. |
| RN05 | Operações administrativas devem exigir autenticação e autorização no backend. | RF06–RF10, RF14 | Confirmar Spring Security e testes negativos sem token/permissão. |
| RN06 | Somente usuários com permissão administrativa podem criar ou alterar conteúdo do dicionário. | RF07, RF08, RF10, RF14 | Confirmar papéis/permissões reais implementados. |
| RN07 | A exclusão de um termo não deve deixar referências inválidas ou comprometer a integridade do banco. | RF09 | Confirmar estratégia de exclusão e relacionamentos. |

## 3. Segurança e dados

- Não armazenar senhas em texto puro.
- Não expor JWT, senhas, tokens ou variáveis secretas no repositório.
- Manter a chave JWT em variável de ambiente.
- Não reutilizar credenciais padrão de desenvolvimento em produção.
- Restringir operações administrativas no backend; a proteção visual do frontend não substitui autorização da API.
- Realizar backup periódico do PostgreSQL e testar a restauração.

## 4. Aprovação

As regras RN01–RN07 acima são uma consolidação documental provisória. Antes de serem consideradas normativas, devem ser confrontadas com a especificação oficial do projeto e aprovadas pelo responsável do cliente/equipe.
