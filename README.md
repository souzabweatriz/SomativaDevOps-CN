# Biblioteca CloudTech Solutions

API REST para consultar e gerenciar o acervo de uma biblioteca. A aplicação foi
desenvolvida com Java 21 e Spring Boot; os livros são armazenados com Spring
Data JPA em um banco H2 em memória.

## Funcionalidades

- Listar, consultar, cadastrar, alterar e remover livros.
- Carregar dois livros de exemplo ao iniciar a aplicação.
- Expor uma página inicial e uma rota de documentação da API.
- Executar testes automatizados com JUnit e MockMvc.

## Tecnologias

- Java 21
- Spring Boot 4
- Spring Web MVC e Spring Data JPA
- H2
- Maven Wrapper
- Docker

## Requisitos

- JDK 21 instalado.
- Docker, caso queira executar a aplicação em container.

O Maven Wrapper (`mvnw`/`mvnw.cmd`) baixa e utiliza a versão de Maven necessária;
não é preciso instalar o Maven separadamente.

## Executar localmente

Na raiz do projeto, execute:

**Windows (PowerShell ou Prompt de Comando):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux ou macOS:**

```bash
./mvnw spring-boot:run
```

Quando a aplicação iniciar, acesse `http://localhost:8080`. Para escolher outra
porta, defina a variável de ambiente `PORT` antes de iniciar.

O banco H2 pode ser acessado em `http://localhost:8080/h2-console`, usando:

- JDBC URL: `jdbc:h2:mem:biblioteca`
- Usuário: `sa`
- Senha: deixe em branco

O banco é temporário: os dados são apagados quando a aplicação é encerrada. Os
dois livros de exemplo são carregados novamente na inicialização.

## Executar com Docker

Na raiz do projeto, construa a imagem e inicie o container:

```bash
docker build -t biblioteca .
docker run --rm -p 8080:8080 biblioteca
```

Depois, acesse `http://localhost:8080`. Para publicar a aplicação em outra porta
local, por exemplo `8081`, use `docker run --rm -p 8081:8080 biblioteca` e acesse
`http://localhost:8081`.

## API

Todos os endpoints estão disponíveis na raiz (sem prefixo adicional). As
respostas e requisições da API usam JSON.

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/` | Mensagem de boas-vindas | `200 OK` |
| `GET` | `/documentacao` | Lista as rotas disponíveis | `200 OK` |
| `GET` | `/livros` | Lista todos os livros | `200 OK` |
| `GET` | `/livros/{id}` | Busca um livro pelo ID | `200 OK` |
| `POST` | `/livros/cadastrar` | Cadastra um livro | `201 Created` |
| `PUT` | `/livros/alterar/{id}` | Atualiza um livro existente | `200 OK` |
| `DELETE` | `/livros/deletar/{id}` | Remove um livro | `204 No Content` |

As operações de busca, alteração e remoção retornam `404 Not Found` quando o
ID não existe. Para cadastrar ou alterar, envie `Content-Type: application/json`
e um corpo como:

```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

O `id` é gerado pela aplicação no cadastro. Os campos do livro são `titulo`,
`autor`, `editora`, `ano`, `categoria` e `status`.

Exemplos com `curl`:

```bash
curl http://localhost:8080/livros
```

```bash
curl -X POST http://localhost:8080/livros/cadastrar \
  -H "Content-Type: application/json" \
  -d "{\"titulo\":\"Banco de Dados para Iniciantes\",\"autor\":\"Maria Souza\",\"editora\":\"EduTech\",\"ano\":2023,\"categoria\":\"Informática\",\"status\":\"Disponível\"}"
```

## Testes

**Windows:**

```powershell
.\mvnw.cmd test
```

**Linux ou macOS:**

```bash
./mvnw test
```

Os testes cobrem as rotas principais, incluindo respostas de sucesso e a busca
por um livro inexistente.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/com/cloudtech/biblioteca/
│   │   ├── config/       # Dados iniciais para o banco
│   │   ├── controller/   # Rotas HTTP da aplicação
│   │   ├── models/       # Entidade Livro
│   │   └── repository/   # Acesso aos dados com JPA
│   └── resources/
│       └── application.properties
└── test/
    └── java/             # Testes automatizados
```

O workflow do GitHub Actions em `.github/workflows/pipeline.yml` compila e testa
o projeto em pushes para `main`, `develop` e `feature/**`, e em pull requests
para `main` ou `develop`.
