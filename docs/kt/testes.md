# Documentação de Testes – JurisFácil

## 1. Objetivo

Este documento apresenta as instruções para execução dos
testes manuais e automatizados do sistema JurisFácil,
com o objetivo de verificar o funcionamento das
funcionalidades e identificar possíveis falhas.

## 2. Pré-requisitos

Para executar os testes, é necessário possuir:

- Git;
- Docker e Docker Compose;
- Python;
- Google Chrome;
- Postman (para testes da API);
- Código-fonte atualizado do JurisFácil;
- Arquivo .env devidamente configurado;
- Credenciais administrativas de teste.

## 3. Configuração do ambiente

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

## 4. Execução dos testes manuais

Os testes manuais devem ser realizados diretamente pela
interface do sistema, seguindo os casos de teste
documentados pela equipe.

### 4.1. Procedimento

1. Acessar o sistema pelo navegador.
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

Com o sistema em execução, acesse a pasta dos testes:

    cd jurisfacil-selenium-v4

Crie um ambiente virtual Python:

    py -m venv .venv

Instale as dependências:

    .\.venv\Scripts\python.exe -m pip install -r requirements.txt

### 5.3. Configuração das variáveis de ambiente

No PowerShell, execute:

    $env:QA_BASE_URL = "http://localhost"
    $env:QA_ADMIN_EMAIL = "EMAIL_DA_CONTA_QA"
    $env:QA_ADMIN_PASSWORD = "SENHA_DA_CONTA_QA"
    $env:QA_ALLOW_WRITE = "1"

Substitua o e-mail e a senha pelas credenciais
administrativas do ambiente de testes.

A variável QA_ALLOW_WRITE permite a execução dos
testes de cadastro, edição e exclusão de registros.

Não utilize credenciais ou dados de produção.

### 5.4. Executar todos os testes

    .\.venv\Scripts\python.exe -m pytest -v

### 5.5. Executar apenas os testes funcionais

    .\.venv\Scripts\python.exe -m pytest test_funcionais.py -v

### 5.6. Executar apenas os testes não funcionais

    .\.venv\Scripts\python.exe -m pytest test_nao_funcionais.py -v

### 5.7. Executar sem abrir o navegador

    .\.venv\Scripts\python.exe -m pytest -v --headless

### 5.8. Gerar relatório HTML

    .\.venv\Scripts\python.exe -m pytest -v --html=relatorio.html --self-contained-html

Após a execução, abra o arquivo relatorio.html
no navegador para visualizar os resultados.

### 5.9. Classificação dos resultados

- PASSED: teste aprovado.
- FAILED: teste reprovado.
- SKIPPED: teste não executado ou ignorado.
- ERROR: erro durante a preparação ou execução do teste.

## 6. Execução dos testes automatizados – Postman

O Postman é utilizado para testar diretamente as rotas da API do JurisFácil. A coleção contém 25 cenários automatizados, organizados em consultas públicas, autenticação, segurança e fluxo administrativo.

### 6.1. Abrir a coleção

1. Instale o Postman Desktop e inicie o JurisFácil conforme a seção 3.
2. Confirme que o repositório clonado contém a coleção na pasta `postman/collections/JurisFácil - Testes automatizados da API/`.
3. No Postman, utilize a opção de abrir um repositório ou workspace local e selecione a raiz do repositório clonado (a pasta que contém `postman/`). É necessário utilizar uma versão do Postman com suporte a coleções locais em YAML. O nome da opção pode variar conforme a versão.
4. Na barra lateral **Collections**, localize a coleção **JurisFácil - Testes automatizados da API**.

### 6.2. Configurar as variáveis

Clique no nome da coleção e acesse a aba **Variables**. Confira os seguintes valores antes da execução:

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

Mantenha as credenciais apenas no ambiente local. Não envie senhas nem tokens ao GitHub.

### 6.3. Executar os testes automatizados

1. Clique no nome da coleção e selecione **Run** ou **Run collection**.
2. No Collection Runner, mantenha todos os grupos e requisições selecionados, na ordem original.
3. Configure uma iteração (`Iterations = 1`).
4. Clique em **Run JurisFácil - Testes automatizados da API** (ou botão equivalente).
5. Aguarde a execução e confira os resultados apresentados.

O login e o armazenamento do token JWT são realizados automaticamente pelos scripts da coleção. Não é necessário configurar o token manualmente. Mantenha a ordem dos testes, pois algumas requisições dependem dos dados gerados pelas anteriores.

Para testar uma rota individualmente, selecione a requisição e clique em **Send**. Confira a resposta e a aba **Test Results**. Para rotas administrativas autenticadas, execute primeiro o login válido e, quando necessário, os cenários que criam os registros utilizados pela requisição.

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
2. Preparar um ambiente limpo.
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


## 10. Considerações finais

Os testes devem ser executados regularmente para
garantir a qualidade do JurisFácil, identificar
possíveis falhas e auxiliar na validação das
funcionalidades implementadas.
