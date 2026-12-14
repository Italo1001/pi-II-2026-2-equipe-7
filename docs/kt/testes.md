# Documentação de Testes – JurisFácil

## 1. Objetivo

Este documento apresenta as instruções para execução dos
testes manuais e automatizados do sistema JurisFácil,
com o objetivo de verificar o funcionamento das
funcionalidades e identificar possíveis falhas.

Os testes podem ser executados no ambiente local ou no
ambiente publicado (deploy), conforme as instruções abaixo.

## 2. Pré-requisitos

Para executar os testes, é necessário possuir:

- Git;
- Docker e Docker Compose (somente para o ambiente local);
- Python;
- Google Chrome;
- Postman (para testes da API);
- Código-fonte atualizado do JurisFácil;
- Arquivo .env devidamente configurado (somente para o ambiente local);
- Acesso à internet (para o deploy);
- Credenciais administrativas de teste.

## 3. Configuração do ambiente

### 3.1. Ambiente local

Acesse a pasta JurisFacil pelo terminal e execute:

    docker compose up --build -d

Verifique se os containers estão funcionando:

    docker compose ps

Acesse o sistema pelo navegador:

    http://localhost

Para executar os testes em um ambiente limpo, utilize:

    docker compose down -v
    docker compose up --build -d

Atenção: o parâmetro -v exclui os volumes do projeto,
incluindo os dados armazenados no banco de dados.
Utilize apenas em um ambiente de testes descartável.

### 3.2. Ambiente publicado (deploy)

Para testar o sistema publicado, não é necessário iniciar
os containers Docker no computador. Os testes são executados
localmente, mas acessam o sistema pela internet.

1. Confirme que o frontend, o backend e o banco de dados estão disponíveis no deploy.
2. Utilize os endereços abaixo e, para os testes administrativos, as credenciais de uma conta de QA autorizada.
3. Acesse o frontend pelo navegador e verifique se a pesquisa de termos funciona.
4. No Postman, envie uma requisição GET para `https://jurisfacil.onrender.com/termos`, conforme o contrato da API, e verifique se retorna HTTP 200 e JSON.

| Componente | Ambiente local | Deploy | Plataforma |
|---|---|---|---|
| Frontend | `http://localhost` | https://jurisfacil.vercel.app/ | Vercel |
| Backend (API) | `http://localhost:8080` | https://jurisfacil.onrender.com | Render |
| Banco de dados PostgreSQL | Container local | Banco remoto utilizado pelo backend | Supabase |

O Selenium acessa a interface hospedada na Vercel e, quando necessário,
realiza consultas à API no Render. O Postman acessa diretamente a API
no Render. O backend é responsável pela comunicação com o Supabase.
Não é necessário configurar o endereço do banco ou suas credenciais
no Postman ou no Selenium.

Os endereços foram informados pela equipe. O contrato `contrato_api.md`
documenta as rotas sem o prefixo `/api`, e o README do Selenium V4 usa
uma URL-base de backend sem esse prefixo quando a API é acessada
diretamente. A resposta da API publicada não pôde ser confirmada durante
a atualização deste documento. Antes da execução, valide `GET /termos`.
Se a rota não responder, abra o frontend, pressione F12, acesse a aba
Network (Rede), filtre Fetch/XHR e recarregue a página. Confira a URL
real da consulta de termos e ajuste o prefixo apenas se necessário.
Não duplique `/api` se ele já estiver presente nas rotas da coleção.

Para a execução completa, utilize preferencialmente um deploy de
homologação com banco de dados de testes. Em produção, limite a
execução a verificações autorizadas e não destrutivas. Não execute
`docker compose down -v` no servidor publicado.

## 4. Execução dos testes manuais

Os testes manuais devem ser realizados diretamente pela
interface do sistema, seguindo os casos de teste
documentados pela equipe.

### 4.1. Procedimento

1. Acessar o sistema pelo navegador (localhost ou URL do deploy).
2. Selecionar o caso de teste.
3. Verificar as pré-condições.
4. Executar os passos descritos.
5. Comparar o resultado obtido com o resultado esperado.
6. Registrar o resultado.
7. Capturar evidências da execução.

### 4.2. Funcionalidades verificadas

- Pesquisa de termos jurídicos;
- Pesquisa por parte de um termo;
- Exibição das definições;
- Filtros de pesquisa;
- Cadastro de termos;
- Edição de termos;
- Exclusão de termos;
- Validação de campos obrigatórios;
- Autenticação administrativa;
- Logout;
- Permissões por perfil;
- Integração entre frontend, backend e banco de dados.

