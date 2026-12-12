# Conexão com o banco de produção — JurisFácil

> **Projeto atual: `JurisFacil` (ref. `buugowflhmrhwfjgakuz`), região São Paulo (`sa-east-1`), PostgreSQL 17.**
> Criado em 03/12/2026, limpo, com o `schema.sql` e o `seed.sql` corrigidos e com a Data API bloqueada
> (`bancoDados/supabase/001_bloquear_data_api.sql`). Não tem administradores: o backend cria o primeiro
> a partir de `ADMIN_EMAIL`/`ADMIN_PASSWORD`.
>
> O projeto antigo (usuário `postgres.vuuoouzebhdcknidaynj`, descrito abaixo) recebeu os administradores
> com a senha pública `senha123` e não deve mais ser usado: pause ou apague esse projeto.

## Onde está no ar

- API: `https://jurisfacil-api.onrender.com` (Render, serviço `jurisfacil-api`, plano grátis, Virginia, publica a branch `main`).
- Site: `https://jurisfascil.vercel.app` (Vercel, projeto `jurisfascil2`, variável `VITE_API_URL` apontando para a API).
- Atenção: o host `aws-0-sa-east-1` recusa este projeto ("tenant/user not found"); o correto é `aws-1-sa-east-1`.

## Variáveis do backend para o projeto atual

Pegue o host e a porta em **Supabase → projeto JurisFacil → botão "Connect" → Session pooler**
(compatível com IPv4; a conexão direta só funciona por IPv6). A senha do banco é definida em
**Project Settings → Database → Reset database password** e nunca deve ir para o repositório.

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://aws-1-sa-east-1.pooler.supabase.com:5432/postgres?sslmode=require
SPRING_DATASOURCE_USERNAME=postgres.buugowflhmrhwfjgakuz
SPRING_DATASOURCE_PASSWORD=<senha do banco>
JWT_SECRET=<openssl rand -base64 48>
ADMIN_EMAIL=<e-mail do primeiro administrador>
ADMIN_PASSWORD=<12 a 72 caracteres>
CORS_ALLOWED_ORIGINS=https://jurisfascil.vercel.app
SUPABASE_URL=https://buugowflhmrhwfjgakuz.supabase.co
SUPABASE_SERVICE_ROLE_KEY=<Supabase → Project Settings → API Keys → service_role>
```

As imagens enviadas pelo painel ficam no bucket público `jurisfacil-imagens` (só leitura para o público).
Instalação nova no Supabase: rode `schema.sql`, `seed.sql`, `supabase/001_bloquear_data_api.sql` e
`supabase/002_imagens.sql`. Bancos existentes: `migracoes/002_termo_ativo.sql`, `003_imagens_e_areas.sql` e `004_usuarios.sql`.

**Ordem de publicação:** rode a migração no Supabase **antes** de mesclar na `main`. O Render publica a `main`
sozinho e o health check (`/areas`) não detecta coluna faltando; sem a 004, login e painel param.
A 004 marca como master o administrador de menor id: confira antes com
`SELECT id, email FROM administrador ORDER BY id LIMIT 1;`.

Não defina `JPA_DDL_AUTO`: o schema é mantido pelos scripts de `bancoDados/`.

---

## Histórico: projeto antigo


## 1. Plataforma

O banco de dados de produção do JurisFácil está hospedado no **Supabase**, utilizando PostgreSQL 17.

A conexão com o banco é realizada por meio do Session Pooler, com comunicação criptografada via SSL.

## 2. Parâmetros de conexão

| Parâmetro | Valor |
|---|---|
| Host | `aws-0-us-east-2.pooler.supabase.com` |
| Porta | `5432` |
| Banco de dados | `postgres` |
| Usuário | `postgres.vuuoouzebhdcknidaynj` |
| SSL | `require` |

## 3. Configuração no Spring Boot

As seguintes variáveis podem ser utilizadas na configuração da aplicação:

```env
DB_HOST=aws-0-us-east-2.pooler.supabase.com
DB_PORT=5432
DB_NAME=postgres
DB_USERNAME=postgres.vuuoouzebhdcknidaynj
DB_PASSWORD=
DB_SSL_MODE=require
```

A senha deve ser fornecida individualmente por cada responsável, utilizando um canal seguro.

### URL JDBC

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}?sslmode=require
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

**Observação:** as variáveis devem ser compatibilizadas com a configuração efetivamente utilizada pelo projeto Spring Boot.

## 4. Backup e restauração

Foi realizado um backup do banco PostgreSQL local utilizando o formato customizado do PostgreSQL (`pg_dump -Fc`).

O arquivo foi restaurado no banco de produção do Supabase.

A integridade da migração foi verificada por meio da conferência das tabelas e da quantidade de registros.

### Resultado da migração

| Tabela | Registros |
|---|---:|
| administrador | 10 |
| area_direito | 10 |
| categoria | 10 |
| exemplo | 10 |
| termo | 10 |
| termos | 0 |

## 5. Segurança

- A senha do banco de dados não deve ser armazenada neste documento.
- Credenciais devem ser mantidas em variáveis de ambiente.
- Arquivos `.env` não devem ser enviados ao GitHub.
- A conexão com o banco de produção deve utilizar SSL.

## 6. Responsabilidade

A configuração do banco PostgreSQL de produção, a realização do backup, a restauração e a validação dos dados foram realizadas pela equipe responsável pelo Backend 1.
