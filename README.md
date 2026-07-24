



# Loan Restructuring — full stack

Backend: `replan-api-updated/replan-api` (Spring Boot, Java 17, Postgres)
Frontend: `loan-restructuring-web/loan-restructuring-web` (React 19 + Vite, Tailwind)

## Run everything with one command

Requires Docker + Docker Compose.

```bash
docker compose up --build
```

This starts three containers:

| Service | URL | Notes |
|---|---|---|
| `db` | localhost:5433 → 5432 | Postgres 16, empty on first boot |
| `api` | http://localhost:8081 | Spring Boot, seeds demo data on first boot (`DataLoader`) |
| `web` | http://localhost:3000 | Built React app served by nginx |

Open **http://localhost:3000** and sign in with a seeded employee, e.g.:

```
email: sara.masri@bankjo.com
password: password123
```

(Also seeded: `omar.freij@bankjo.com` / `dana.hijazi@bankjo.com`, same password.)

First boot takes longer while `api` builds its schema and `DataLoader` inserts
demo customers/loans/cases — wait for `api`'s healthcheck to pass (`web`
won't start until it does).

To stop: `docker compose down` (add `-v` to also wipe the Postgres volume
and re-seed from scratch next time).

## Running without Docker (local dev)

Backend:
```bash
cd replan-backend/replan-api
# Needs a local PostgreSQL instance reachable at:
# jdbc:postgresql://localhost:5432/replan
# (or override via SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME,
# and SPRING_DATASOURCE_PASSWORD)
mvn spring-boot:run
```

Frontend:
```bash
cd replan-frontend-web
npm install
npm run dev   # picks up VITE_API_BASE_URL from .env (defaults to http://localhost:8081)
```

See `INTEGRATION_REPORT.md` for the full API-integration report.
