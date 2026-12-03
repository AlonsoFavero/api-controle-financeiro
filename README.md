# 💰 API de Controle Financeiro

**Uma API REST para gerenciamento de finanças pessoais, desenvolvida com Java e Spring Boot.**

Projeto Backend desenvolvido com foco em boas práticas de desenvolvimento, organização em camadas, segurança, autenticação e persistência de dados.

A aplicação permite que usuários gerenciem suas receitas, despesas e categorias, além de acompanharem sua situação financeira por meio de um resumo consolidado.

---

## 🎯 Sobre o projeto

A API de Controle Financeiro foi desenvolvida para oferecer uma solução de gerenciamento financeiro pessoal, permitindo organizar movimentações financeiras de maneira estruturada e segura.

O projeto foi construído aplicando conceitos importantes do desenvolvimento Backend com Java, incluindo construção de APIs REST, autenticação baseada em tokens JWT, validação de dados, relacionamento entre entidades e testes automatizados.

Um dos principais objetivos é garantir que cada usuário tenha acesso somente às suas próprias informações financeiras.

## 🚀 Demonstração do Projeto

- **API online (Render):** https://api-controle-financeiro-1.onrender.com
- **Documentação Swagger:** https://api-controle-financeiro-1.onrender.com/swagger-ui/index.html
- **Código-fonte:** https://github.com/AlonsoFavero/api-controle-financeiro

> Observação: A API está hospedada no plano gratuito do Render e pode levar alguns instantes para responder na primeira requisição.

## 🚀 Funcionalidades

### 👤 Usuários e autenticação
- Cadastro de usuários.
- Autenticação com Spring Security.
- Geração e validação de tokens JWT.
- Proteção de endpoints.
- Controle de acesso aos dados por usuário autenticado.

### 💵 Receitas
- Cadastro de receitas.
- Consulta de receitas.
- Atualização de informações.
- Exclusão de registros.
- Consulta por período.

### 💳 Despesas
- Cadastro de despesas.
- Associação com categorias.
- Consulta, atualização e exclusão.
- Filtros por categoria, período e faixa de valores.
- Paginação e ordenação dos resultados.

### 🗂️ Categorias
- Cadastro de categorias.
- Consulta e gerenciamento.
- Associação das categorias aos usuários.
- Controle de propriedade dos registros.

### 📊 Resumo financeiro
- Consulta do total de receitas.
- Consulta do total de despesas.
- Cálculo do saldo financeiro.
- Consulta por intervalo de datas.

## 🛠️ Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| Java 21 | Linguagem principal |
| Spring Boot | Estrutura da aplicação |
| Spring Web | Construção da API REST |
| Spring Security | Segurança e autenticação |
| JWT | Autenticação baseada em tokens |
| Spring Data JPA | Persistência de dados |
| Hibernate | Mapeamento objeto-relacional |
| Gradle | Gerenciamento de dependências e build |
| JUnit 5 | Testes automatizados |
| MockMvc | Testes dos endpoints HTTP |
| Swagger / OpenAPI | Documentação da API |

## 🏗️ Arquitetura e organização

![Arquitetura da API](docs/arquitetura.png)

O projeto utiliza uma estrutura organizada em camadas, separando as responsabilidades da aplicação.

```text
src/main/java/com/example/apicontrolefinanceiro
│
├── config
├── controller
├── dto
├── exception
├── model
├── repository
├── security
└── service
```

**Responsabilidades das camadas:**

- **Controller:** recebe e responde às requisições HTTP.
- **Service:** concentra as regras de negócio.
- **Repository:** realiza operações de persistência.
- **Model:** representa as entidades do domínio.
- **DTO:** controla os dados recebidos e enviados pela API.
- **Security:** concentra os mecanismos de autenticação e proteção.
- **Config:** configura os componentes da aplicação.
- **Exception:** organiza o tratamento de exceções.

## 🔐 Segurança

A aplicação utiliza Spring Security e JWT para proteger os recursos da API.

Entre os mecanismos implementados estão:

- Autenticação por token.
- Proteção de endpoints.
- Identificação do usuário autenticado.
- Isolamento dos dados financeiros por proprietário.
- Validação da propriedade de categorias utilizadas nas despesas.

## 🧪 Testes automatizados

O projeto possui testes automatizados utilizando JUnit 5 e MockMvc.

Os testes verificam funcionalidades como:

- Cadastro e gerenciamento de registros.
- Respostas HTTP dos endpoints.
- Validação de dados.
- Autenticação e autorização.
- Isolamento de informações entre usuários.
- Consultas e filtros financeiros.

**Última execução geral: 70 testes aprovados.**

Para executar os testes:

```bash
./gradlew test
```

## ⚙️ Como executar o projeto

### Pré-requisitos

- Java 21 ou superior.
- Git.
- Gradle Wrapper (já incluído no projeto).

### 1. Clone o repositório

```bash
git clone https://github.com/AlonsoFavero/api-controle-financeiro.git
```

### 2. Acesse a pasta

```bash
cd api-controle-financeiro
```

### 3. Configure a chave JWT

Defina a variável de ambiente `JWT_SECRET` com uma chave segura, conforme a configuração da aplicação.

Exemplo no Linux:

```bash
export JWT_SECRET=$(openssl rand -base64 32)
```

### 4. Execute os testes

```bash
./gradlew test
```

### 5. Inicie a aplicação

```bash
./gradlew bootRun
```

## 📚 Documentação da API

A aplicação utiliza Swagger / OpenAPI para documentação e visualização dos endpoints.

Após iniciar a aplicação, consulte:

```text
http://localhost:8080/swagger-ui/index.html
```

## 🎓 Objetivo e aprendizado

Este projeto faz parte da minha jornada de formação em Análise e Desenvolvimento de Sistemas, com foco no desenvolvimento Backend utilizando Java.

Durante o desenvolvimento, trabalhei com conceitos fundamentais para aplicações Backend, como:

- Desenvolvimento de APIs REST.
- Programação orientada a objetos.
- Arquitetura em camadas.
- Persistência e relacionamento entre entidades.
- Autenticação e autorização.
- Segurança de aplicações.
- Testes automatizados.
- Controle de versão com Git.

O objetivo é consolidar conhecimentos e desenvolver soluções cada vez mais próximas das necessidades do mercado.

## 👨‍💻 Autor

**Alonso Favero Filho**

Estudante de Análise e Desenvolvimento de Sistemas | Desenvolvedor Backend Java em formação.

- GitHub: [Alonso Favero Filho](https://github.com/AlonsoFavero)
- LinkedIn: [Alonso Favero Filho](https://www.linkedin.com/in/alonso-favero-filho-00a7163aa/)

---

⭐ Se este projeto foi útil ou interessante, considere deixar uma estrela no repositório!