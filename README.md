# 📚 LiterAlura - Challenge Alura & ONE

Este é o projeto de conclusão do desafio de programação do programa **Oracle Next Education (ONE)** em parceria com a **Alura**. O objetivo é desenvolver um catálogo de livros que consome a API Gutendex, realiza a persistência em um banco de dados relacional e oferece ferramentas de análise de dados sobre livros e autores.

## 🚀 Funcionalidades
* Interface via console interativa e resiliente a erros.
* Busca de livros pelo título com consumo da API externa (Gutendex).
* Persistência de dados (Livros e Autores) no banco de dados PostgreSQL.
* Filtros inteligentes:
  * Listagem de livros e autores registrados no banco.
  * Identificação de autores vivos em determinados anos.
  * Filtragem de livros por idioma com contador estatístico.
* **Estatísticas Avançadas:** Cálculo de média, máximo, mínimo e quantidade de downloads utilizando Java Streams.

## 🛠️ Tecnologias Utilizadas
* **Java 17** (LTS)
* **Spring Boot 3.5.11** (Framework para Java)
* **Spring Data JPA** (Persistência de dados)
* **PostgreSQL** (Banco de dados relacional)
* **Jackson** (Para manipulação e conversão de JSON)
* **Maven** (Gerenciador de dependências)

## 💻 Exemplo de Funcionamento
Abaixo, uma simulação de como o programa interage no terminal:

```text
***************************************************
LITERALURA - CATÁLOGO DE LIVROS

1 - Buscar livro pelo título
2 - Listar livros registrados
3 - Listar autores registrados
4 - Listar autores vivos em um determinado ano
5 - Listar livros em um determinado idioma
0 - Sair
***************************************************
Escolha uma opção:
2

----- LIVROS REGISTRADOS -----
Título: Dracula | Autor: Stoker, Bram | Idioma: en | Downloads: 31767
Título: A History of Witchcraft in England | Autor: Notestein, Wallace | Idioma: en | Downloads: 2265

----- ESTATÍSTICAS DE DOWNLOADS -----
Média de downloads: 17016,00
Máximo de downloads: 31767
Mínimo de downloads: 2265
Quantidade de livros avaliados: 2
-------------------------------------
```
## 📋 Como rodar o projeto
1. **Clone este repositório.**
2. **Certifique-se de ter o Java 17 instalado.**
3. **Configure o PostgreSQL** no arquivo `application.properties` com as suas credenciais:
   * `spring.datasource.url=jdbc:postgresql://localhost:5432/literalura`
   * `spring.datasource.username=seu_usuario`
   * `spring.datasource.password=sua_senha`
4. **Execute a classe** `LiteraluraApplication`.
5. **Diferencial de robustez:** O programa trata erros de digitação (como letras em campos numéricos ou pontuação inesperada), garantindo que a aplicação não feche inesperadamente e retorne ao menu principal.