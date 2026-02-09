# Crypto Recommendation Service

Crypto recommendation service for the XM test task. It loads CSV price data on startup, stores it in PostgreSQL, and exposes REST endpoints for normalized ranges and stats.

## Features
- CSV ingestion from `prices/` folder into PostgreSQL on startup
- Fast aggregated queries with caching and indexed tables
- Normalized range ranking and per-crypto stats
- Daily best crypto by normalized range
- OpenAPI/Swagger UI documentation
- IP-based rate limiting
- Unit tests and optional Testcontainers smoke test

## Tech Stack
- Java 17, Spring Boot 3
- PostgreSQL + Flyway
- Spring Data JPA
- Caffeine Cache
- Bucket4j rate limiting
- OpenAPI (springdoc)
- Testcontainers + JUnit 5

## Running Locally

### Option A: Docker PostgreSQL

1) Start PostgreSQL

```bash
docker run --name crypto-postgres -e POSTGRES_DB=crypto -e POSTGRES_USER=crypto -e POSTGRES_PASSWORD=crypto -p 5432:5432 -d postgres:16-alpine
```

2) Run the application

```bash
./mvnw spring-boot:run
```

The service will read CSV files from `prices/` and load them into the database.

### Option B: Local PostgreSQL (no Docker)

#### macOS (Homebrew)

1) Install and start PostgreSQL

```bash
brew install postgresql@16
brew services start postgresql@16
```

2) Create database and user

```bash
psql postgres -c "create user crypto with password 'crypto';"
psql postgres -c "create database crypto owner crypto;"
```

3) Export environment variables and run

```bash
export DB_URL=jdbc:postgresql://localhost:5432/crypto
export DB_USERNAME=crypto
export DB_PASSWORD=crypto
./mvnw spring-boot:run
```

#### Linux (Ubuntu/Debian)

1) Install and start PostgreSQL

```bash
sudo apt-get update
sudo apt-get install -y postgresql
sudo systemctl enable postgresql
sudo systemctl start postgresql
```

2) Create database and user

```bash
sudo -u postgres psql -c "create user crypto with password 'crypto';"
sudo -u postgres psql -c "create database crypto owner crypto;"
```

3) Export environment variables and run

```bash
export DB_URL=jdbc:postgresql://localhost:5432/crypto
export DB_USERNAME=crypto
export DB_PASSWORD=crypto
./mvnw spring-boot:run
```

#### Windows (PostgreSQL Installer + PowerShell)

1) Install PostgreSQL 16 using the official installer.

2) Create database and user (from PowerShell)

```powershell
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -U postgres -c "create user crypto with password 'crypto';"
& "C:\Program Files\PostgreSQL\16\bin\psql.exe" -U postgres -c "create database crypto owner crypto;"
```

3) Set environment variables and run

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/crypto"
$env:DB_USERNAME="crypto"
$env:DB_PASSWORD="crypto"
./mvnw spring-boot:run
```

### Option C: Docker Compose (Postgres + App)

1) Build and run

```bash
docker compose up --build
```

The app will start on `http://localhost:8080` and read CSV files from `./prices` (mounted read-only).

### Option D: Local H2 (file-based)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

Database files are stored under `./data/crypto`.

## Configuration

Environment variables:
- `DB_URL` (default: `jdbc:postgresql://localhost:5432/crypto`)
- `DB_USERNAME` (default: `crypto`)
- `DB_PASSWORD` (default: `crypto`)
- `PRICES_PATH` (default: `prices`)

Rate limiting:
- `app.rate-limit.capacity`
- `app.rate-limit.refill-tokens`
- `app.rate-limit.refill-duration`

## API Documentation

Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### Endpoints

`GET /api/cryptos`
- Returns cryptos sorted by normalized range descending.
- Optional: `from`, `to` (ISO-8601 date-time).

`GET /api/cryptos/{symbol}`
- Returns oldest, newest, min, max for a symbol.
- Optional: `from`, `to` (ISO-8601 date-time).

`GET /api/cryptos/highest-range?date=YYYY-MM-DD`
- Returns crypto with the highest normalized range for a day (UTC).

`GET /api/cryptos/supported`
- Returns list of supported crypto symbols.

## Example Responses

```json
{
  "symbol": "BTC",
  "oldest": {"timestamp": "2022-01-01T00:00:00Z", "price": 46813.21},
  "newest": {"timestamp": "2022-01-31T23:00:00Z", "price": 38415.79},
  "minPrice": 33276.59,
  "maxPrice": 47722.66,
  "normalizedRange": 0.4346
}
```

## Example Requests

List cryptos sorted by normalized range:

```bash
curl "http://localhost:8080/api/cryptos?from=2022-01-01T00:00:00Z&to=2022-01-31T23:59:59Z"
```

```json
[
  {"symbol": "ETH", "normalizedRange": 0.63838101},
  {"symbol": "BTC", "normalizedRange": 0.43412110}
]
```

Stats for a symbol:

```bash
curl "http://localhost:8080/api/cryptos/BTC"
```

```json
{
  "symbol": "BTC",
  "oldest": {"timestamp": "2022-01-01T00:00:00Z", "price": 46813.21},
  "newest": {"timestamp": "2022-01-31T23:00:00Z", "price": 38415.79},
  "minPrice": 33276.59,
  "maxPrice": 47722.66,
  "normalizedRange": 0.4346
}
```

Highest normalized range for a day:

```bash
curl "http://localhost:8080/api/cryptos/highest-range?date=2022-01-01"
```

```json
{"symbol": "BTC", "normalizedRange": 0.22222222}
```

## Architecture

This project uses a well-known architecture option: simple layered (presentation, application, domain, infrastructure).

- `domain`: immutable records and entities
- `application`: business logic and use cases
- `infrastructure`: CSV ingestion and database access
- `web`: REST controllers, filters, and error handling

## Potential Enhancements

- Scheduled or incremental CSV reloads without restart
- Pagination and filtering for large symbol sets
- Observability via Actuator/Micrometer metrics and health checks
- Async ingestion pipeline for high-volume datasets

## Testing

```bash
./mvnw test
```

- Unit tests for business logic
- Integration tests with H2 (ingestion, REST endpoints, rate limiting)
- JaCoCo coverage threshold: 80%

`*TcTest` classes are excluded by default.

Optional Postgres smoke test (requires Docker):

```bash
./mvnw -Ptc test
```

This profile enables `*TcTest` classes.
Docker must be running; otherwise the build will fail.

IDEA tip: run `PostgresSmokeTcTest` directly with Docker running.

## Extensibility

- Add a new crypto by adding `NEW_values.csv` to the `prices/` folder
- The service auto-discovers CSV files on startup
- Optional `from/to` parameters allow future multi-month support

## Docker

```bash
./mvnw -DskipTests package
docker build -t crypto-recommendation .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/crypto \
  -e DB_USERNAME=crypto -e DB_PASSWORD=crypto \
  crypto-recommendation
```

## Kubernetes

See `k8s/deployment.yaml` for an example deployment.
