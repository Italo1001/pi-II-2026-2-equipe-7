# Transferência de conhecimento (KT) — JurisFácil

## 1. Finalidade

Este documento reúne as informações técnicas essenciais para que outro integrante da equipe consiga compreender, executar e dar continuidade ao JurisFácil. Ele deve ser atualizado sempre que houver mudanças relevantes na arquitetura, nas configurações ou no processo de publicação.

## 2. Repositório e organização

Repositório: https://github.com/Italo1001/pi-II-2026-2-equipe-7

A aplicação está na pasta `JurisFacil/`, dividida em `backend/`, `frontend/`, `bancoDados/` e `docker-compose.yml`. Os documentos do projeto ficam em `docs/`, e os scripts de manutenção ficam em `scripts/`.

## 3. Arquitetura

- **Frontend:** React 19 e Vite 8.
- **Backend:** Java 21, Spring Boot 4.1.1 e Maven.
- **Persistência:** PostgreSQL 17 com Spring Data JPA/Hibernate.
- **Autenticação:** Spring Security e JWT para operações administrativas.
- **Execução integrada:** Docker Compose coordena frontend, backend e banco; Nginx serve o frontend e encaminha chamadas `/api/` ao backend.

O acesso público aos termos não exige autenticação. Operações de administração, como cadastro e alteração de termos, exigem autenticação/autorização no backend.

## 4. Pré-requisitos para execução local com Docker

- Git.
- Docker Desktop em execução (ou Docker Engine com Docker Compose).
- Java 21 e Maven para gerar o artefato `.jar` do backend.

O frontend é compilado durante o build da imagem Docker com Node.js 22, portanto não é necessário instalar Node.js localmente para esse fluxo.

## 5. Inicialização

Na raiz do repositório:

```bash
git clone https://github.com/Italo1001/pi-II-2026-2-equipe-7.git
cd pi-II-2026-2-equipe-7/JurisFacil/backend
mvn clean package -DskipTests
cd ..
```

Copie `JurisFacil/.env.example` para `JurisFacil/.env` e preencha pelo menos:

```env
POSTGRES_PASSWORD=uma_senha_forte_para_o_banco_local
JWT_SECRET=gere_com_openssl_rand_base64_48
ADMIN_EMAIL=voce@exemplo.com
ADMIN_PASSWORD=uma_senha_com_12_ou_mais_caracteres
```

O backend cria o primeiro administrador com `ADMIN_EMAIL`/`ADMIN_PASSWORD` ao iniciar (o `seed.sql` não cria nenhum). Nunca envie o `.env` ao GitHub.

Na pasta `JurisFacil/`, execute:

```bash
docker compose up --build -d
docker compose ps
```

A aplicação web fica disponível em `http://localhost`. A API (porta `8080`) e o PostgreSQL (porta `5432`) ficam acessíveis apenas em `127.0.0.1`, não na rede. Para acompanhar o backend: `docker compose logs -f backend`. Para parar os serviços sem apagar o volume do banco: `docker compose down`. Evite `docker compose down -v` se precisar preservar os dados locais.

## 6. Configurações importantes

O Compose exige `JWT_SECRET` e `POSTGRES_PASSWORD` no `.env`. `JWT_EXPIRATION` possui padrão `PT1H`, e `CORS_ALLOWED_ORIGINS` possui valores locais padrão. O backend recusa um `JWT_SECRET` de exemplo. Para bancos já existentes, aplique os scripts de `JurisFacil/bancoDados/migracoes/`.

Não versionar o arquivo `.env`, segredos, tokens ou credenciais.

## 7. Testes e manutenção

Backend, na pasta `JurisFacil/backend`:

```bash
mvn test
```

Frontend, na pasta `JurisFacil/frontend` (após `npm install`):

```bash
npm run lint
npm run build
npm test
```

Antes de publicar alterações, validar os fluxos públicos de consulta e os fluxos administrativos autenticados. Confirmar também que operações administrativas sem token são recusadas.

## 8. Banco de dados e backups

O PostgreSQL utiliza o volume Docker `postgres_data`. Para procedimentos de backup e restauração, seguir [docs/backup-e-restauracao.md](./backup-e-restauracao.md). Não remover o volume ao encerrar o Compose se os dados precisarem ser preservados.

## 9. Publicação e acessos externos

As configurações e observações de conexão com o ambiente publicado estão em [docs/conexao-producao.md](./conexao-producao.md). O acesso administrativo aos provedores de hospedagem e as credenciais de produção devem ser confirmados com os integrantes responsáveis; não devem ser armazenados neste documento.

## 10. Checklist para quem assume a manutenção

- [ ] Obter acesso autorizado ao repositório e às ferramentas de hospedagem.
- [ ] Confirmar quem administra os ambientes de produção e quais permissões estão disponíveis.
- [ ] Conferir variáveis de ambiente sem expor seus valores secretos.
- [ ] Clonar o repositório e executar a aplicação localmente.
- [ ] Executar testes de backend e verificações do frontend.
- [ ] Conferir logs, banco de dados, backup e procedimento de restauração.
- [ ] Atualizar este documento quando houver mudanças na infraestrutura ou no processo de deploy.
