# FinanceFlow 💸

Sistema financeiro pessoal **full stack** para controle de receitas, despesas e acompanhamento da
situação financeira através de dashboards interativos.

Projeto de portfólio construído com **Java 21 + Spring Boot 3** no backend e **React + TypeScript**
no frontend, seguindo boas práticas de arquitetura em camadas, Clean Code e SOLID.

---

## ✨ Funcionalidades

### Autenticação
- Cadastro, login e logout
- JWT com **refresh token** rotacionado (15 min / 7 dias)
- Senhas criptografadas com **BCrypt**
- **Rate limiting** nas rotas de login

### Gestão financeira
- CRUD completo de **receitas** e **despesas**
- **Categorias** padrão e personalizadas (bloqueio de exclusão quando em uso)
- Busca por descrição, categoria, faixa de valor e período
- Paginação e ordenação por data/valor
- **Isolamento por usuário** — cada usuário enxerga apenas seus dados

### Dashboard
- Cards: saldo atual, receitas, despesas e economia do período
- Métricas: média de gastos mensais, maior categoria de gasto/receita, total de transações
- Gráficos: pizza (gastos por categoria), linha (receitas × despesas), linha (evolução do saldo),
  barras (gastos mensais) e barras (receitas por categoria)
- Filtros de período: hoje, semana, mês, ano, últimos 30 dias, 12 meses ou personalizado
- Últimas movimentações em tabela

### Importação / Exportação
- Importação de **CSV** com pré-visualização, validação de linhas e relatório
- Exportação de receitas/despesas para **Excel (.xlsx)**
- Exportação do dashboard em **PDF**

### Perfil
- Alterar nome, e-mail e senha
- Foto de perfil (avatar via Base64)
- Exclusão de conta

---

## 🛠️ Stack

### Backend
| Tecnologia | Uso |
|---|---|
| Java 21 | Linguagem |
| Spring Boot 3.3 | Framework |
| Spring Security + JWT (jjwt 0.12) | Autenticação |
| Spring Data JPA / Hibernate | Persistência |
| MySQL 8 | Banco de dados |
| Flyway | Migrations |
| Bean Validation | Validação |
| MapStruct | Mapeamento DTO/Entity |
| Lombok | Redução de boilerplate |
| Swagger (springdoc-openapi) | Documentação da API |
| Apache POI / OpenPDF | Excel / PDF |
| Docker + Docker Compose | Deploy |

### Frontend
| Tecnologia | Uso |
|---|---|
| React 19 + Vite + TypeScript | Framework |
| React Router | Navegação |
| Axios | Requisições HTTP + interceptors de JWT/refresh |
| React Hook Form | Formulários |
| Tailwind CSS 4 | Estilização (tema claro/escuro) |
| Recharts | Gráficos |
| Lucide Icons | Ícones |

---

## 🏗️ Arquitetura

```
┌─────────────┐   HTTPS/JSON   ┌──────────────┐   JPA   ┌────────┐
│   React     │ ─────────────▶ │ Spring Boot  │ ──────▶ │ MySQL  │
│  (Vite, 5173)│ ◀───────────── │  (8080)      │         │  (3306)│
└─────────────┘   JWT Bearer   └──────────────┘         └────────┘
```

Backend organizado em camadas: `controller` → `service` → `repository`, com `dto`, `mapper`,
`security`, `config`, `exception` e `validation`. Nenhuma `Entity` é exposta diretamente na API —
tudo passa por DTOs. Erros tratados globalmente via `@ControllerAdvice`.

### Estrutura de pastas

```
Java_Bank/
├── backend/
│   ├── src/main/java/com/financeflow/backend/
│   │   ├── controller/     # Endpoints REST (ResponseEntity)
│   │   ├── service/        # Regras de negócio
│   │   ├── repository/     # Spring Data JPA + Specifications
│   │   ├── entity/         # Entidades JPA
│   │   ├── dto/            # Request/Response DTOs
│   │   ├── mapper/         # MapStruct
│   │   ├── config/         # Segurança, OpenAPI, WebMvc
│   │   ├── security/       # JWT, filtros, rate limiting
│   │   ├── exception/      # Tratamento global de erros
│   │   └── util/
│   └── src/main/resources/
│       ├── db/migration/   # Flyway migrations
│       └── application.yml
├── frontend/
│   └── src/
│       ├── components/     # Layout, UI, gráficos, modais
│       ├── context/        # Auth + Theme
│       ├── lib/            # Axios client, formatação
│       ├── pages/          # Login, Cadastro, Dashboard, Receitas, Despesas, Categorias, Perfil
│       └── types/          # Tipos TypeScript
└── docker-compose.yml
```

---

## 🚀 Como executar

### Opção 1 — Docker Compose (recomendado)

```bash
docker compose up --build
```

