# Deployment guide (execdashboard)

This app is configured for **environment-variable-driven** settings. Do not commit database passwords or other secrets.

## Required environment variables

| Variable | Description |
|----------|-------------|
| `SPRING_DATASOURCE_URL` | JDBC URL, e.g. `jdbc:postgresql://HOST:5432/DBNAME` |
| `SPRING_DATASOURCE_USERNAME` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | Database password |
| `PORT` | HTTP port (optional; default **8080** in `application.properties`) |

Optional:

| Variable | Description |
|----------|-------------|
| `SPRING_PROFILES_ACTIVE` | Set to `demo` to load `application-demo.properties` (forwarded headers, logging). |

## Build locally with Maven

From the project root (Java 21 and Maven, or use `./mvnw`):

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/dashboard_db'
export SPRING_DATASOURCE_USERNAME='postgres'
export SPRING_DATASOURCE_PASSWORD='your-secret'
export PORT=8080
# optional:
# export SPRING_PROFILES_ACTIVE=demo

./mvnw clean package -DskipTests
java -jar target/execdashboard-0.0.1-SNAPSHOT.jar
```

Without these variables, the app will fail to start because datasource properties are not hardcoded.

## Run with Docker locally

Build the image (multi-stage build compiles the jar inside Docker; you do not need a local `target/` folder):

```bash
docker build -t execdashboard:latest .
```

Run with your database URL and credentials:

```bash
docker run --rm -p 8080:8080 \
  -e PORT=8080 \
  -e SPRING_PROFILES_ACTIVE=demo \
  -e SPRING_DATASOURCE_URL='jdbc:postgresql://host.docker.internal:5432/dashboard_db' \
  -e SPRING_DATASOURCE_USERNAME='postgres' \
  -e SPRING_DATASOURCE_PASSWORD='your-secret' \
  execdashboard:latest
```

On Linux, if `host.docker.internal` is unavailable, use your Postgres host IP or run Postgres in the same Docker network and use the service name as the hostname.

## Render (example)

1. Create a **PostgreSQL** instance (Render Postgres or external provider) and note host, port, database name, user, and password.
2. Create a **Web Service** from this repo with **Docker** runtime, or build with the provided `Dockerfile`.
3. Set environment variables on the service:
   - `SPRING_DATASOURCE_URL=jdbc:postgresql://<HOST>:<PORT>/<DB>`
   - `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
   - `PORT` — Render sets `PORT`; your app uses `${PORT:8080}`, so align the service port with Render’s assigned port.
   - `SPRING_PROFILES_ACTIVE=demo` (recommended behind Render’s proxy).
4. Deploy. Health: open the public URL; you should see the login page.

Use Render’s **encrypted** env vars for credentials. Never commit secrets to the repository.

## Supabase / managed Postgres

Supabase provides a **connection string** (often URI form). For Spring Boot you still need the JDBC URL:

- Format: `jdbc:postgresql://<HOST>:<PORT>/postgres` (or the database name Supabase shows in the dashboard).
- Use the **database password** from Supabase project settings (not the anon/service keys unless documented for DB access).
- SSL: if your provider requires SSL, append parameters such as  
  `?sslmode=require`  
  e.g.  
  `SPRING_DATASOURCE_URL=jdbc:postgresql://aws-0-....pooler.supabase.com:6543/postgres?sslmode=require`

Confirm host, port, and SSL requirements in the provider’s **Postgres** connection docs.

## Static assets

- CSS: `src/main/resources/static/css/`
- Images: `src/main/resources/static/images/` (e.g. `bdf-emblem.png` referenced by templates)

If the emblem image is missing locally, add `bdf-emblem.png` under `static/images/` so `/images/bdf-emblem.png` resolves.

## Manual steps you may still need

1. **Provision Postgres** (Supabase, Render Postgres, local Docker Postgres, etc.).
2. **Set all required environment variables** before running the JAR or container.
3. **Seed or migrate data** if your demo needs users; this app uses Spring Security users configured in your project (ensure your user store matches your environment).
4. **Add `bdf-emblem.png`** under `src/main/resources/static/images/` if it is not already present.
5. For **HTTPS-only cookies** in production, configure your platform (TLS termination) and consider `server.servlet.session.cookie.secure=true` via env-specific config if you add a `production` profile later.
