# KT — Instalação, Infraestrutura e Implantação

## 1. Objetivo

Este documento descreve os procedimentos de instalação, configuração, execução, implantação e manutenção da infraestrutura do projeto JurisFácil.

## 2. Tecnologias utilizadas

- Java 21 e Spring Boot no backend.
- Maven para gerenciamento e compilação do backend.
- React e Vite no frontend.
- Node.js para compilação do frontend.
- PostgreSQL 17 como banco de dados.
- Docker e Docker Compose para execução dos serviços.
- Nginx para servir o frontend e encaminhar requisições à API.
- GitHub Actions para integração contínua.

## 3. Instalação do zero

### 3.1. Pré-requisitos

Instalar:

- Git.
- Docker Desktop.
- Docker Compose (disponível no Docker Desktop).

Para desenvolvimento fora do Docker, também são necessários Java 21, Maven e Node.js.

### 3.2. Clonar o projeto

```bash
git clone https://github.com/Italo1001/pi-II-2026-2-equipe-7.git
cd pi-II-2026-2-equipe-7
```

Entrar na pasta do projeto:

```bash
cd JurisFacil
```

### 3.3. Configurar as variáveis de ambiente

Criar o arquivo `.env` a partir do modelo:

```bash
copy .env.example .env
```

No Linux ou macOS:

```bash
cp .env.example .env
```

Editar o arquivo `.env` e configurar uma chave JWT segura, com pelo menos 32 bytes.

Não compartilhar o arquivo `.env` nem enviar chaves reais ao GitHub.

### 3.4. Iniciar a aplicação

Com o Docker Desktop aberto, executar:

```bash
docker compose up --build -d
```

Verificar os serviços:

```bash
docker compose ps
```

Acessos locais:

- Frontend: http://localhost
- Backend: http://localhost:8080
- PostgreSQL: localhost:5432

Para interromper os serviços:

```bash
docker compose down
```

Para interromper e também apagar os dados persistidos do banco:

```bash
docker compose down -v
```

**Atenção:** o segundo comando apaga o volume do PostgreSQL e os dados armazenados nele.

## 4. Variáveis de ambiente

| Variável | Finalidade | Valor padrão ou comportamento |
|---|---|---|
| `POSTGRES_DB` | Nome do banco | `JurisFacil` no modelo |
| `POSTGRES_USER` | Usuário do PostgreSQL | `postgres` no modelo |
| `POSTGRES_PASSWORD` | Senha do PostgreSQL | `postgres` no modelo |
| `POSTGRES_PORT` | Porta publicada do PostgreSQL | `5432` no modelo |
| `BACKEND_PORT` | Porta do backend | `8080` no modelo |
| `FRONTEND_PORT` | Porta do frontend | `80` no modelo |
| `DB_HOST` | Endereço do banco utilizado pelo backend | `localhost` fora do Docker; `database` no Compose |
| `JWT_SECRET` | Chave utilizada para assinar e validar tokens JWT | Obrigatória; mínimo de 32 bytes |
| `JWT_EXPIRATION` | Tempo de validade do token | `PT1H` |
| `CORS_ALLOWED_ORIGINS` | Origens autorizadas a acessar a API | URLs locais definidas no projeto |
| `PORT` | Porta de execução do backend | `8080` |

**Observações importantes sobre a configuração atual:**

- A senha do PostgreSQL vem de `POSTGRES_PASSWORD` no `.env` (obrigatória).
- As portas vêm de `FRONTEND_PORT`, `BACKEND_PORT` e `POSTGRES_PORT`; backend e banco só escutam em `127.0.0.1`.
- O Compose utiliza `JWT_SECRET`, `JWT_EXPIRATION`, `CORS_ALLOWED_ORIGINS` e `ADMIN_EMAIL`/`ADMIN_NOME`/`ADMIN_PASSWORD`.
- O backend recebe essas configurações por meio do `application.properties`.
- Em produção, devem ser utilizadas credenciais fortes e uma chave JWT exclusiva e segura.

