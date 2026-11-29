# Dicionário de Dados — JurisFácil

## 1. Objetivo

Este documento apresenta o dicionário de dados do sistema JurisFácil, descrevendo a estrutura do banco de dados, suas tabelas, atributos, tipos de dados, restrições e relacionamentos.

O banco de dados utiliza PostgreSQL e possui cinco tabelas principais: `area_direito`, `categoria`, `termo`, `exemplo` e `administrador`.

## 2. Tabela: area_direito

Armazena as áreas do Direito utilizadas para classificar os termos jurídicos do sistema.

| Campo | Tipo de dado | Obrigatório | Restrição | Descrição |
|---|---|---|---|---|
| id | SERIAL | Sim | PK | Identificador único da área do Direito. |
| nome | VARCHAR(100) | Sim | NOT NULL | Nome da área do Direito. |

## 3. Tabela: categoria

Armazena as categorias utilizadas para organizar e classificar os termos jurídicos.

| Campo | Tipo de dado | Obrigatório | Restrição | Descrição |
|---|---|---|---|---|
| id | SERIAL | Sim | PK | Identificador único da categoria. |
| nome | VARCHAR(100) | Sim | NOT NULL | Nome da categoria. |

## 4. Tabela: termo

Armazena os termos jurídicos disponibilizados para consulta pelos usuários do sistema, incluindo suas definições técnicas e explicações simplificadas.

| Campo | Tipo de dado | Obrigatório | Restrição | Descrição |
|---|---|---|---|---|
| id | SERIAL | Sim | PK | Identificador único do termo jurídico. |
| nome | VARCHAR(150) | Sim | NOT NULL | Nome do termo jurídico. |
| definicao_tecnica | TEXT | Sim | NOT NULL | Definição técnica e jurídica do termo. |
| explicacaoclara | TEXT | Sim | NOT NULL | Explicação simplificada para facilitar a compreensão do usuário. |
| area_direito_id | INTEGER | Sim | FK | Referência à área do Direito relacionada ao termo. |
| categoria_id | INTEGER | Sim | FK | Referência à categoria à qual o termo pertence. |
| fonte | VARCHAR(255) | Não | — | Fonte jurídica utilizada como referência para a definição. |

**Relacionamentos:**
- `area_direito_id` referencia o campo `id` da tabela `area_direito`.
- `categoria_id` referencia o campo `id` da tabela `categoria`.

## 5. Tabela: exemplo

Armazena exemplos associados aos termos jurídicos, auxiliando na compreensão prática dos conceitos apresentados.

| Campo | Tipo de dado | Obrigatório | Restrição | Descrição |
|---|---|---|---|---|
| id | SERIAL | Sim | PK | Identificador único do exemplo. |
| texto | TEXT | Sim | NOT NULL | Texto contendo o exemplo relacionado ao termo. |
| termo_id | INTEGER | Sim | FK | Referência ao termo jurídico ao qual o exemplo está associado. |

**Relacionamento:**
- `termo_id` referencia o campo `id` da tabela `termo`.

## 6. Tabela: administrador

Armazena os dados de acesso dos administradores responsáveis pelo gerenciamento do sistema.

| Campo | Tipo de dado | Obrigatório | Restrição | Descrição |
|---|---|---|---|---|
| id | SERIAL | Sim | PK | Identificador único do administrador. |
| nome | VARCHAR(100) | Sim | NOT NULL | Nome do administrador. |
| email | VARCHAR(255) | Sim | NOT NULL, UNIQUE | Endereço de e-mail utilizado para identificação e acesso. |
| senha | VARCHAR(255) | Sim | NOT NULL | Armazena a senha do administrador em formato protegido por hash. |

## 7. Resumo dos Relacionamentos

O banco de dados possui os seguintes relacionamentos:

| Tabela de origem | Campo FK | Tabela de destino | Campo referenciado |
|---|---|---|---|
| termo | area_direito_id | area_direito | id |
| termo | categoria_id | categoria | id |
| exemplo | termo_id | termo | id |

### Cardinalidades

- Uma área do Direito pode estar associada a vários termos.
- Uma categoria pode estar associada a vários termos.
- Um termo pode possuir vários exemplos.
- Cada termo está associado a uma área do Direito e a uma categoria.
- Cada exemplo está associado a um único termo.

## 8. Restrições e Regras do Banco

O banco de dados possui as seguintes regras estruturais:

- Todas as tabelas possuem uma chave primária (`PRIMARY KEY`) chamada `id`.
- Os identificadores são gerados automaticamente por meio do tipo `SERIAL`.
- Os campos obrigatórios utilizam a restrição `NOT NULL`.
- O e-mail do administrador possui restrição `UNIQUE`, impedindo cadastros duplicados.
- As chaves estrangeiras garantem a integridade referencial entre as tabelas.
- Os campos `fonte` e `email` possuem características diferentes: `fonte` é opcional, enquanto `email` é obrigatório.

## 9. Considerações Finais

O dicionário de dados documenta a estrutura do banco PostgreSQL do JurisFácil, facilitando a compreensão, manutenção e evolução do sistema.

Sua utilização auxilia os desenvolvedores na identificação dos atributos, tipos de dados, restrições e relacionamentos existentes, contribuindo para a organização e continuidade do projeto.
