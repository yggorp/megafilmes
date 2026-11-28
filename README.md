# Mega Filmes HD

Sistema corporativo simplificado de uma locadora de filmes fictícia, desenvolvido como estudo de caso da disciplina **Desenvolvimento de Sistemas Corporativos** (UERN, Sistemas para Internet, EaD).

Back-end em **Spring Boot** (API REST), persistência com **JPA** em banco relacional, segurança com **Spring Security** e front-end em **HTML5, CSS3 e JavaScript**. A descrição do cenário, das camadas e dos casos de uso está em [docs/ESTUDO_DE_CASO.md](docs/ESTUDO_DE_CASO.md).

## Requisitos

- Java 17 ou superior (JDK)
- Maven 3.8 ou superior (ou o Maven integrado ao Eclipse)
- Opcional: MariaDB, apenas se for usar o perfil `mariadb`

## Como executar

Por padrão o sistema usa o banco **H2 gravado em arquivo** (pasta `dados/`), então não é preciso instalar nem configurar nada.

### Pelo terminal

```
mvn spring-boot:run
```

Depois acesse http://localhost:8080 no navegador.

Se a porta 8080 já estiver em uso (erro "Port 8080 was already in use"), execute em outra porta e acesse http://localhost:8081:

```
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

### Pelo Eclipse

1. `File > Import > Maven > Existing Maven Projects` e selecione a pasta do projeto.
2. Aguarde o Maven baixar as dependências.
3. Clique com o botão direito em `MegaFilmesApplication.java` e escolha `Run As > Java Application`.
4. Acesse http://localhost:8080.

O Tomcat já vem embutido no Spring Boot, não sendo necessário instalar um servidor à parte.

### Usando MariaDB

1. Crie o banco: `CREATE DATABASE megafilmes CHARACTER SET utf8mb4;`
2. Execute com o perfil `mariadb`, informando usuário e senha do banco:

```
DB_USER=root DB_PASSWORD=suasenha mvn spring-boot:run -Dspring-boot.run.profiles=mariadb
```

As tabelas são criadas automaticamente na primeira execução.

## Usuários de demonstração

Criados automaticamente quando o banco está vazio:

| Usuário | Senha | Perfil | Permissões |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Tudo: catálogo, exclusões e relatórios |
| `atendente` | `atend123` | Atendente | Clientes e locações (sem excluir, sem relatórios) |

Essas credenciais são apenas para demonstração local. Em um ambiente real, devem ser trocadas.

## Funcionalidades

- **Autenticação e autorização** por perfil (ADMIN e ATENDENTE), com senhas em BCrypt.
- **Filmes:** cadastro, edição, exclusão e busca por título ou gênero; controle de cópias disponíveis.
- **Clientes:** cadastro, edição, exclusão e busca por nome; CPF único e validado.
- **Locações (transações):** locar um filme (valor calculado pela diária e pelos dias, estoque reduzido) e devolver (multa de 50% da diária por dia de atraso, estoque restaurado).
- **Consultas:** locações por situação (abertas, devolvidas) e locações em atraso.
- **Relatórios (administrador):** filmes mais locados e faturamento por período.

## API REST

| Método e rota | Descrição | Perfil |
|---|---|---|
| `GET /api/filmes?titulo=&genero=` | Lista e busca filmes | Autenticado |
| `POST /api/filmes` | Cadastra filme | ADMIN |
| `PUT /api/filmes/{id}` | Atualiza filme | ADMIN |
| `DELETE /api/filmes/{id}` | Exclui filme | ADMIN |
| `GET /api/clientes?nome=` | Lista e busca clientes | Autenticado |
| `POST /api/clientes`, `PUT /api/clientes/{id}` | Cadastra e atualiza cliente | Autenticado |
| `DELETE /api/clientes/{id}` | Exclui cliente | ADMIN |
| `GET /api/locacoes?status=&clienteId=` | Lista locações | Autenticado |
| `GET /api/locacoes/atrasadas` | Locações abertas com prazo vencido | Autenticado |
| `POST /api/locacoes` | Registra locação (`clienteId`, `filmeId`, `dias`) | Autenticado |
| `POST /api/locacoes/{id}/devolucao` | Registra devolução e calcula multa | Autenticado |
| `GET /api/relatorios/mais-locados?limite=5` | Ranking de filmes | ADMIN |
| `GET /api/relatorios/faturamento?inicio=&fim=` | Faturamento do período (AAAA-MM-DD) | ADMIN |

Erros são devolvidos em JSON no formato `{"erro": "mensagem"}`.

## Testes automatizados

```
mvn test
```

Cobrem as regras de locação e devolução (valor, estoque, prazo, multa por atraso, devolução duplicada) e a autorização da API por perfil.

## Estrutura do projeto

```
src/main/java/br/uern/megafilmes/
  aplicacao/        controllers REST, tratamento de erros e segurança
  negocio/          regras de negócio (services) e exceções
  persistencia/     entidades JPA e repositórios Spring Data
src/main/resources/
  application.yml           configuração padrão (H2)
  application-mariadb.yml   perfil MariaDB
  static/                   front-end (HTML, CSS e JavaScript)
src/test/java/              testes automatizados
docs/ESTUDO_DE_CASO.md      cenário, camadas e casos de uso
```
