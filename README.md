# JurisFácil

**Dicionário jurídico desenvolvido no Projeto Integrador II da UFC, em parceria com a Faculdade Primeiro de Janeiro (FPJ).**
### **O Direito explicado de forma simples.**





## Sobre o Projeto


O **JurisFácil** é um sistema web desenvolvido com o objetivo de **facilitar a compreensão de termos e expressões jurídicas**.

A plataforma foi pensada para pessoas que não possuem conhecimento técnico na área do Direito e desejam compreender rapidamente o significado de palavras e conceitos jurídicos.

## Documentação rápida

- [Manual do usuário](./docs/manual-do-usuario.md)
- [Transferência de conhecimento (KT)](./docs/transferencia-conhecimento.md)
- [Conexão com o ambiente de produção](./docs/conexao-producao.md)
- [Backup e restauração](./docs/backup-e-restauracao.md)


##  Funcionalidades
( até o momento vamos trabalhar em cima desses topicos, já que foram solicitados pela FPJ)
###  Para o usuário

| Funcionalidade                  | Descrição                                             |
| ------------------------------- | ----------------------------------------------------- |
|  **Pesquisa**                 | Permite pesquisar termos jurídicos                    |
|  **Significado simplificado** | Exibe explicações em linguagem acessível              |
|  **Exemplos**                 | Apresenta exemplos de utilização dos termos           |
|  **Categorias**              | Organiza os termos por categorias                     |
|  **Filtros**                  | Permite filtrar termos por categoria                  |
|  **Lista de termos**          | Permite visualizar os termos cadastrados              |
|  **Termo não encontrado**      | Informa quando o termo pesquisado não está cadastrado |
|  **Sobre o projeto**          | Disponibiliza informações sobre o JurisFácil          |

###  Para administradores

| Funcionalidade               | Descrição                                |
| ---------------------------- | ---------------------------------------- |
|  **Login**                 | Acesso autenticado à área administrativa |
|  **Cadastrar termos**       | Adiciona novos termos jurídicos          |
|  **Editar termos**         | Atualiza informações existentes          |
|  **Excluir termos**       | Remove termos cadastrados                |
|  **Gerenciar categorias** | Cria e gerencia categorias               |
|  **Controle de acesso**    | Protege a área administrativa            |


##  Requisitos Funcionais
(isso não está escrito em pedra)
| Código | Requisito                                |
| ------ | ---------------------------------------- |
| RF01   | Pesquisa de termos jurídicos             |
| RF02   | Apresentação do significado simplificado |
| RF03   | Apresentação de exemplos                 |
| RF04   | Organização por categorias               |
| RF05   | Visualização dos termos cadastrados      |
| RF06   | Login do administrador                   |
| RF07   | Cadastro de novos termos                 |
| RF08   | Edição de termos                         |
| RF09   | Exclusão de termos                       |
| RF10   | Gerenciamento de categorias              |
| RF11   | Aviso de termo não cadastrado            |
| RF12   | Filtragem por categoria                  |
| RF13   | Página sobre o projeto                   |
| RF14   | Controle de acesso administrativo        |




##  Requisitos Não Funcionais
| Código | Requisito                       |
| ------ | ------------------------------- |
| RNF01 | Interface simples e intuitiva    |
| RNF02 | Sistema responsivo               |
| RNF03 | Tempo de resposta adequado       |
| RNF04 | Senhas armazenadas com segurança |
| RNF05 | Integridade dos dados            |
| RNF06 | Código organizado e documentado  |
| RNF07 | Compatibilidade com navegadores  |
| RNF08 | Permitir futuras expansões       |
| RNF09 | Linguagem clara e acessível      |
| RNF10 | Armazenamento em banco de dados  |

## Tecnologias utilizadas

| Tecnologia | Uso no projeto |
| --- | --- |
| Java 21 | Linguagem do backend |
| Spring Boot 4.1.1 | Desenvolvimento da API |
| Spring Security | Proteção das funcionalidades administrativas |
| JWT | Autenticação |
| Spring Data JPA / Hibernate | Persistência dos dados |
| PostgreSQL 17 | Banco de dados |
| Maven | Gerenciamento de dependências |
| React 19 | Frontend |
| React Router | Navegação |
| Vite 8 | Ambiente de desenvolvimento |
| Tailwind CSS 4 | Estilização |
| Docker e Docker Compose | Execução dos serviços |
| Nginx | Servidor do frontend e encaminhamento da API |
| Git e GitHub | Controle de versões |