### 4.3. Classificação dos resultados

- Aprovado: resultado obtido corresponde ao esperado.
- Reprovado: resultado obtido difere do esperado.
- Bloqueado: não foi possível executar o teste devido
  a uma dependência ou pré-condição não atendida.

## 5. Execução dos testes automatizados – Selenium

Os testes automatizados utilizam Selenium WebDriver
e Pytest para simular as interações dos usuários
com o sistema.

### 5.1. Localização dos testes

A suíte de testes está localizada em:

    JurisFacil/jurisfacil-selenium-v4/

### 5.2. Instalação das dependências

Com o sistema disponível no ambiente escolhido, acesse a pasta dos testes a partir de `JurisFacil`:

    cd jurisfacil-selenium-v4

Crie um ambiente virtual Python:

    py -m venv .venv

Instale as dependências:

    .\.venv\Scripts\python.exe -m pip install -r requirements.txt

### 5.3. Configuração das variáveis de ambiente

#### Ambiente local

No PowerShell, execute:

    $env:QA_BASE_URL = "http://localhost"
    $env:QA_ADMIN_EMAIL = "EMAIL_DA_CONTA_QA"
    $env:QA_ADMIN_PASSWORD = "SENHA_DA_CONTA_QA"
    $env:QA_ALLOW_WRITE = "1"

Substitua o e-mail e a senha pelas credenciais
administrativas do ambiente de testes.

A variável QA_ALLOW_WRITE permite a execução dos
testes de cadastro, edição e exclusão de registros.

Não utilize credenciais ou dados de produção. Se tiver configurado
`QA_API_URL` anteriormente para o deploy, remova essa variável antes
de voltar ao ambiente local com proxy padrão:

    Remove-Item Env:QA_API_URL -ErrorAction SilentlyContinue

#### Ambiente publicado (deploy)

No PowerShell, dentro da pasta `jurisfacil-selenium-v4`, execute:

    $env:QA_BASE_URL = "https://jurisfacil.vercel.app"
    $env:QA_API_URL = "https://jurisfacil.onrender.com"
    $env:QA_ADMIN_EMAIL = "EMAIL_DA_CONTA_QA"
    $env:QA_ADMIN_PASSWORD = "SENHA_DA_CONTA_QA"
    $env:QA_ALLOW_WRITE = "0"

Os endereços acima correspondem ao deploy do JurisFácil. Substitua
somente o e-mail e a senha pelos dados da conta de QA autorizada.
`QA_BASE_URL` indica o frontend na Vercel; `QA_API_URL` indica o
backend no Render, conforme a configuração de acesso direto descrita
no README da suíte V4. Valide a rota pública conforme a seção 3.2.
Para testes exclusivamente públicos, não é necessário informar
credenciais administrativas.

As variáveis são válidas para a sessão atual do PowerShell. Execute
os testes no mesmo terminal em que foram configuradas.

A suíte V4 utiliza `QA_ALLOW_WRITE=1` para habilitar testes que criam,
editam ou excluem registros. Mantenha `0` por padrão no deploy e
confirme no código que todos os cenários selecionados são seguros.
Em produção, execute apenas os casos não destrutivos previamente
revisados; não confie exclusivamente na variável de controle.

Para executar a suíte completa em homologação, com autorização e base
isolada, habilite os testes de escrita:

    $env:QA_ALLOW_WRITE = "1"

Os dados do Supabase podem ser diferentes dos dados locais. A suíte V4
utiliza por padrão o termo Dano Moral e os textos do `seed.sql` original.
Consulte o termo no deploy e confirme os dados de referência esperados.
Se a base publicada tiver dados diferentes, configure `QA_TERM`,
`QA_SIMPLE` e `QA_EXAMPLE` com o nome, a explicação simples e o exemplo
esperados de um termo conhecido. Utilize os dados de referência aprovados
pela equipe, não apenas o texto exibido pela interface, para não mascarar
defeitos de exibição.

Os casos CT-007, CT-008, CT-009, CT-010, CT-016, CT-017, NF-006 e NF-008
incluem operações de escrita ou preparação de registros. Não execute
esses casos no banco de produção. Em uma base descartável autorizada,
CT-016 e CT-017 exigem categorias descartáveis distintas, sem termos
vinculados e com prefixo `QA Selenium `, configuradas por
`QA_EDIT_CATEGORY` e `QA_DELETE_CATEGORY`, conforme o README V4.

### 5.4. Executar todos os testes