- Frontend: (adicione o serviço frontend ao `docker-compose.yml` se desejar)
- Backend: `http://localhost:8080` — Swagger em `http://localhost:8080/swagger-ui.html`
- Banco: `jdbc:mysql://localhost:3306/financeflow` (`root` / `root`)

### Opção 2 — Local

Pré-requisitos: Java 21, Maven 3.9+, Node 20+ e MySQL 8 rodando com usuário `root`/`root`.

```bash
# 1. Backend (porta 8080)
cd backend
mvn spring-boot:run

# 2. Frontend (porta 5173)
cd frontend
npm install
npm run dev
```

Abra `http://localhost:5173` e crie sua conta. Documentação da API:
`http://localhost:8080/swagger-ui.html`.

---

## 📋 Endpoints principais

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/register` | Cadastro |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/refresh` | Renovar tokens |
| POST | `/api/auth/logout` | Logout |
| GET | `/api/dashboard` | Dados consolidados do dashboard |
| GET/POST | `/api/receitas` | Listar/criar receitas |
| PUT/DELETE | `/api/receitas/{id}` | Atualizar/excluir receita |
| GET/POST | `/api/despesas` | Listar/criar despesas |
| PUT/DELETE | `/api/despesas/{id}` | Atualizar/excluir despesa |
| GET/POST | `/api/categories` | Listar/criar categorias |
| GET | `/api/categories/tipo/{tipo}` | Categorias por tipo |
| PUT/DELETE | `/api/categories/{id}` | Atualizar/excluir categoria |
| GET | `/api/users/profile` | Perfil do usuário |
| PUT | `/api/users/password` | Alterar senha |
| PUT | `/api/users/avatar` | Atualizar avatar |
| DELETE | `/api/users/account` | Excluir conta |
| POST | `/api/import-export/import/preview` | Pré-visualizar CSV |
| POST | `/api/import-export/import/commit` | Confirmar importação |
| GET | `/api/import-export/export/receitas` | Excel de receitas |
| GET | `/api/import-export/export/despesas` | Excel de despesas |
| GET | `/api/import-export/export/pdf` | PDF do dashboard |

---

## 🧩 Modelo de dados (ERD)

```
users (id, nome, email, senha, avatar_url, created_at)
categories (id, nome, tipo [RECEITA|DESPESA], user_id FK → users)
receitas (id, descricao, valor, data, categoria_id FK → categories, usuario_id FK → users)
despesas (id, descricao, valor, data, categoria_id FK → categories, usuario_id FK → users)
refresh_tokens (id, token, user_id FK → users, expiry_date)
audit_logs (id, user_id, acao, descricao, created_at)
```

Saldo = Σ receitas − Σ despesas (por usuário).

---

## 📸 Screenshots

Login 
<img width="1358" height="628" alt="login java" src="https://github.com/user-attachments/assets/4afff7bf-bad6-4c53-bfb2-264652d59c61" />

Dashboard
<img width="1360" height="637" alt="dash 2 java" src="https://github.com/user-attachments/assets/4acc0cb2-25b7-48bf-b265-35a7811e3dd1" />

Receitas/Despesas
<img width="1360" height="632" alt="receitas java" src="https://github.com/user-attachments/assets/ce769561-b3cf-47eb-b4a9-a2dd62fea866" />
<img width="1364" height="637" alt="despesas java" src="https://github.com/user-attachments/assets/30238312-3195-46df-8809-4b4ed1dc91e7" />

Perfil 
 <img width="1363" height="631" alt="perfil java" src="https://github.com/user-attachments/assets/ab872d35-d24a-452c-a78f-ce6ad45ecc79" />

---

## 🗺️ Roadmap

- [x] Autenticação com JWT + refresh token
- [x] CRUD de receitas, despesas e categorias
- [x] Dashboard com gráficos e filtros
- [x] Importação CSV e exportação Excel/PDF
- [x] Perfil com avatar e alteração de senha
- [x] Tema claro/escuro e responsividade
- [ ] Testes unitários e de integração (cobertura ≥ 80%)
- [ ] Serviço frontend no docker-compose (Nginx + build)
- [ ] Notificações e metas de economia
- [ ] Recorrência de transações (mensal, semanal)
- [ ] PWA / modo offline
- [ ] CI/CD com GitHub Actions

---

## ⚠️ Melhorias futuras

- Adicionar testes com JUnit 5 + Testcontainers e relatório de cobertura (JaCoCo)
- Tratar avatar com upload para storage (S3/Cloudinary) em vez de Base64
- Internacionalização (i18n)
- Cache do dashboard (Redis)
- Monitoramento com Actuator + Prometheus

---


> Projeto de estudo/portfólio — construído para demonstrar boas práticas de desenvolvimento
> full stack com Java/Spring Boot e React.
