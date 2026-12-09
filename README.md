<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="docs/assets/banner-light.svg">
  <img alt="Algor (antigo PROBEND) — Plataforma Full-Stack de Matemática e Algoritmos" src="docs/assets/banner-dark.svg" width="100%">
</picture>

<br><br>

![Java 21](https://img.shields.io/badge/Java%2021-151b23?style=for-the-badge&logo=openjdk&logoColor=f59e0b)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot%203-151b23?style=for-the-badge&logo=springboot&logoColor=6DB33F)
![Angular](https://img.shields.io/badge/Angular-151b23?style=for-the-badge&logo=angular&logoColor=DD0031)
![MySQL 8](https://img.shields.io/badge/MySQL%208.0-151b23?style=for-the-badge&logo=mysql&logoColor=38bdf8)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-151b23?style=for-the-badge&logo=rabbitmq&logoColor=FF6600)
![MinIO S3](https://img.shields.io/badge/MinIO%20S3-151b23?style=for-the-badge&logo=minio&logoColor=C42C23)
![Docker](https://img.shields.io/badge/Docker-151b23?style=for-the-badge&logo=docker&logoColor=2496ED)

[Kanban & Backlog](https://github.com/users/jalvmiller/projects/3/views/1) ·
[Destaques Técnicos](#destaques-de-engenharia) ·
[Arquitetura](#fluxo-arquitetural) ·
[Como Executar](#como-executar) ·
[Decisões](#decisoes-de-arquitetura)

</div>

## ✨Principais Funcionalidades

- **Questões & Resoluções:** Criação, edição, filtros profundos, upvotes, anexos em PDF, marcação de resolução aceita e renderização de LaTeX e código.
- **Assistente de IA (Gemini):** Sugestão e geração estruturada de questões com formatação matemática automática e validação de contrato.
- **Trilhas de Aprendizagem:** Catálogo de trilhas com HUD de acompanhamento ativo, cálculo automático de progresso e navegação contextual entre questões.
- **Repositórios & Grupos de Estudo:** Repositórios públicos/privados de questões e trilhas, grupos colaborativos com convite por código e acompanhamento de progresso.
- **Discussões & Perfil:** Comentários aninhados em árvore (estilo Reddit) com editor multimodal, histórico de atividades e perfil com avatar.

## Login Default para Demonstração

> A aplicação inclui um Login Default em **Modo Visitante** para testes.

## 🛠️ Stack

### Backend & APIs

![Java](https://img.shields.io/badge/-Java%2021-007396?style=flat-square&logo=openjdk&logoColor=white) **Java 21 & Spring Boot 3** — API RESTful, Java Records e `HttpClient` nativo  
![Spring Security](https://img.shields.io/badge/-Spring%20Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white) **Spring Security & JWT** — Autenticação _stateless_ via Cookies `HttpOnly` + proteção CSRF  
![Hibernate](https://img.shields.io/badge/-Spring%20Data%20JPA-59666C?style=flat-square&logo=hibernate&logoColor=white) **Spring Data JPA & Hibernate** — ORM com `@EntityGraph`, `@Formula` e validação estrita de schema  
![MySQL](https://img.shields.io/badge/-MySQL%208.0-4479A1?style=flat-square&logo=mysql&logoColor=white) **MySQL 8.0** + ![Flyway](https://img.shields.io/badge/-Flyway-CC0200?style=flat-square&logo=flyway&logoColor=white) **Flyway** — Persistência relacional e migrations versionadas (`V1`–`V11`)  
![Swagger](https://img.shields.io/badge/-OpenAPI%20%2F%20Swagger-85EA2D?style=flat-square&logo=swagger&logoColor=black) **Springdoc OpenAPI** — Documentação interativa das rotas REST  
![JUnit5](https://img.shields.io/badge/-JUnit%205%20%2B%20Mockito-25A162?style=flat-square&logo=junit5&logoColor=white) **JUnit 5, Mockito & MockMvc** — Testes unitários de regras de negócio e contratos web

### Mensageria, Storage, Cache & IA

![RabbitMQ](https://img.shields.io/badge/-RabbitMQ-FF6600?style=flat-square&logo=rabbitmq&logoColor=white) **RabbitMQ & Spring AMQP** — Filas duráveis, retries exponenciais e DLQ  
![MinIO](https://img.shields.io/badge/-MinIO%20%2F%20S3-C42C23?style=flat-square&logo=minio&logoColor=white) **MinIO + AWS S3 SDK** — Armazenamento de objetos compatível com S3 (imagens, avatares e PDFs)  
![Redis](https://img.shields.io/badge/-Redis-DC382D?style=flat-square&logo=redis&logoColor=white) **Redis** — Camada de cache em memória  
![Gemini](https://img.shields.io/badge/-Google%20Gemini-4285F4?style=flat-square&logo=googlegemini&logoColor=white) **Google Gemini API** — Geração assistida de questões com Structured Outputs e guardrails  
![Mailpit](https://img.shields.io/badge/-Spring%20Mail%20%2B%20Mailpit-00828A?style=flat-square&logo=mail.ru&logoColor=white) **Mailpit** — Captura local de e-mails para validação do fluxo assíncrono

### Frontend & Interface

![Angular](https://img.shields.io/badge/-Angular-DD0031?style=flat-square&logo=angular&logoColor=white) **Angular & TypeScript** — SPA modular com componentes standalone, guards e interceptors HTTP  
![RxJS](https://img.shields.io/badge/-RxJS-B7178C?style=flat-square&logo=reactivex&logoColor=white) **RxJS** — Estado reativo, busca debounced e comunicação HTTP  
![KaTeX](https://img.shields.io/badge/-KaTeX%20%2B%20MathLive-000000?style=flat-square&logo=latex&logoColor=white) **KaTeX & MathLive** — Digitação assistida e renderização de equações em LaTeX  
![PrismJS](https://img.shields.io/badge/-PrismJS-2D79C7?style=flat-square&logo=javascript&logoColor=white) **PrismJS** — Realce de sintaxe de código multi-linguagem

## 🔎 Fluxo para a criação de uma Questão (POST)

```mermaid
sequenceDiagram
    autonumber
    actor Cliente as Frontend (Angular)
    participant API as Backend (Spring Boot + JWT/CSRF)
    participant Gemini as Gemini AI API
    participant MinIO as MinIO (S3 Storage)
    participant DB as MySQL 8 (Flyway)
    participant Queue as RabbitMQ (AMQP + DLQ)
    participant Mail as Mailpit / SMTP

    Cliente->>API: POST /api/questoes (Cookie HttpOnly + X-XSRF-TOKEN)
    Note over API: JwtAuthenticationFilter valida sessão stateless

    opt Geração/Sugestão com IA
        API->>Gemini: generateContent (responseSchema JSON)
        Gemini-->>API: JSON estruturado
        Note over API: Guardrail: parse -> IaQuestaoGeradaDto + Bean Validation
    end

    opt Upload de Imagem ou PDF
        API->>MinIO: PutObject (AWS S3 SDK)
        MinIO-->>API: Object Key (UUID)
    end

    API->>DB: Persiste entidade validada
    API->>Queue: Publica evento assíncrono na fila durável
    API-->>Cliente: HTTP 201 Created (QuestaoResponse DTO)

    par Processamento Assíncrono (Com Retry & DLQ)
        Queue->>API: Listener consome evento
        API->>Mail: Dispara e-mail de notificação
    end
```

---

## 🚀 Como Executar Localmente

**Pré-requisitos:** Docker e Docker Compose instalados.

### ⚡ 1. Modo Híbrido (Para Desenvolvimento)

Sobe a infraestrutura no Docker (MySQL, Redis, RabbitMQ, MinIO e Mailpit) e executa Backend e Frontend localmente com hot-reload:

```bash
# 1. Copie as variáveis de ambiente
cp .env.example .env

# 2. Suba a infraestrutura
docker compose --profile infra up -d

# 3. Em um terminal, inicie o Backend (profile 'dev'):
cd backend
./mvnw spring-boot:run

# 4. Em outro terminal, inicie o Frontend (Angular):
cd frontend
npm install
npm start
```

### 🐳 2. Modo Full Stack (Mais Conveniente para Testes, Com Tudo Em Containers)

Executa infraestrutura + builds _multi-stage_ do Backend e Frontend (Nginx):

```bash
cp .env.example .env
docker compose --profile full up -d --build
```

_(Em ambientes como EC2, basta definir `COMPOSE_PROFILES=full` no `.env` e rodar `docker compose up -d`)._

### 🧪 Executando os Testes Automatizados

```bash
cd backend
./mvnw test
```

### 🌐 Painéis e Serviços Locais

| Serviço                         |      Porta      | URL de Acesso                                                                               | Credenciais Padrão                  |
| :------------------------------ | :-------------: | :------------------------------------------------------------------------------------------ | :---------------------------------- |
| **Frontend App (Dev / Docker)** | `4200` / `8081` | [localhost:4200](http://localhost:4200) / [localhost:8081](http://localhost:8081)           | _Modo visitante ou cadastro_        |
| **Backend API & Swagger UI**    |     `8080`      | [localhost:8080/api/swagger-ui/index.html](http://localhost:8080/api/swagger-ui/index.html) | _Acesso público_                    |
| **MinIO Console**               |     `9001`      | [localhost:9001](http://localhost:9001)                                                     | `minioadmin` / `minioadminpassword` |
| **RabbitMQ Management**         |     `15672`     | [localhost:15672](http://localhost:15672)                                                   | `guest` / `guest`                   |
| **Mailpit Web UI**              |     `8025`      | [localhost:8025](http://localhost:8025)                                                     | _Sem autenticação_                  |

---

## 📁 Estrutura de Diretórios

```text
PROBEND/
├── backend/                          # API REST em Java 21 + Spring Boot 3
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/br/com/joaomu/
│   │   │   │   ├── config/           # MinIO (S3), RabbitMQ, CORS, Seeder e OpenAPI
│   │   │   │   ├── controller/       # Controllers por domínio (auth, comunidade, midia, questao, resolucao, trilha, usuario)
│   │   │   │   ├── dto/              # Records de Request/Response e eventos com validação
│   │   │   │   ├── entity/           # Entidades JPA organizadas por domínio
│   │   │   │   ├── listener/         # Consumidores AMQP (RabbitMQ)
│   │   │   │   ├── repository/       # Repositórios Spring Data JPA (@EntityGraph)
│   │   │   │   ├── security/         # Filtros JWT, Cookies HttpOnly e SecurityConfig
│   │   │   │   └── service/          # Regras de negócio, integrações (Gemini/S3) e base comum
│   │   │   └── resources/
│   │   │       ├── db/migration/     # Migrations Flyway (V1__ até V11__)
│   │   │       └── application*.properties
│   │   └── test/                     # Testes unitários (JUnit 5 + Mockito) e web (MockMvc)
│   ├── Dockerfile                    # Multi-stage build (JDK -> JRE enxuto)
│   └── pom.xml
│
├── frontend/                         # SPA em Angular + TypeScript
│   ├── src/app/
│   │   ├── components/               # Editor multimodal, modais, cards, HUD de trilha, upload PDF
│   │   ├── directives/               # Diretivas customizadas (KaTeX / Markdown)
│   │   ├── guards/                   # Proteção de rotas autenticadas
│   │   ├── interceptors/             # Injeção automática de credenciais e X-XSRF-TOKEN
│   │   ├── models/                   # Contratos TypeScript espelhando os DTOs
│   │   ├── pages/                    # dashboard, questao-detalhes, questao-form, trilhas-catalogo, trilha-form, perfil, configuracoes, login, register
│   │   └── services/                 # Serviços HTTP reativos
│   ├── Dockerfile                    # Multi-stage build com Nginx
│   └── package.json
│
├── docker-compose.yml                # Orquestração com profiles (infra / full)
├── .env.example                      # Template de variáveis de ambiente
└── README.md
```

<a id="decisoes-de-arquitetura"></a>

## 🧭 Decisões de Arquitetura

- **Java 21 & Spring Boot 3:** Escolhidos devido a minha maior familiarização com Java, e Spring Boot é um framework amplamente usado para essa linguagem.
- **JWT em Cookies `HttpOnly` + CSRF:** Quando comecei o projeto, e passei ele do terminal para uma página Web. Fiz uso do armazenamento do `localStorage`. Usar tokens com HttpOnly e CSRF, foi o avanço necessário para mitigar ataques como o do XSS.
- **MySQL 8.0 + Flyway (`ddl-auto=validate`):** Permite que seja guardado um histórico de mudanças do Banco de Dados, extremamente útil.
- **Guardrails na Integração com IA (Gemini):** Uso de _Structured Outputs_ no payload da API somado à desserialização estrita em DTO (`IaQuestaoGeradaDto`) e validação de domínio, evitando alucinações da IA ou _Mass Assignment_ direto em entidades JPA.
- **RabbitMQ com Retries e DLQ:** Envio de e-mails desacoplado do ciclo síncrono HTTP para eliminar latência de I/O externo e evitar falhas em cascata caso o servidor SMTP esteja indisponível.
- **MinIO (AWS S3 SDK):** Armazenamento de imagens e PDFs fora do banco relacional, mantendo a aplicação pronta para migrar para AWS S3 apenas trocando variáveis de ambiente.
- **Angular + KaTeX/MathLive + PrismJS:** Frontend componentizado e fortemente tipado que entrega uma experiência técnica voltada para matemática e programação, com separação clara entre componentes de apresentação, serviços e interceptors.