Os comandos das seções 5.4 a 5.8 servem para os dois ambientes,
utilizando as variáveis configuradas na seção 5.3. Execute a suíte
completa apenas no ambiente local de QA ou no deploy de homologação.

    .\.venv\Scripts\python.exe -m pytest -v

### 5.5. Executar apenas os testes funcionais

    .\.venv\Scripts\python.exe -m pytest test_funcionais.py -v

### 5.6. Executar apenas os testes não funcionais

    .\.venv\Scripts\python.exe -m pytest test_nao_funcionais.py -v

### 5.7. Executar sem abrir o navegador

    .\.venv\Scripts\python.exe -m pytest -v --headless

### 5.8. Gerar relatório HTML

    .\.venv\Scripts\python.exe -m pytest -v --html=relatorio.html --self-contained-html

Para gerar evidências separadas da execução no deploy de homologação:

    .\.venv\Scripts\python.exe -m pytest -v --html=relatorio-deploy.html --self-contained-html --junitxml=resultados-deploy.xml

Para listar os testes antes de selecionar os casos permitidos em produção:

    .\.venv\Scripts\python.exe -m pytest --collect-only -q

Como seleção inicial de testes públicos, o README V4 identifica
CT-001 (pesquisa), CT-002 (explicação simples), CT-003 (exemplo),
CT-004 (áreas do Direito), CT-005 (comparação com a API), CT-011
(busca inexistente), CT-012 (filtro) e CT-013 (Sobre). Após confirmar
no código atualizado que esses testes não realizam escritas, execute:

    .\.venv\Scripts\python.exe -m pytest test_funcionais.py -k "CT_001 or CT_002 or CT_003 or CT_004 or CT_005 or CT_011 or CT_012 or CT_013" -v --html=relatorio-deploy.html --self-contained-html --junitxml=resultados-deploy.xml

Mantenha `QA_ALLOW_WRITE = "0"`. Essa seleção não representa a suíte
completa: registre os casos restantes como não executados. Para incluir
outros cenários, revise também as fixtures e os scripts de preparação
antes de executá-los no ambiente publicado.

Após a execução, abra o arquivo HTML correspondente no navegador
para visualizar os resultados. Não considere testes ignorados como
aprovados.

### 5.9. Classificação dos resultados

- PASSED: teste aprovado.
- FAILED: teste reprovado.
- SKIPPED: teste não executado ou ignorado.
- ERROR: erro durante a preparação ou execução do teste.

## 6. Execução dos testes automatizados – Postman

O Postman é utilizado para testar diretamente as rotas da API do JurisFácil. A coleção contém 25 cenários automatizados, organizados em consultas públicas, autenticação, segurança e fluxo administrativo.

### 6.1. Abrir a coleção

1. Instale o Postman Desktop e prepare o ambiente local ou confirme a disponibilidade do deploy, conforme a seção 3.
2. Confirme que o repositório clonado contém a coleção na pasta `postman/collections/JurisFácil - Testes automatizados da API/`.
3. No Postman, utilize a opção de abrir um repositório ou workspace local e selecione a raiz do repositório clonado (a pasta que contém `postman/`). É necessário utilizar uma versão do Postman com suporte a coleções locais em YAML. O nome da opção pode variar conforme a versão.
4. Na barra lateral **Collections**, localize a coleção **JurisFácil - Testes automatizados da API**.

### 6.2. Configurar as variáveis

Clique no nome da coleção e acesse a aba **Variables**. Confira os seguintes valores para execução local:

| Variável | Valor de exemplo / orientação |
|---|---|
| `baseUrl` | `http://localhost:8080` (endereço da API; ajuste o prefixo se necessário) |
| `adminEmail` | E-mail válido do administrador de teste |
| `adminSenha` | Senha válida do administrador de teste |
| `termoExistenteId` | `1` (ID de um termo cadastrado) |
| `buscaExistente` | `habeas` (trecho de um termo cadastrado) |
| `categoriaId` | `1` (ID de uma categoria cadastrada) |
| `areaId` | `1` (ID de uma área cadastrada) |
| `idInexistente` | `2147483647` (ID que não existe no banco) |

Ajuste os exemplos de acordo com os dados disponíveis no banco. As variáveis `token`, `nomeTeste`, `termoTesteId` e `exemploTesteId` são preenchidas automaticamente durante a execução e podem começar vazias.

Mantenha as credenciais e os tokens somente em valores locais/privados
no Postman; não envie senhas nem tokens ao GitHub.

#### Configurar a coleção para o deploy

