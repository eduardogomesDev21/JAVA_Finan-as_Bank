# FinanceFlow — Frontend

Interface web do **FinanceFlow**, sistema de controle financeiro pessoal. Construída com
**React 19 + Vite + TypeScript + Tailwind CSS 4**.

## Funcionalidades

- Autenticação (login, cadastro, JWT + refresh token automático via interceptors do Axios)
- Dashboard com cards de KPIs, gráficos (Recharts) e tabela de movimentações
- CRUD de receitas e despesas com busca, filtros, ordenação e paginação
- Gestão de categorias padrão e personalizadas
- Perfil: avatar, nome/e-mail, senha e exclusão de conta
- Importação de CSV com pré-visualização e relatório
- Exportação em Excel e PDF
- Tema claro/escuro e layout responsivo (sidebar + topbar)

## Executar

```bash
npm install
npm run dev        # http://localhost:5173
```

A API é consumida em `http://localhost:8080/api` (altere via `VITE_API_URL`).

## Scripts

| Comando | Descrição |
|---|---|
| `npm run dev` | Servidor de desenvolvimento |
| `npm run build` | Compilação de produção (`tsc -b && vite build`) |
| `npm run preview` | Pré-visualizar o build |
| `npm run lint` | Lint (oxlint) |

## Estrutura

```
src/
├── components/   # Layout, UI kit, gráficos, modais
├── context/      # AuthContext e ThemeContext
├── lib/          # Cliente Axios + formatadores
├── pages/        # Páginas da aplicação
└── types/        # Tipos compartilhados com a API
```
