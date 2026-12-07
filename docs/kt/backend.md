# KT — Backend do JurisFácil

Este documento descreve a arquitetura, a organização interna e os procedimentos de manutenção do backend da branch `master`.

## 1. Visão geral

O backend é uma API REST construída com Java 21 e Spring Boot 4.1.1. Ele é responsável por autenticação administrativa, regras de negócio, acesso aos dados e comunicação HTTP com o frontend.

Tecnologias principais:

- Spring Web MVC para os endpoints REST;
- Spring Data JPA/Hibernate para persistência;
- Spring Validation para validar corpos de requisição;
- Spring Security e OAuth2 Resource Server para JWT;
- BCrypt para hashes de senha;
- PostgreSQL em execução;
- H2 apenas em testes;
- Maven para build e execução dos testes.

O código está em `JurisFacil/backend/`. A classe inicializadora é `backend.BackendApplication`.

## 2. Organização interna

Os caminhos desta seção são relativos a `JurisFacil/backend/src/main/java/backend/`.

| Pacote ou caminho | Responsabilidade |
|---|---|
| `BackendApplication.java` | Inicializa a aplicação Spring Boot. |
| `controller/` | Expõe endpoints REST, recebe parâmetros e delega o processamento aos serviços. |
| `service/` | Implementa regras de negócio e coordena repositórios e entidades. |
| `repository/` | Define interfaces Spring Data JPA para consultar e persistir entidades. |
| `model/` | Mapeia as entidades para tabelas PostgreSQL com JPA. |
| `dto/` | Define registros de entrada e saída de dados da API. |
| `exception/` | Contém exceções específicas e o tratamento global das respostas de erro. |
| `config/` | Configura segurança, CORS, JWT e migração de senhas administrativas. |

Os recursos principais são:

- `Termo`, `Categoria`, `areaDireito` e `Exemplo`;
- `Administrador` para autenticação;
- `TermoService`, `CategoriaService`, `AreaDireitoService` e `AuthService`;
- `TermoRepository`, `CategoriaRepository`, `AreaDireitoRepository`, `ExemploRepository` e `AdministradorRepository`.

A relação entre as classes segue, em geral, este fluxo:

```text
requisição HTTP
  -> controller
  -> service
  -> repository
  -> PostgreSQL

service
  -> DTO de resposta
  -> controller
  -> HTTP/JSON
```

Os endpoints não devem acessar repositórios diretamente: os controladores recebem um serviço e os serviços recebem os repositórios necessários.

## 3. Configuração da aplicação

As configurações estão em `JurisFacil/backend/src/main/resources/application.properties`.

| Configuração | Variável | Uso |
|---|---|---|
| Porta HTTP | `PORT` | Porta do servidor; padrão `8080`. |
| Banco de dados | `DB_HOST` | Nome ou endereço do PostgreSQL. |
| Usuário do banco | `SPRING_DATASOURCE_USERNAME` | Usuário da conexão JDBC. |
| Senha do banco | `SPRING_DATASOURCE_PASSWORD` | Senha da conexão JDBC. |
| Chave JWT | `JWT_SECRET` | Assinatura dos tokens; obrigatório, com pelo menos 32 bytes. |
| Validade JWT | `JWT_EXPIRATION` | Duração do token; padrão `PT1H`. |
| CORS | `CORS_ALLOWED_ORIGINS` | Lista de origens separadas por vírgulas. |

Pelo Compose, o backend usa `database` como host do PostgreSQL. Fora do Docker, `application.properties` usa `localhost` por padrão.

Exemplo para execução local no Windows:

```powershell
$env:DB_HOST="localhost"
$env:JWT_SECRET="uma-chave-secreta-com-pelo-menos-32-caracteres"
$env:CORS_ALLOWED_ORIGINS="http://localhost:5173"
.\mvnw.cmd spring-boot:run
```