## Estrutura de diretórios

```text
pi-II-2026-2-equipe-7/
├── JurisFacil/
│   ├── backend/
│   ├── frontend/
│   ├── docker-compose.yml
│   └── .env.example
├── docs/
│   ├── manual-do-usuario.md
│   ├── transferencia-conhecimento.md
│   ├── conexao-producao.md
│   └── backup-e-restauracao.md
└── README.md
```

## Como executar com Docker

### Pré-requisitos

- Git instalado.
- Docker Desktop instalado e em execução.
- Java 21 e Maven instalados.

### Clonar o projeto

```bash
git clone https://github.com/Italo1001/pi-II-2026-2-equipe-7.git
cd pi-II-2026-2-equipe-7
```

### Compilar o backend

```bash
cd JurisFacil/backend
mvn clean package -DskipTests
cd ..
```

### Configurar o ambiente

Copie `JurisFacil/.env.example` para `JurisFacil/.env` e preencha pelo menos:

```env
POSTGRES_PASSWORD=uma_senha_forte_para_o_banco_local
JWT_SECRET=gere_com_openssl_rand_base64_48
ADMIN_EMAIL=voce@exemplo.com
ADMIN_PASSWORD=uma_senha_com_12_ou_mais_caracteres
```

O backend cria o primeiro administrador com `ADMIN_EMAIL`/`ADMIN_PASSWORD` ao iniciar (o `seed.sql` não cria nenhum). Nunca envie o `.env` ao GitHub.

### Atualizando uma instalação antiga

Se você já tinha subido o projeto antes desta versão:

- O volume `postgres_data` foi criado com a senha `postgres`, e o Postgres ignora `POSTGRES_PASSWORD` quando o volume já existe. Use `POSTGRES_PASSWORD=postgres` no `.env` ou recrie o volume com `docker compose down -v` (apaga os dados locais).
- Rode `JurisFacil/bancoDados/migracoes/001_seguranca_e_integridade.sql` no banco antigo (local e produção). Ele remove as contas de administrador que ainda usam a senha pública do seed antigo; crie um administrador novo com `ADMIN_EMAIL`/`ADMIN_PASSWORD`.

### Iniciar o sistema

```bash
docker compose up --build -d
```

Acesse o sistema em:

- Site: [http://localhost](http://localhost)
- Backend: [http://localhost:8080](http://localhost:8080) (somente na própria máquina; o site acessa a API por `/api`)

### Parar o sistema

```bash
docker compose down
```

Esse comando encerra os contêineres sem apagar os dados armazenados no volume do banco.




###  Equipe de Desenvolvimento

| Integrante   | Função   | GitHub    |
| ------------ | -------- | --------- |
| **[Italo]** | [Front-end] | [@italo1001] |
| **[Luiz]** | [Front-end] | [@tmluizo] |
| **[Rykelme]** | [Front-end] | [@Ryck2005] |
| **[Caliel]** | [Back-end] | [@caliel2] |
| **[Pedro]** | [Back-end] | [@PedroMacl] |
| **[Juan]** | [Back-end] | [@0juan1] |
| **[Felipe]** | [Qa/teste] | [@felipeGabriel13] |
| **[Vinicius]** | [Requisitos/Desing] | [@ViniciusAzvd22] |
| **[Larissa]** | [Requisitos/Desing] | [larissardr] |



<p align="center">

###  JurisFácil

**Simplificando o Direito. Aproximando a informação.**

Desenvolvido pela equipe JurisFácil.
(UFC - Universidade Federal do Ceará & FPJ-Faculdade Primeiro de Janeiro)

  <p aling="center">
    <img src="https://blog-static.infra.grancursosonline.com.br/wp-content/uploads/2015/09/03174643/UFC2.png" width="150" align="rigth"> 
    <img src="https://www.anuariodoceara.com.br/wp-content/uploads/2024/05/FPJ-logo-PADRAO-1-300x183.png" width="150">
  </p>

## Backup e restauracao

Consulte [a documentacao de backup e restauracao](docs/backup-e-restauracao.md) para aprender a gerar e testar backups do banco de dados.