Crie, se possível, um ambiente separado no Postman chamado
`JurisFácil - Deploy` (menu **Environments**) e selecione-o antes de
executar a coleção. Configure as variáveis abaixo nesse ambiente ou
na aba **Variables** da coleção, se preferir. Evite valores conflitantes
em diferentes escopos e confira a URL resolvida antes de enviar.

| Variável | Valor para o deploy |
|---|---|
| `baseUrl` | `https://jurisfacil.onrender.com` |
| `adminEmail` | E-mail da conta administrativa de QA no deploy |
| `adminSenha` | Senha da conta administrativa de QA no deploy |
| `termoExistenteId` | ID de um termo existente no banco publicado |
| `buscaExistente` | Trecho de um termo existente no banco publicado |
| `categoriaId` | ID de uma categoria existente no banco publicado |
| `areaId` | ID de uma área existente no banco publicado |
| `idInexistente` | ID comprovadamente inexistente no banco publicado |

As variáveis `token`, `nomeTeste`, `termoTesteId` e `exemploTesteId`
são preenchidas pelos scripts da coleção. Mantenha-as no escopo
utilizado pelos scripts e limpe valores antigos ao trocar de ambiente,
para não reutilizar tokens ou IDs gerados em outro banco de dados.

Para preencher as variáveis de dados sem reutilizar os IDs locais,
consulte as seguintes rotas públicas no Postman, conforme o contrato:

| Método e URL | Finalidade |
|---|---|
| `GET https://jurisfacil.onrender.com/termos` | Obter `termoExistenteId` e um trecho do nome para `buscaExistente` |
| `GET https://jurisfacil.onrender.com/categorias` | Obter `categoriaId` |
| `GET https://jurisfacil.onrender.com/areas` | Obter `areaId`, se a rota estiver disponível |
| `GET https://jurisfacil.onrender.com/termos/2147483647` | Validar um candidato a `idInexistente` (esperado: HTTP 404 de recurso inexistente) |

Confirme que a URL resolvida na coleção aponta para o Render e clique
em **Send**. Confira o status e o JSON retornado. Use os IDs existentes
na resposta e não presuma que os dados são iguais aos da base local.
O ID 2147483647 é apenas um candidato; confirme que não existe e que a
rota de consulta funciona para um ID válido. Se alguma rota necessária
falhar, registre o problema e os cenários dependentes como bloqueados.
Se houver HTTP 404 de rota ou retorno de HTML, confira a seção 3.2.
Os dados e as respostas reais dessas rotas ainda não foram validados
nesta atualização.

Para voltar ao ambiente local, selecione o ambiente local ou restaure
as variáveis da coleção, incluindo `baseUrl = http://localhost:8080`.

### 6.3. Executar os testes automatizados

#### Execução completa (local ou deploy de homologação)

1. Clique no nome da coleção e selecione **Run** ou **Run collection**.
2. No Collection Runner, mantenha todos os grupos e requisições selecionados, na ordem original.
3. Configure uma iteração (`Iterations = 1`).
4. Clique em **Run JurisFácil - Testes automatizados da API** (ou botão equivalente).
5. Aguarde a execução e confira os resultados apresentados.

O login e o armazenamento do token JWT são realizados automaticamente pelos scripts da coleção. Não é necessário configurar o token manualmente. Mantenha a ordem dos testes, pois algumas requisições dependem dos dados gerados pelas anteriores.

Para testar uma rota individualmente, selecione a requisição e clique em **Send**. Confira a resposta e a aba **Test Results**. Para rotas administrativas autenticadas, execute primeiro o login válido e, quando necessário, os cenários que criam os registros utilizados pela requisição.

#### Execução no deploy de produção

A coleção contém requisições de cadastro, edição e exclusão que
podem modificar o banco de dados. Não execute a coleção completa em
produção. No Collection Runner, selecione somente consultas públicas
e outros cenários não destrutivos autorizados, após revisar as
requisições e seus scripts (inclusive chamadas indiretas).

Mantenha a ordem original dos cenários selecionados e execute o login
válido antes das consultas autenticadas, quando autorizado. Não execute
cenários que dependem de cadastros descartados ou IDs de outro ambiente.
Registre os cenários excluídos como não executados.

As consultas públicas documentadas para seleção inicial são:
`GET /termos`, `GET /termos/{id}`, `GET /termos/busca?q=...`,
`GET /categorias`, `GET /categorias/{id}/termos`, `GET /areas` e
`GET /areas/{id}/termos`. Selecione as requisições correspondentes
na coleção após revisar os scripts. Rotas documentadas não implicam
que estejam implementadas ou operacionais no deploy.

