# Migration Plan: ASP.NET MVC 5 → Spring Boot + React

## Overview

This document outlines the migration strategy for the ShoppingCart application from its current stack (.NET Framework 4.5, ASP.NET MVC 5, Entity Framework 6, SQL Server) to a modern, cloud-ready architecture.

---

## Technology Options Considered

| Concern | Option A: **Spring Boot + React** ✅ | Option B: ASP.NET Core + React | Option C: NestJS + React |
|---|---|---|---|
| **Backend language** | Java | C# | TypeScript |
| **Migration effort** | High (new language) | Low (same language) | Medium |
| **Ecosystem maturity** | Excellent (enterprise standard) | Excellent | Good |
| **Cloud-readiness** | Excellent | Excellent | Good |
| **Hiring pool** | Very large | Large | Large |
| **Spring-like patterns match existing arch?** | Yes — Service/Repository pattern is idiomatic | N/A | Partial |
| **Recommended for** | Greenfield re-architecture, long-term investment | Fast migration with least disruption | Full-stack TypeScript teams |

**Recommendation: Spring Boot + React**

Spring Boot maps naturally onto the existing 3-layer architecture (Controller → Service → Repository). React provides a clean SPA replacement for the Razor/jQuery frontend. This stack has excellent long-term community support and is widely used for e-commerce platforms.

> **If speed of migration is the top priority**, Option B (ASP.NET Core) is worth considering — the existing C# code can be reused with minimal changes. Spring Boot is the better long-term choice for maximum language ecosystem breadth.

---

## Target Architecture

```
┌─────────────────────────────────────────┐
│           React SPA (Frontend)          │
│  React 18 + TypeScript + Tailwind CSS   │
│  React Router, React Query, Zustand     │
└────────────────┬────────────────────────┘
                 │ REST / JSON (HTTPS)
┌────────────────▼────────────────────────┐
│        Spring Boot API (Backend)        │
│  Spring MVC (REST Controllers)          │
│  Spring Security (JWT Auth)             │
│  Spring JDBC (NamedParameterJdbcTemplate│
│  Raw SQL — no ORM, no Hibernate)        │
└────────────────┬────────────────────────┘
                 │ JDBC
┌────────────────▼────────────────────────┐
│         PostgreSQL Database             │
│  (migrated from SQL Server Express)     │
└─────────────────────────────────────────┘
```

---

## Layer Mapping: Old → New

| Old (ASP.NET MVC 5) | New (Spring Boot + React) |
|---|---|
| `CommonLayer/` — EF entities + ViewModels | Plain Java model classes + DTO records |
| `DataLayer/` — DA* classes with LINQ | Spring `@Repository` classes with `NamedParameterJdbcTemplate` + raw SQL |
| `BusinessLayer/` — BL* service classes | Spring `@Service` classes |
| MVC Controllers (`*Controller.cs`) | Spring `@RestController` classes |
| Razor Views (`.cshtml`) | React components + pages |
| `Web.config` / `Global.asax` | `application.yml` + Spring Boot auto-config |
| Entity Framework 6 DbContext | `NamedParameterJdbcTemplate` + `RowMapper` / `ResultSetExtractor` |
| Forms Authentication + DB roles | Spring Security + JWT (stateless) |
| SQL Server Express | PostgreSQL |
| Bootstrap 3 + jQuery | React + Tailwind CSS |

---

## Entity Model Mapping

All entities are represented as plain Java classes (no ORM annotations). Each has a corresponding `RowMapper<T>` for JDBC result mapping.

| ASP.NET Entity | JPA Entity | Notes |
|---|---|---|
| `Product` | `Product` | Keep all fields; price logic moves to service |
| `Category` | `Category` | Direct mapping |
| `Order` + `OrderDetail` | `Order` + `OrderItem` | Rename for clarity |
| `User` + `UserAccount` | `User` | Merge into single entity |
| `UserType` | `UserType` | Used for tiered pricing |
| `ProductPrice` | `ProductPrice` | Many-to-one with UserType |
| `Sale` | `Sale` | Discount entity |
| `CartItem` | `CartItem` | Session or DB-backed |
| `Review` | `Review` | Direct mapping |
| `Role` | `Role` | Spring Security authority |
| `Menu` | `MenuItem` | Dynamic nav |
| `CarouselItem` | `CarouselItem` | Homepage carousel |
| `Audit` | `AuditLog` | Rename for clarity |
| `Country` + `Town` | `Country` + `Town` | Reference data |

---

## Feature Checklist

### Backend — Spring Boot

