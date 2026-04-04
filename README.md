# ShoppingCart

A full-stack e-commerce application migrated from ASP.NET MVC 5 / .NET Framework 4.5 to a modern stack: **Spring Boot 3** on the backend and **React 18** on the frontend, backed by **PostgreSQL**.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21, Spring Boot 3.4, Spring JDBC (raw SQL, no JPA), Flyway, JWT auth |
| Frontend | React 18, TypeScript, Vite, Tailwind CSS 4, TanStack Query, Zustand, React Router 7 |
| Database | PostgreSQL 16 |
| Infra | Docker, Docker Compose, GitHub Actions CI |

---

## Project Structure

```
ShoppingCart/
├── backend/          # Spring Boot API
│   ├── src/main/java/com/shoppingcart/
│   │   ├── aspect/       # AOP audit logging
│   │   ├── config/       # Security, JWT, filters (rate limiting, CSP headers)
│   │   ├── controller/   # REST controllers (public + admin)
│   │   ├── dto/          # Request / response DTOs
│   │   ├── mapper/       # JDBC RowMappers
│   │   ├── model/        # Domain models
│   │   ├── repository/   # JDBC repositories (raw SQL)
│   │   └── service/      # Business logic
│   └── src/test/java/com/shoppingcart/
│       ├── config/       # Filter tests
│       ├── controller/   # Integration tests (Testcontainers)
│       ├── dto/response/ # DTO tests
│       └── service/      # Unit tests
├── frontend/         # React SPA
│   ├── src/
│   │   ├── api/          # Axios API clients
│   │   ├── components/   # Reusable UI + layout components
│   │   ├── pages/        # Route-level page components
│   │   └── store/        # Zustand auth + cart stores
│   └── e2e/              # Playwright end-to-end tests
├── MIGRATION_PLAN.md # Original migration plan and rationale
└── DEPLOYMENT.md     # Deployment guide and environment variables
```

---

## Getting Started

### Prerequisites

- Java 21+
- Node.js 22+
- Docker & Docker Compose

### Run with Docker Compose

```bash
# Start all services (PostgreSQL + backend + frontend)
docker compose up --build

# Include MailHog for local email testing
docker compose --profile dev up --build
```

The app will be available at **http://localhost:5173** (frontend) and **http://localhost:8081** (API).

> **Note:** The `dev` Spring profile is always active. On first startup Flyway automatically applies the schema (`V1`) and seed data (`V2`), so the database is ready to use immediately.

### Run locally (without Docker)

**Backend:**
```bash
cd backend
# Requires a running PostgreSQL instance — see DEPLOYMENT.md for env vars
./gradlew bootRun
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

---

## Running Tests

**Backend unit tests:**
```bash
cd backend
./gradlew test
```

**Backend integration tests** (requires Docker for Testcontainers):
```bash
cd backend
./gradlew integrationTest
```

**Frontend unit tests:**
```bash
cd frontend
npm test
```

**Frontend end-to-end tests** (requires a running app):
```bash
cd frontend
npm run test:e2e
```

**Coverage report** (generated at `backend/build/reports/jacoco/test/html/index.html`):
```bash
cd backend
./gradlew jacocoTestReport
```

---

## Seed Data

The `dev` profile seeds the database with realistic test data on first startup.

**Users:**

| Username | Password | Role |
|----------|----------|------|
| `admin` | `admin123` | Admin (full admin panel access) |
| `alice` | `alice123` | Standard user |
| `bob` | `password123` | Wholesale user (lower prices) |

**Included data:** 15 products across Electronics, Clothing, and Books · dual pricing (Standard / Wholesale) · 4 products on an active 20% sale · 12 reviews · 3 orders in different statuses · carousel banners · hierarchical navigation menus.

> To reset the database to a clean seed state: `docker compose down -v && docker compose up --build`

---

## Features

- Product catalogue with categories, search, and pagination
- Shopping cart with stock validation
- Checkout and order history
- User registration, login, and profile management
- Product reviews with star ratings
- Admin panel: products, orders, users, categories, menus, carousel, sales, roles, audit log
- JWT authentication (httpOnly cookie + Bearer token fallback)
- Rate limiting on auth endpoints (20 req/IP/min)
- Async order confirmation emails (Thymeleaf templates, MailHog in dev)
- Dynamic navbar menus and homepage carousel driven by the API

---

## Environment Variables

See [`DEPLOYMENT.md`](./DEPLOYMENT.md) for the full reference.

Key variables:

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/shoppingcart` |
| `DB_USERNAME` | DB user | `shoppingcart` |
| `DB_PASSWORD` | DB password | — |
| `JWT_SECRET` | HS256 signing key (≥32 chars) | — |
| `MAIL_HOST` | SMTP host | `localhost` |
| `MAIL_PORT` | SMTP port | `1025` |

---

## Screenshots

| | |
|---|---|
| ![Home](docs/screenshots/home.png) | ![Products](docs/screenshots/products.png) |
| *Home — carousel & featured products* | *Products — category sidebar & grid* |
| ![Product detail](docs/screenshots/product.png) | ![Cart](docs/screenshots/cart.png) |
| *Product detail — pricing, reviews & add to cart* | *Cart — item management* |
| ![Orders](docs/screenshots/orders.png) | ![Profile](docs/screenshots/profile.png) |
| *Order history* | *User profile* |
| ![Login](docs/screenshots/login.png) | ![Register](docs/screenshots/register.png) |
| *Sign in* | *Register* |

---

## Migration

This project was migrated from ASP.NET MVC 5 / .NET Framework 4.5. See [`MIGRATION_PLAN.md`](./MIGRATION_PLAN.md) for the rationale, technology comparison, and phased approach.
