# Mega Filmes HD: Estudo de Caso

Disciplina: Desenvolvimento de Sistemas Corporativos (UERN, Sistemas para Internet, EaD)
Aluno: Yggor Patrício de Figueiredo Costa

## 1. Cenário da empresa fictícia

A **Mega Filmes HD** é uma locadora de filmes de médio porte que atende clientes por meio de balcão e mantém um catálogo de títulos em mídia física, com uma ou mais cópias de cada filme. Hoje o controle de estoque, de clientes e de locações é feito em planilhas, o que gera erros recorrentes: filmes alugados sem cópia disponível, devoluções atrasadas sem cobrança de multa e ausência de informação gerencial sobre quais títulos mais rendem.

O sistema proposto informatiza essas rotinas em uma aplicação web em Java, organizada na arquitetura de três camadas do padrão MVC:

| Camada MVC | Papel no sistema | Implementação |
|---|---|---|
| Modelo (persistência) | Entidades e acesso ao banco relacional | Entidades JPA e repositórios Spring Data |
| Controle (negócios) | Regras da locadora | Classes `Service` com transações |
| Visão (aplicação) | Interface e API | Controllers REST e front-end em HTML5, CSS3 e JavaScript |

Dois perfis de usuário utilizam o sistema: o **atendente**, que opera o balcão (clientes e locações), e o **administrador**, que também gerencia o catálogo, exclui registros e consulta relatórios gerenciais.

## 2. Proposta de desenvolvimento: estrutura em camadas

O projeto é uma aplicação Spring Boot gerenciada por Maven, executada no Tomcat embutido, com banco relacional (H2 no perfil padrão, MariaDB no perfil de produção).

**Camada de aplicação** (`br.uern.megafilmes.aplicacao`): controllers REST (`FilmeController`, `ClienteController`, `LocacaoController`, `RelatorioController`, `SessaoController`), tratamento centralizado de erros (`TratadorDeErros`) e configuração de segurança (`SecurityConfig`). O front-end estático (`src/main/resources/static`) consome a API por `fetch`.

**Camada de negócios** (`br.uern.megafilmes.negocio`): `FilmeService`, `ClienteService`, `LocacaoService` e `RelatorioService`. É onde ficam as regras, por exemplo: só é possível alugar um filme com cópia disponível, a locação dura de 1 a 30 dias e a devolução em atraso gera multa. Os métodos que alteram dados são transacionais.

**Camada de persistência** (`br.uern.megafilmes.persistencia`): entidades `Filme`, `Cliente`, `Locacao` e `Usuario`, e os repositórios Spring Data JPA correspondentes. O relacionamento é: uma `Locacao` pertence a um `Cliente` e a um `Filme`.

## 3. Transações da empresa e caso de uso

Principais transações:

1. **Cadastrar e manter filmes** (administrador): título, gênero, ano, valor da diária e número de cópias.
2. **Cadastrar e manter clientes** (atendente e administrador): nome, CPF (único), e-mail e telefone.
3. **Locar um filme**: registra a locação, calcula o valor e reduz o estoque disponível.
4. **Devolver um filme**: encerra a locação, calcula a multa por atraso e devolve a cópia ao estoque.
5. **Consultas**: filmes por título ou gênero, clientes por nome, locações por situação e locações em atraso.
6. **Relatórios** (administrador): filmes mais locados e faturamento por período.

### Caso de uso UC-03: Locar um filme

- **Ator principal:** atendente.
- **Pré-condições:** atendente autenticado; cliente cadastrado; filme com ao menos uma cópia disponível.
- **Fluxo principal:**
  1. O atendente abre a aba "Locações".
  2. Seleciona o cliente e o filme e informa o número de dias (1 a 30).
  3. O sistema valida os dados e confirma que há cópia disponível.
  4. O sistema calcula o valor total (diária multiplicada pelos dias) e a data prevista de devolução.
  5. O sistema registra a locação como ABERTA, reduz em uma unidade as cópias disponíveis e exibe a confirmação com o total e o prazo.
- **Fluxos alternativos:**
  - 3a. Não há cópia disponível: o sistema recusa a locação e informa o motivo.
  - 3b. Número de dias fora do intervalo permitido: o sistema recusa e informa a regra.
- **Pós-condição:** locação aberta e estoque atualizado.

### Caso de uso UC-04: Devolver um filme

- **Ator principal:** atendente.
- **Pré-condição:** existe uma locação ABERTA.
- **Fluxo principal:** o atendente localiza a locação, aciona "Devolver"; o sistema compara a data atual com a data prevista, calcula a multa (50% da diária por dia de atraso, ou zero se no prazo), marca a locação como DEVOLVIDA, devolve a cópia ao estoque e informa o valor da multa.
- **Fluxo alternativo:** a locação já foi devolvida; o sistema recusa a operação.

## Requisitos mínimos do enunciado e onde são atendidos

| Requisito | Atendimento |
|---|---|
| Autenticação e autorização | Login por formulário com senhas em BCrypt e perfis ADMIN e ATENDENTE (`SecurityConfig`) |
| Transações da empresa | Locação e devolução em `LocacaoService` |
| Persistência | JPA/Hibernate com H2 ou MariaDB |
| Consultas | Filtros por título, gênero, nome, situação e atrasos |
| Relatórios | Filmes mais locados e faturamento por período (`RelatorioService`) |