- [ ] Project scaffolding (Spring Initializr: Web, Security, **JDBC**, Validation, Mail)
- [ ] `application.yml` with environment-based profiles (`dev`, `prod`)
- [ ] Plain Java model classes for all 17 domain objects (no ORM annotations)
- [ ] `RowMapper<T>` implementations for each model (mapping `ResultSet` → object)
- [ ] `ResultSetExtractor<T>` for complex multi-join queries (e.g. product with price + sale + reviews)
- [ ] Flyway database migrations (schema + seed data)
- [ ] Repository layer — one `@Repository` class per domain using `NamedParameterJdbcTemplate`:
  - [ ] `ProductRepository` — CRUD + joins with Category, Sale, ProductPrice, Review
  - [ ] `CategoryRepository`
  - [ ] `CartRepository` — add/remove/update items, fetch with product info
  - [ ] `OrderRepository` + `OrderItemRepository`
  - [ ] `UserRepository` — lookup by username/email, merge User + UserAccount
  - [ ] `RoleRepository` — fetch roles by user ID
  - [ ] `ReviewRepository`
  - [ ] `SaleRepository`
  - [ ] `ProductPriceRepository` — tiered pricing by UserType
  - [ ] `AuditRepository`
  - [ ] `MenuRepository`
  - [ ] `CarouselRepository`
  - [ ] `CountryRepository`, `TownRepository`
- [ ] Service layer — one `@Service` per business domain:
  - [ ] `ProductService` — CRUD, filtering, search
  - [ ] `CategoryService`
  - [ ] `CartService` — add/remove/update, VAT calculation, tiered pricing
  - [ ] `OrderService` — checkout, order creation, history
  - [ ] `UserService` — registration, profile
  - [ ] `AuthService` — login, JWT issue/refresh
  - [ ] `AdminService` — admin CRUD operations
  - [ ] `ReviewService`
  - [ ] `SaleService`
  - [ ] `AuditService` — request/action logging (Spring AOP or interceptor)
  - [ ] `EmailService` — order confirmation, registration
  - [ ] `SearchService` — full-text or LIKE-based product search
- [ ] REST controllers:
  - [ ] `ProductController` — `GET /api/products`, `GET /api/products/{id}`
  - [ ] `CategoryController` — `GET /api/categories`
  - [ ] `CartController` — `GET/POST/PUT/DELETE /api/cart`
  - [ ] `OrderController` — `GET /api/orders`, `POST /api/orders`
  - [ ] `AuthController` — `POST /api/auth/login`, `POST /api/auth/register`
  - [ ] `UserController` — `GET/PUT /api/users/me`
  - [ ] `AdminController` — `GET/POST/PUT/DELETE /api/admin/**`
  - [ ] `SearchController` — `GET /api/search?q=`
  - [ ] `ReviewController` — `GET/POST /api/products/{id}/reviews`
- [ ] Spring Security configuration:
  - [ ] JWT filter (stateless, no server sessions)
  - [ ] Role-based endpoint access (`ROLE_ADM`, `ROLE_USER`)
  - [ ] Password hashing with BCrypt (migrate from existing hashes)
- [ ] Global exception handling (`@ControllerAdvice`)
- [ ] DTO layer with validation (`@Valid`, Jakarta Bean Validation)
- [ ] CORS configuration for React frontend
- [ ] Unit tests (JUnit 5 + Mockito) for services
- [ ] Integration tests (Spring Boot Test + Testcontainers for PostgreSQL, testing SQL queries directly)

### Frontend — React

- [ ] Project scaffolding (Vite + React 18 + TypeScript)
- [ ] Tailwind CSS setup (replaces Bootstrap 3)
- [ ] React Router v6 route structure mirroring existing URL scheme
- [ ] React Query for server state (API calls, caching)
- [ ] Zustand store for client state (cart, auth session)
- [ ] Pages:
  - [ ] Home — carousel + featured products
  - [ ] Product listing — by category, with filters
  - [ ] Product detail — images, price, reviews, add to cart
  - [ ] Search results
  - [ ] Cart
  - [ ] Checkout
  - [ ] Order history + order detail
  - [ ] Account — login, register, profile
  - [ ] Admin panel — dashboard + CRUD tables for all entities
  - [ ] About, Contact, News, Error
- [ ] Shared components:
  - [ ] Navbar with dynamic menu + cart badge
  - [ ] Footer
  - [ ] Carousel
  - [ ] Product card
  - [ ] Pagination
  - [ ] Forms with validation
  - [ ] Toast notifications
- [ ] Auth flow:
  - [ ] JWT storage (httpOnly cookie or memory + refresh token)
  - [ ] Protected routes for authenticated users and admins
  - [ ] Axios interceptor for token attachment and 401 handling
- [ ] End-to-end tests (Playwright or Cypress)

### Database Migration

- [ ] Export SQL Server schema and data
- [ ] Convert schema to PostgreSQL (data types: `nvarchar` → `varchar`, `bit` → `boolean`, `datetime` → `timestamp`)
- [ ] Write Flyway migration scripts (`V1__init_schema.sql`, `V2__seed_data.sql`)
- [ ] Validate all foreign key constraints and indexes
- [ ] Update connection string to PostgreSQL JDBC URL

