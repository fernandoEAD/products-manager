# Aplicação Gerenciador de Produtos

Esta é uma aplicação full-stack desenvolvida para gerenciar produtos, compradores, pedidos, fornecedores e usuários. Ela é composta por um backend em Spring Boot e um frontend em Angular.

## Funcionalidades

- **Autenticação e Autorização de Usuários:** Acesso seguro à aplicação.
- **Gestão de Produtos:** Criar, ler, atualizar e excluir produtos.
- **Gestão de Compradores:** Gerenciar informações de compradores.
- **Gestão de Fornecedores:** Gerenciar detalhes de fornecedores.
- **Gestão de Pedidos:** Lidar com pedidos de produtos.
- **API RESTful:** O backend fornece uma API abrangente para interação de dados.
- **Frontend Responsivo:** Interface amigável construída com Angular.

## Tecnologias Utilizadas

### Backend

- **Java 17+**
- **Spring Boot 3.x:** Framework para construir aplicações robustas e prontas para produção.
- **Maven:** Gerenciamento de dependências e automação de build.
- **Spring Data JPA:** Para interação com o banco de dados.
- **Spring Security:** Para autenticação e autorização.
- **H2 Database:** Banco de dados em memória APENAS para testes.
- **PostgreSQL:** Banco de dados relacional para produção/desenvolvimento.
- **Lombok:** Reduz o código boilerplate.
- **Swagger/OpenAPI:** Documentação da API.

### Frontend

- **Angular 17+:** Framework frontend para construir Single Page Applications.
- **TypeScript:** Superset de JavaScript para desenvolvimento com tipagem segura.
- **HTML5 / CSS3 (SCSS):** Para estruturar e estilizar a aplicação.
- **Angular Material / Bootstrap (ou similar):** Para componentes de UI e estilização.

### Infraestrutura

- **Docker:** Plataforma de conteinerização.
- **Docker Compose:** Para definir e executar aplicações Docker multi-container.

## Primeiros Passos

Estas instruções ajudarão você a ter uma cópia do projeto funcionando em sua máquina local para fins de desenvolvimento e teste.

### Pré-requisitos

Antes de começar, certifique-se de ter o seguinte instalado:

- [Git](https://git-scm.com/book/en/v2/Getting-Started-Installing-Git)
- [Docker Desktop](https://www.docker.com/products/docker-desktop) (inclui Docker Engine e Docker Compose)

**Para desenvolvimento local (sem Docker):**

- [Node.js](https://nodejs.org/en/download/) (versão LTS recomendada) e npm/yarn/bun para executar o frontend
- [Java Development Kit (JDK) 17 ou superior](https://www.oracle.com/java/technologies/downloads/)
- [Maven](https://maven.apache.org/install.html)

### Instalação
1.  **Inicie o sistema**

    Isso construirá a imagem Docker do backend, front-end e banco de dados e iniciará os contêineres.

    **Rodar esse comando dentro da pasta raiz do projeto**
    ```bash
    docker compose up -d --build
    ```

    O backend estará acessível em `http://localhost:8080`. O front-end em `http://localhost:4200`.

    Para parar os serviços:

    ```bash
    docker compose down
    ```

## Documentação da API

Uma vez que o backend esteja em execução (via Docker ou localmente), você pode acessar a documentação da API (Swagger UI) em:

`http://localhost:8080/swagger-ui.html`
