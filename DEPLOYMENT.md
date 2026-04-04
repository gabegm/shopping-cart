# Deployment Guide

## Overview

The application consists of three services:

| Service    | Technology            | Default port |
|------------|-----------------------|--------------|
| `backend`  | Spring Boot 3 / JVM 21| 8080         |
| `frontend` | React 18 / Nginx      | 80 (Docker) or 5173 (dev) |
| `postgres` | PostgreSQL 16         | 5432         |

Schema migrations run automatically at startup via Flyway.

---

## Local development (without Docker)

### Prerequisites
- Java 21
- Node 22+
- PostgreSQL 16 running locally

### 1. Start PostgreSQL
```bash
createdb shoppingcart
```

### 2. Configure environment variables
```bash
export DB_URL=jdbc:postgresql://localhost:5432/shoppingcart
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=dev-secret-key-must-be-at-least-256-bits-long-padding-here
export JWT_EXPIRATION_MS=86400000
export MAIL_HOST=localhost
export MAIL_PORT=1025
```

### 3. Start the backend
```bash
cd backend
./gradlew bootRun
```
The API is available at `http://localhost:8080`.

### 4. Start the frontend
```bash
cd frontend
npm install
npm run dev
```
The app is available at `http://localhost:5173`.
The Vite dev server proxies `/api/*` and `/images/*` to `localhost:8080`.

---

## Docker Compose (recommended for local dev)

### Full stack with MailHog (dev email catcher)
```bash
docker compose --profile dev up --build
```

| URL                          | Description              |
|------------------------------|--------------------------|
| http://localhost:5173        | Frontend (React)         |
| http://localhost:8080        | Backend API              |
| http://localhost:8025        | MailHog web UI (emails)  |

### Without email catcher
```bash
docker compose up --build
```

---

## Environment variables reference

| Variable              | Required | Default (dev)                      | Description                          |
|-----------------------|----------|------------------------------------|--------------------------------------|
| `DB_URL`              | ✅       | —                                  | JDBC URL for PostgreSQL              |
| `DB_USERNAME`         | ✅       | —                                  | DB username                          |
| `DB_PASSWORD`         | ✅       | —                                  | DB password                          |
| `JWT_SECRET`          | ✅       | *(dev default in application.yml)* | HS256 secret, min 256 bits           |
| `JWT_EXPIRATION_MS`   | ❌       | `86400000` (24 h)                  | Token lifetime in milliseconds       |
| `MAIL_HOST`           | ❌       | `localhost`                        | SMTP host                            |
| `MAIL_PORT`           | ❌       | `1025`                             | SMTP port                            |
| `MAIL_USERNAME`       | ❌       | *(empty)*                          | SMTP auth username                   |
| `MAIL_PASSWORD`       | ❌       | *(empty)*                          | SMTP auth password                   |
| `CORS_ALLOWED_ORIGINS`| ❌       | `http://localhost:5173`            | Comma-separated allowed origins      |

---

## Production checklist

- [ ] Set a strong `JWT_SECRET` (≥ 32 random bytes, base64-encoded)
- [ ] Use a managed PostgreSQL service with SSL (`?sslmode=require` in `DB_URL`)
- [ ] Point `MAIL_HOST` / `MAIL_PORT` to a real SMTP provider (SES, Mailgun, etc.)
- [ ] Set `CORS_ALLOWED_ORIGINS` to your actual frontend domain
- [ ] Enable HTTPS at the load-balancer / reverse proxy level
- [ ] Restrict `/actuator/health` to internal network only
- [ ] Set `POSTGRES_PASSWORD` to a strong random value
- [ ] Remove `profiles: [dev]` from mailhog service in docker-compose.yml (or omit it)

---

## Running tests

### Backend integration tests (requires Docker for Testcontainers)
```bash
cd backend
./gradlew test
```
Results: `backend/build/reports/tests/test/index.html`

### Frontend unit tests
```bash
cd frontend
npm test
```

### Frontend unit tests with coverage
```bash
cd frontend
npm run test:coverage
```
Report: `frontend/coverage/index.html`

### Playwright E2E tests
```bash
# Start the full stack first
docker compose up -d

# Run E2E tests
cd frontend
npm run test:e2e
```
Report: `frontend/playwright-report/index.html`

---

## CI/CD

The GitHub Actions workflow (`.github/workflows/ci.yml`) runs on every push:
1. **Backend** — Gradle build + tests with a PostgreSQL service container
2. **Frontend** — TypeScript type-check + Vite production build

Add the following secrets to your repository:
- *(none required for CI; tests use Testcontainers internally)*