---

## Recommended Project Structure

### Backend (`/backend`)

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/shoppingcart/
│   │   │   ├── config/          # Security, CORS, JDBC DataSource config
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── service/         # Business logic
│   │   │   ├── repository/      # NamedParameterJdbcTemplate repositories
│   │   │   ├── model/           # Plain Java model classes (no ORM annotations)
│   │   │   ├── mapper/          # RowMapper<T> and ResultSetExtractor<T> implementations
│   │   │   ├── dto/             # Request/response DTOs
│   │   │   ├── exception/       # Custom exceptions + handler
│   │   │   └── ShoppingCartApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── db/migration/    # Flyway SQL scripts
│   └── test/
├── pom.xml
└── Dockerfile
```

### Frontend (`/frontend`)

```
frontend/
├── src/
│   ├── api/            # Axios clients per domain
│   ├── components/     # Shared UI components
│   ├── pages/          # Route-level page components
│   ├── store/          # Zustand stores
│   ├── hooks/          # Custom React hooks
│   ├── types/          # TypeScript interfaces
│   └── main.tsx
├── index.html
├── vite.config.ts
├── tailwind.config.ts
└── Dockerfile
```

---

## Migration Phases

### Phase 1 — Foundation
- Set up backend Spring Boot project structure
- Set up frontend Vite + React project structure
- Migrate database schema to PostgreSQL with Flyway
- Implement JWT authentication (login, register, token refresh)
- Set up CI/CD pipeline skeleton (GitHub Actions)

### Phase 2 — Core Commerce
- Product listing, detail, category browsing, search
- Shopping cart (add, remove, update quantities)
- Checkout and order creation
- Order history and detail views

### Phase 3 — User & Admin
- User registration, login, profile management
- Full admin panel (CRUD for products, categories, users, orders, sales, reviews)
- Tiered pricing by UserType
- Sales/discounts

### Phase 4 — Supporting Features
- Product reviews
- Dynamic navigation menus
- Homepage carousel management
- Contact form + email notifications
- Audit logging

### Phase 5 — Hardening
- Unit and integration test coverage
- End-to-end tests (Playwright)
- Performance tuning (N+1 query checks, pagination)
- Security review (OWASP Top 10)
- Docker Compose setup for local development
- Deployment documentation

---

## Key Migration Decisions

| Decision | Recommendation | Rationale |
|---|---|---|
| Cart persistence | Database-backed (not session) | Supports persistent carts across devices |
| Auth tokens | JWT in httpOnly cookie | Prevents XSS token theft vs. localStorage |
| Password migration | BCrypt re-hash on first login | Existing hash algorithm unknown; safe migration path |
| API versioning | `/api/v1/` prefix from the start | Forward compatibility |
| File uploads (product images) | Object storage (S3 or MinIO) | Stateless backend, scalable |
| Search | PostgreSQL full-text search (`tsvector`/`tsquery`) in raw SQL | Full control, no extra dependencies |
| Audit logging | Spring AOP `@Around` advice calling `AuditRepository` | Non-intrusive, decoupled from business logic |
| SQL management | Raw SQL in `NamedParameterJdbcTemplate` calls; complex queries extracted to `.sql` files in `resources/sql/` | Readable, reviewable, versionable queries |

---

## Risks & Mitigations

| Risk | Mitigation |
|---|---|
| Password hash incompatibility | Force re-hash on next login; don't block existing users |
| Business logic in LINQ queries | Carefully port complex joins to hand-written SQL in repository classes; validate with integration tests |
| Forms Auth session state | Replace with stateless JWT; test all protected routes thoroughly |
| SQL Server-specific SQL | Review EF-generated schema for T-SQL idioms before PostgreSQL import |
| VAT / tiered pricing logic | Write unit tests against old and new implementations before cutover |
| Admin panel scope | Admin panel is large (35+ views); time-box and prioritise by usage |

---

## Branch Strategy

| Branch | Purpose |
|---|---|
| `master` | Original ASP.NET MVC codebase (preserved) |
| `migration/spring-boot-react` | This migration (current branch) |
| `migration/backend` | Backend-only work (can branch off migration branch) |
| `migration/frontend` | Frontend-only work (can branch off migration branch) |

---

*Plan created: 2026-04-04*  
*Original stack: ASP.NET MVC 5, .NET Framework 4.5, EF 6, SQL Server Express, Bootstrap 3, jQuery*  
*Target stack: Spring Boot 3, Java 21, Spring JDBC (`NamedParameterJdbcTemplate`), PostgreSQL, React 18, TypeScript, Tailwind CSS*
