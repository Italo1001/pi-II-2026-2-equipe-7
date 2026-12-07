# Escopo entregue — JurisFácil

## 1. Objetivo

O JurisFácil é um dicionário jurídico web que busca tornar termos e expressões do Direito mais compreensíveis para pessoas sem formação jurídica, apresentando explicações em linguagem acessível.

## 2. Escopo funcional definido

| RF | Funcionalidade |
|---|---|
| RF01 | Pesquisa de termos jurídicos |
| RF02 | Apresentação do significado simplificado |
| RF03 | Apresentação de exemplos |
| RF04 | Organização por categorias |
| RF05 | Visualização dos termos cadastrados |
| RF06 | Login do administrador |
| RF07 | Cadastro de novos termos |
| RF08 | Edição de termos |
| RF09 | Exclusão de termos |
| RF10 | Gerenciamento de categorias |
| RF11 | Aviso de termo não cadastrado |
| RF12 | Filtragem por categoria |
| RF13 | Página sobre o projeto |
| RF14 | Controle de acesso administrativo |

## 3. Delimitação dos usuários

- **Visitante:** consulta termos e utiliza os recursos públicos de navegação.
- **Administrador autenticado e autorizado:** mantém termos e categorias por meio da área administrativa.

## 4. Componentes técnicos entregues/documentados

- Frontend em React 19, React Router, Vite 8 e Tailwind CSS 4.
- Backend em Java 21 e Spring Boot 4.1.1.
- Persistência com Spring Data JPA/Hibernate e PostgreSQL 17.
- Autenticação/autorização com Spring Security e JWT.
- Execução integrada com Docker Compose e Nginx.

## 5. Fora do escopo confirmado

Não considerar como funcionalidade entregue sem requisito e aceite formal:

- aconselhamento jurídico ou interpretação individualizada de casos;
- substituição de consulta a advogado ou profissional habilitado;
- integração com sistemas judiciais externos;
- assinatura digital, protocolo processual ou acompanhamento processual;
- aplicativo móvel nativo;
- geração automática de pareceres jurídicos por IA.

## 6. Limite entre escopo previsto e escopo efetivamente validado

A lista RF01–RF14 representa o escopo funcional documentado no README do repositório. A efetiva disponibilidade de cada item na versão de entrega deve ser consultada em `situacao-final-rf.md` e comprovada por teste/demonstração. Não interpretar a presença de um RF no documento como prova automática de implementação ou aceite.

## 7. Critérios de encerramento

O escopo pode ser considerado encerrado após:

1. validar os RFs na versão identificada por tag/commit;
2. registrar os resultados de testes;
3. obter o aceite do cliente ou registrar ressalvas;
4. entregar código e documentação;
5. transferir os procedimentos de execução, backup, restauração e manutenção.