Não registre uma chave JWT real ou uma senha real no repositório.

## 4. Banco de dados

O PostgreSQL utiliza o volume Docker `postgres_data`.

O modelo atual possui estas tabelas principais:

- `area_direito`;
- `categoria`;
- `termo`;
- `exemplo`;
- `administrador`.

Os arquivos `JurisFacil/bancoDados/schema.sql` e `JurisFacil/bancoDados/seed.sql` inicializam o banco em uma instalação nova do Docker. Alterações nesses arquivos não são aplicadas automaticamente a um banco persistente já criado.

O JPA está configurado com `spring.jpa.hibernate.ddl-auto=update`. Isso facilita o desenvolvimento, mas não substitui uma estratégia versionada de migração em produção. Mudanças estruturais devem ser avaliadas com backup antes da implantação.

Procedimento básico de backup e restauração está documentado em [backup e restauração](../backup-e-restauracao.md).

## 5. Segurança e autenticação

A configuração de segurança está em `config/SecurityConfig.java`.

- `POST /auth/login` é público;
- consultas `GET` de termos, categorias e áreas são públicas;
- todas as outras rotas exigem o perfil `ROLE_ADMIN`;
- a API usa autenticação stateless por Bearer Token;
- CSRF está desabilitado porque o acesso administrativo utiliza JWT;
- CORS usa `CORS_ALLOWED_ORIGINS`;
- as respostas enviadas para os administradores usam `Authorization: Bearer <token>`.

`JwtConfig.java` cria um segredo HMAC SHA-256. `AuthService.java` valida o e-mail e a senha, gera o JWT com `issuer` igual a `jurisfacil`, inclui a claim `roles=["ADMIN"]` e aplica o tempo informado em `app.jwt.expiration`.

A troca de `JWT_SECRET` invalida todos os tokens assinados com a chave anterior.

Os administradores usam senhas BCrypt. `AdministradorPasswordMigration.java` converte, na inicialização, senhas antigas que ainda não estejam no formato BCrypt. Este mecanismo é um recurso de compatibilidade e não substitui o uso obrigatório de hashes em novas gravações.

## 6. Rotas disponíveis

| Método | Caminho | Responsável | Autenticação |
|---|---|---|---|
| `POST` | `/auth/login` | `AuthController` | Pública |
| `GET` | `/termos` | `TermoController` | Pública |
| `GET` | `/termos/busca?q=texto` | `TermoController` | Pública |
| `GET` | `/termos/{id}` | `TermoController` | Pública |
| `POST` | `/termos` | `TermoController` | `ADMIN` |
| `PUT` | `/termos/{id}` | `TermoController` | `ADMIN` |
| `DELETE` | `/termos/{id}` | `TermoController` | `ADMIN` |
| `POST` | `/termos/{id}/exemplos` | `TermoController` | `ADMIN` |
| `PUT` | `/termos/{id}/exemplos/{exemploId}` | `TermoController` | `ADMIN` |
| `GET` | `/categorias` | `CategoriaController` | Pública |
| `GET` | `/categorias/{id}/termos` | `CategoriaController` | Pública |
| `GET` | `/areas` | `AreaDireitoController` | Pública |
| `GET` | `/areas/{id}/termos` | `AreaDireitoController` | Pública |

A rota `GET /categorias/{id}/termos` existe no controlador, mas atualmente retorna `501 Not Implemented`. Até sua implementação, a API não deve ser documentada como funcional.

O contrato detalhado e os formatos de JSON estão em [contrato da API](../Documentos%20feitos%20pelos%20membros%20da%20equipe/api/contrato_api.md).

## 7. Validação e tratamento de erros

Os DTOs de entrada usam anotações Jakarta Validation, como `@NotBlank`, `@NotNull`, `@Positive` e `@Size`. Métodos que recebem JSON devem utilizar `@Valid @RequestBody`.

`GlobalExceptionHandler` concentra as respostas:

- `400 Bad Request`: JSON malformado, dados inválidos ou parâmetro incompatível;
- `401 Unauthorized`: credenciais administrativas inválidas;
- `404 Not Found`: recurso inexistente ou vínculo inexistente;
- `500 Internal Server Error`: exceção não tratada.

A resposta padrão de erro contém `status`, `mensagem`, `caminho` e `timestamp`, conforme `ErrorResponse`.

Ao adicionar uma regra de negócio ou exceção específica, adicione um `@ExceptionHandler` no `GlobalExceptionHandler` em vez de construir respostas de erro diferentes em cada controlador.

## 8. Como executar o backend

Na raiz do repositório:

```powershell
cd JurisFacil\backend
.\mvnw.cmd spring-boot:run
```

Com Docker Compose:

```powershell
cd JurisFacil
docker compose up --build -d backend database
docker compose logs -f backend
```

Para executar como aplicação jar:

```powershell
cd JurisFacil\backend
.\mvnw.cmd clean package
java -jar target\backend-0.0.1-SNAPSHOT.jar
```

## 9. Como adicionar uma funcionalidade

1. **Definir o contrato.** Atualize o método, o caminho, o corpo, os parâmetros, os códigos HTTP e a autenticação no documento de contrato da API.
2. **Criar ou alterar o modelo.** Se houver nova tabela ou campo, altere a entidade em `model/` e o SQL em `JurisFacil/bancoDados/schema.sql`. Considere uma migração versionada para dados existentes.
3. **Criar o DTO.** Coloque entradas em `dto/*Request` e saídas em `dto/*Response`. Preserve IDs, nomes e campos utilizados pelo frontend.
4. **Criar ou alterar o repositório.** Adicione a interface ou os métodos derivados em `repository/`. Use `@Query` somente quando o nome derivado não expressar claramente a consulta.
5. **Implementar a regra no serviço.** Coloque validações específicas, buscas e composição das respostas em `service/`. Use `@Transactional` em operações que gravam ou alteram mais de uma entidade.
6. **Tratar recurso inexistente.** Lance `RecursoNaoEncontradoException` para recursos que não existirem. Lance uma exceção específica tratada pelo handler para outra condição de negócio.
7. **Criar o endpoint no controlador.** Use `@RestController`, `@RequestMapping` e a anotação HTTP correspondente. Receba o JSON com `@Valid @RequestBody`.
8. **Definir acesso no security.** Se for público, registre o método e o caminho em `SecurityConfig`. Caso contrário, mantenha o bloqueio padrão por `ROLE_ADMIN`.
9. **Atualizar CORS, se necessário.** Novas origens não são permitidas automaticamente; configure `CORS_ALLOWED_ORIGINS`.
10. **Testar.** Adicione testes unitários do serviço e testes MVC do controlador. Valide sucesso, validação, recursos inexistentes e regra de autorização.
11. **Integrar ao frontend.** Atualize `JurisFacil/frontend/src/api/api.js` e os componentes que consumirem o novo endpoint.
12. **Atualizar a documentação.** Mantenha o contrato, este guia e o guia de frontend sincronizados.

### Exemplo: adicionar uma rota pública

Para uma nova entidade `Aviso`, siga a sequência:

```text
model/Aviso.java
dto/AvisoResponse.java
repository/AvisoRepository.java
service/AvisoService.java
controller/AvisoController.java
  @GetMapping("/avisos")
  public List<AvisoResponse> listar()
```

Em `SecurityConfig`, adiciona-se `"/avisos"` à lista de caminhos `GET` permitidos. Em seguida, são criados testes em `src/test/java/backend/controller/AvisoControllerTest.java` e a origem do frontend é adicionada ao CORS quando necessário.

## 10. Como adicionar uma rota administrativa

Uma rota administrativa não deve ser liberada por CORS ou por autorização permissiva no cliente:

1. Crie o endpoint no controlador.
2. Use o método HTTP adequado:
   - `POST` para criação;
   - `PUT` ou `PATCH` para atualização;
   - `DELETE` para remoção;
   - `GET` para consulta protegida.
3. Valide o corpo com `@Valid` e um DTO.
4. Execute a operação no serviço dentro de uma transação, quando necessário.
5. Retorne `201` para recurso criado, `200` para atualização ou consulta e `204` para exclusão sem corpo.
6. Não inclua o endpoint em `requestMatchers(...).permitAll()`. Pelo padrão do projeto, ele será exigido `hasRole("ADMIN")`.
7. Teste a chamada sem token, com token inválido e com perfil administrativo.

Exemplo de autorização no cliente:

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

O frontend não deve manter sozinha a proteção administrativa: `SecurityConfig` deve continuar fazendo a autorização no backend.

## 11. Testes e validação

Os testes ficam em `JurisFacil/backend/src/test/java/backend/`.

Executar todos os testes:

```powershell
cd JurisFacil\backend
.\mvnw.cmd test
```

Executar uma classe específica:

```powershell
.\mvnw.cmd -Dtest=TermoControllerTest test
```

Gerar o pacote sem executar testes:

```powershell
.\mvnw.cmd package -DskipTests
```

Antes de abrir uma alteração, valide pelo menos:

- entrada válida;
- entrada inválida ou vazia;
- recurso inexistente;
- acesso público e protegido;
- erros retornados pelo `GlobalExceptionHandler`;
- persistência realizada pelo serviço;
- compatibilidade com o frontend e o contrato.

O CI executa `bash mvnw --batch-mode test` no backend em Pull Requests direcionados à branch `master`.

## 12. Procedimentos de manutenção

### Atualizar dependências

Altere a versão no `pom.xml` e execute localmente os testes:

```powershell
cd JurisFacil\backend
.\mvnw.cmd test
.\mvnw.cmd package
```

Não atualize Spring Boot ou Java isoladamente sem verificar o Dockerfile, o workflow de CI e o build Maven.

### Alterar configurações

1. Atualize o `.env` local ou as variáveis da plataforma de execução.
2. Atualize `application.properties` apenas para mapear variáveis; não coloque chaves reais no arquivo.
3. Reinicie o backend.
4. Valide login, CORS e acesso ao banco.

### Consultar logs

```powershell
docker compose logs -f backend
docker compose logs -f database
```

Em execução local, os logs são exibidos no terminal que iniciou `spring-boot:run`.

### Alterar a chave JWT

1. Gere uma chave segura com pelo menos 32 bytes.
2. Atualize `JWT_SECRET` no ambiente.
3. Reinicie o backend.
4. Solicite novo login aos administradores.
5. Verifique que os tokens antigos deixam de ser aceitos.

### Criar ou alterar administradores

Não existe atualmente uma rota pública ou administrativa para cadastro de administradores. O projeto usa a tabela `administrador` e os registros existentes em `seed.sql`.

Para criar ou alterar um registro:

1. Use acesso controlado ao banco.
2. Gere o hash BCrypt com `BCryptPasswordEncoder`.
3. Armazene apenas o hash no campo `senha`.
4. Não mantenha senhas padrão em produção.
5. Valide o login por `POST /auth/login`.

Mais detalhes operacionais estão em [guia de deploy](deploy.md).

## 13. Checklist antes de publicar

- Build Maven concluído com sucesso;
- testes backend aprovados;
- banco com backup atual;
- migração ou alteração de entidades revisada;
- `JWT_SECRET` configurado em ambiente seguro;
- `CORS_ALLOWED_ORIGINS` contendo apenas origens necessárias;
- credenciais padrão removidas ou alteradas;
- contrato da API atualizado;
- endpoints públicos e protegidos revisados;
- logs da implantação examinados;
- documentação relacionada atualizada.