## 5. Estrutura de implantação Docker

O projeto possui três serviços:

### Frontend

- Construído com Node.js 22.
- Compilado com `npm run build`.
- Servido pelo Nginx na porta 80.
- Encaminha requisições iniciadas por `/api/` ao backend.

### Backend

- Construído com Maven e Java 21.
- Executado com Java 21 JRE.
- Disponibiliza a API na porta 8080.

### Banco de dados

- Utiliza PostgreSQL 17.
- Armazena os dados no volume persistente `postgres_data`.
- Executa os arquivos SQL da pasta `bancoDados` durante a inicialização de um banco vazio.

## 6. Processo de implantação

### 6.1. Implantação com Docker

1. Obter a versão desejada do repositório.
2. Configurar as variáveis de ambiente.
3. Verificar se o Docker está em execução.
4. Executar:

```bash
docker compose up --build -d
```

5. Conferir os serviços:

```bash
docker compose ps
```

6. Acessar o frontend e verificar se os termos são carregados corretamente.

### 6.2. Implantação em serviços externos

O projeto possui utilização de Vercel para o frontend e Render para o backend.

Os arquivos de configuração dessas plataformas não foram encontrados na estrutura examinada. Portanto, as configurações específicas de publicação, variáveis e comandos de build devem ser conferidas nos respectivos painéis dos serviços antes de cada implantação.

É necessário garantir que:

- O frontend utilize o endereço correto da API.
- O backend esteja com acesso ao banco de dados.
- A origem do frontend esteja autorizada em `CORS_ALLOWED_ORIGINS`.
- A variável `JWT_SECRET` esteja configurada no ambiente do backend.

## 7. Integração contínua (CI)

O projeto possui um workflow em:

`.github/workflows/validar-frontend-2.yml`

O workflow é executado em Pull Requests direcionados à branch `master`.

### Backend

- Utiliza Ubuntu.
- Configura Java 21.
- Executa os testes com:

```bash
bash mvnw --batch-mode test
```

### Frontend

- Utiliza Node.js 24.
- Instala as dependências com:

```bash
npm ci
```

- Executa os testes:

```bash
npm test
```

- Executa a análise estática:

```bash
npm run lint
```

- Verifica a compilação:

```bash
npm run build
```

**Observação:** o workflow atual utiliza um commit específico (`43c3dfaf504051ed90102b2ae1e7d3a66ee6b321`) no checkout do frontend. Esse comportamento deve ser revisado para garantir que a validação corresponda à versão do Pull Request.

### Consultar o resultado da CI

1. Abrir o repositório no GitHub.
2. Acessar a aba **Actions**.
3. Selecionar o workflow executado.
4. Abrir a execução desejada.
5. Consultar os detalhes dos jobs de backend e frontend.
6. Verificar se as etapas foram concluídas com sucesso ou apresentaram falhas.

## 8. Consulta de logs

Para consultar os logs de todos os serviços:

```bash
docker compose logs
```

Para acompanhar os logs em tempo real:

```bash
docker compose logs -f
```

Consultar somente o backend:

```bash
docker compose logs -f backend
```

Consultar somente o frontend:

```bash
docker compose logs -f frontend
```

Consultar somente o banco:

```bash
docker compose logs -f database
```

Para encerrar a visualização em tempo real, pressionar `Ctrl + C`. Isso não encerra os containers.

## 9. Criação e gerenciamento de administradores

Atualmente, o sistema possui apenas o perfil administrativo `ADMIN`.

O `bancoDados/seed.sql` não cria administradores. O primeiro é criado pelo backend ao iniciar, a partir de `ADMIN_EMAIL`, `ADMIN_NOME` e `ADMIN_PASSWORD` (de 12 a 72 caracteres), somente se o e-mail ainda não existir.