Ao finalizar, registre os resultados do Runner, incluindo o ambiente,
a data, os testes aprovados, reprovados e não executados. Capture as
evidências sem expor tokens, credenciais ou dados sensíveis.

### 6.4. Resultados esperados

| Operação | Resultado esperado |
|---|---|
| Consultas públicas | HTTP 200 |
| Login válido | HTTP 200 e token JWT |
| Login inválido | HTTP 401 |
| Cadastro válido | HTTP 201 |
| Edição válida | HTTP 200 |
| Exclusão válida | HTTP 204 |
| Entrada inválida | HTTP 400, conforme a rota |
| Recurso inexistente | HTTP 404, conforme a rota |
| Acesso administrativo sem autenticação | Acesso negado conforme o contrato da API |

Os scripts já configurados verificam as respostas conforme o cenário. Uma resposta HTTP 400 ou 401, por exemplo, pode representar um teste aprovado quando esse é o resultado esperado.

Ao final, registre as verificações aprovadas, reprovadas e os cenários bloqueados. A quantidade de verificações pode ser diferente da quantidade de requisições. Se um cadastro falhar, os testes dependentes podem ser ignorados; não os considere aprovados. Capture evidências dos resultados e consulte os logs do backend se houver erros internos (HTTP 500). Remova eventuais registros de teste remanescentes apenas na base de testes.

### 6.5. Verificação de problemas no deploy

| Sintoma | Verificação |
|---|---|
| API demora na primeira requisição | Verifique se o serviço do Render está iniciando; repita a consulta pública após a inicialização. Não classifique a primeira demora automaticamente como falha funcional. |
| HTTP 404 ou HTML inesperado | Confira o endereço da API, o caminho e o prefixo da rota. |
| HTTP 401 ou 403 | Confira as credenciais de QA e o token, quando o acesso autenticado for esperado. |
| HTTP 500 | Consulte os logs do backend no Render; a equipe responsável pode verificar também a conexão com o Supabase. |
| Postman funciona, mas a pesquisa no navegador falha | Confira a aba Network e o Console do navegador, incluindo a configuração da URL da API e possíveis erros de CORS entre Vercel e Render. |
| Selenium falha em dados esperados | Confira a base publicada e os valores de referência da suíte antes de classificar o defeito. |

## 7. Resultados esperados

| Funcionalidade | Resultado esperado |
|---|---|
| Pesquisa | Encontrar os termos correspondentes à pesquisa. |
| Definições | Exibir corretamente as informações do termo. |
| Cadastro | Salvar um novo termo no sistema. |
| Edição | Atualizar as informações do termo. |
| Exclusão | Remover o termo do sistema. |
| Campos obrigatórios | Impedir o envio de informações incompletas. |
| Login válido | Permitir o acesso administrativo. |
| Login inválido | Impedir o acesso administrativo. |
| Logout | Encerrar a sessão do usuário. |
| Permissões | Restringir funcionalidades conforme o perfil. |
| Integração | Garantir a comunicação entre os componentes. |
| Persistência | Manter os dados armazenados corretamente. |

## 8. Testes de regressão

Os testes de regressão devem ser executados após
alterações no código-fonte para verificar se as
funcionalidades existentes continuam funcionando.

O procedimento consiste em:

1. Atualizar o código-fonte.
2. Preparar um ambiente limpo de QA ou verificar a versão publicada no deploy, sem excluir dados de produção.
3. Executar os testes manuais.
4. Executar os testes automatizados.
5. Comparar os resultados com as execuções anteriores.
6. Identificar possíveis regressões.
7. Documentar os problemas encontrados.

Falhas preexistentes devem ser diferenciadas de
novas falhas introduzidas pelas alterações do sistema.

## 9. Registro de evidências

As evidências dos testes podem ser registradas por meio de:

- Capturas de tela;
- Relatórios HTML do Selenium;
- Resultados das execuções do Postman;
- Logs de erros;
- Documentos de casos de teste.

Identifique em cada evidência o ambiente (local, homologação ou produção),
a data, a versão do sistema ou commit, quando disponível, e o resultado.
Mantenha os relatórios do deploy separados dos relatórios locais e
oculte senhas, tokens e dados sensíveis antes de compartilhar.

## 10. Considerações finais

Os testes devem ser executados regularmente para
garantir a qualidade do JurisFácil, identificar
possíveis falhas e auxiliar na validação das
funcionalidades implementadas.