O login bloqueia temporariamente (HTTP 429), numa janela de 15 minutos, depois de 5 tentativas para o mesmo e-mail a partir do mesmo IP, 20 tentativas de um mesmo IP ou 50 tentativas para o mesmo e-mail no total. Logins bem-sucedidos não contam. O contador fica na memória do backend e zera quando ele reinicia.

Não existe atualmente uma rota específica de cadastro de administradores na API. A criação de novos administradores exige procedimento controlado diretamente no banco de dados.

As senhas devem ser armazenadas em BCrypt. Nunca inserir ou manter senhas em texto puro.

### Autenticação

A autenticação é realizada pela rota:

`POST /auth/login`

O login utiliza e-mail e senha e retorna um token JWT quando as credenciais são válidas.

As consultas públicas de termos permanecem disponíveis sem autenticação. As operações administrativas exigem autenticação com perfil `ADMIN`.

## 10. Alteração de senhas

O projeto não possui uma rota própria para alteração ou recuperação de senha.

Quando for necessário alterar uma senha administrativa:

1. Identificar o administrador no banco de dados.
2. Gerar um novo hash utilizando o `BCryptPasswordEncoder` do backend.
3. Atualizar o campo `senha` do administrador com o hash gerado.
4. Nunca armazenar a senha em texto puro.
5. Testar o login com a nova credencial.

A alteração deve ser feita por pessoa autorizada e com acesso controlado ao banco.

O projeto possui uma rotina de inicialização que converte senhas antigas em texto puro para BCrypt. Essa rotina não substitui o procedimento seguro de alteração de senha.

**Atenção:** o `seed.sql` contém uma senha padrão de desenvolvimento. Ela não deve ser mantida em ambientes de produção.

## 11. Alteração da chave JWT

A chave JWT é configurada pela variável `JWT_SECRET`.

Requisitos:

- Deve possuir pelo menos 32 bytes.
- Deve ser secreta e exclusiva para cada ambiente.
- Não deve ser armazenada no repositório.
- Deve ser configurada no ambiente de execução do backend.

Para trocar a chave:

1. Gerar uma nova chave segura com pelo menos 32 bytes.
2. Atualizar `JWT_SECRET` no ambiente utilizado.
3. Reiniciar ou recriar o serviço backend.
4. Testar a autenticação e o acesso às rotas protegidas.

A troca da chave invalida os tokens assinados com a chave anterior. Os administradores precisarão realizar login novamente.

## 12. Persistência e cuidados com o banco

O PostgreSQL utiliza o volume Docker `postgres_data` para manter os dados entre reinicializações dos containers.

Os scripts `schema.sql` e `seed.sql` estão na pasta `bancoDados`.

Os arquivos de inicialização do PostgreSQL são executados quando o diretório de dados do banco é criado pela primeira vez. Alterações nesses arquivos não são aplicadas automaticamente a um volume já existente.

Antes de remover volumes ou realizar alterações estruturais no banco, fazer backup dos dados.

## 13. Segurança operacional

- Não publicar o arquivo `.env`.
- Não compartilhar tokens JWT.
- Não utilizar senhas padrão em produção.
- Utilizar uma chave JWT forte.
- Restringir o acesso direto ao banco de dados.
- Manter backups atualizados.
- Conceder acesso administrativo somente a pessoas autorizadas.
- Conferir os logs após implantação e alterações de configuração.

## 14. Referências no projeto

- `JurisFacil/docker-compose.yml`
- `JurisFacil/.env.example`
- `JurisFacil/backend/Dockerfile`
- `JurisFacil/frontend/Dockerfile`
- `JurisFacil/frontend/nginx.conf`
- `JurisFacil/backend/src/main/resources/application.properties`
- `JurisFacil/bancoDados/schema.sql`
- `JurisFacil/bancoDados/seed.sql`
- `.github/workflows/validar-frontend-2.yml`
- `JurisFacil/backend/src/main/java/backend/config/JwtConfig.java`
- `JurisFacil/backend/src/main/java/backend/config/SecurityConfig.java`
- `JurisFacil/backend/src/main/java/backend/service/AuthService.java`
