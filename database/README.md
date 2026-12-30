# Database — BBSR-explore

This directory contains the MySQL schema, Flyway versioned migrations, development venue seed data, verification queries, and database documentation for **BBSR-explore**.

> **Status:** Persistence layer (11 tables, Flyway `V1` migration, JPA entities, Spring Data JPA repositories) and the initial 18-venue Bhubaneswar development seed dataset are implemented.

---

## Documentation

- [Entity-Relationship Diagram](../docs/er-diagram.md)
- [Database Schema Specification](../docs/schema-specification.md)

---

## Technology Stack

| Technology | Role |
|---|---|
| MySQL | Primary relational database |
| Spring Data JPA | Repository and data access layer |
| Hibernate | ORM and database schema validation (`ddl-auto=validate`) |
| Flyway | Versioned database migrations |
| JUnit 5 | Automated repository testing |
| H2 | In-memory database for application context testing |
| Maven | Dependency management, testing, and build automation |

---

## Directory Structure

```text
database/
├── migrations/
│   └── V1__initial_schema.sql
├── seeds/
│   ├── 01_venues_seed.sql
│   └── venues.json
├── schema.sql
├── seed.sql
├── test_queries.sql
└── README.md
```

| File | Purpose |
|---|---|
| `schema.sql` | Reference schema containing all 11 core tables, constraints, and indexes |
| `migrations/V1__initial_schema.sql` | Initial versioned Flyway migration |
| `seed.sql` | Seeds default `ADMIN` and `USER` roles |
| `seeds/venues.json` | Reviewable source dataset (18 Bhubaneswar venues across 9 categories) |
| `seeds/01_venues_seed.sql` | Idempotent MySQL seed script for categories, venues, images, and search tags |
| `test_queries.sql` | Verification queries for table structures, joins, and budget filtering |

---

## Prerequisites

- Java 21 (LTS)
- MySQL Server (local instance)
- MySQL Workbench, DBeaver, or `mysql` CLI
- Maven Wrapper (`backend/mvnw` / `backend/mvnw.cmd`)
- Local credentials configured via environment variables or gitignored files (see `backend/.env.example`)

---

## Database Setup & Flyway Migrations

### 1. Create the database

```sql
CREATE DATABASE IF NOT EXISTS bbsr_explore;
```

For a fresh installation, allow Flyway to create the tables on backend startup (do not manually execute `schema.sql` before the initial migration).

### 2. Configure environment variables (PowerShell, inside `backend/`)

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/bbsr_explore"
$env:DB_USERNAME="root"
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
```

Never commit actual database passwords or credentials.

### 3. Start the backend

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway executes pending migrations from `classpath:db/migration` (copied from `database/migrations/`), and Hibernate validates the schema (`spring.jpa.hibernate.ddl-auto=validate`).

Do not modify an already-applied migration script. Future schema changes must use new versioned migrations (`V2__...sql`, `V3__...sql`).

### 4. Load role and venue seed data

After Flyway applies `V1__initial_schema.sql`, load the default roles (`seed.sql`) and the development venue seed (`seeds/01_venues_seed.sql`) from the repository root:

**PowerShell**

```powershell
Get-Content -Raw database/seed.sql | mysql --user=root --password --default-character-set=utf8mb4 --database=bbsr_explore
Get-Content -Raw database/seeds/01_venues_seed.sql | mysql --user=root --password --default-character-set=utf8mb4 --database=bbsr_explore
```

**Bash**

```bash
mysql --user=root --password --default-character-set=utf8mb4 --database=bbsr_explore < database/seed.sql
mysql --user=root --password --default-character-set=utf8mb4 --database=bbsr_explore < database/seeds/01_venues_seed.sql
```

The venue seed requires Flyway migrations through V4. It is safe to run repeatedly in sequence. Categories and tags use `INSERT IGNORE`, while places and images use `NOT EXISTS`. Do not run multiple copies concurrently.

---

## Venue Seed Dataset Coverage

[`seeds/venues.json`](seeds/venues.json) is the reviewable source dataset; [`seeds/01_venues_seed.sql`](seeds/01_venues_seed.sql) loads fields supported by `V1__initial_schema.sql`.

| Category | Venues |
|---|---:|
| Cafés and restaurants | 2 |
| Street food outlets | 2 |
| Parks and gardens | 2 |
| Temples and heritage sites | 2 |
| Tourist attractions | 2 |
| Study spaces and libraries | 2 |
| Shopping destinations | 2 |
| Entertainment and recreational venues | 2 |
| Lesser-known local attractions | 2 |
| **Total** | **18** |

### Sources, Licensing & Data Limitations

- **Coordinates & map links:** OpenStreetMap (© OpenStreetMap contributors, [ODbL](https://www.openstreetmap.org/copyright)). Candidate pins still require confirmation against the linked OSM feature before production directions.
- **Venue details:** Public sources are recorded per venue in `sources` (including Odisha Tourism where available). Unconfirmed opening hours are `null` / SQL `NULL` (never interpret `NULL` as open 24/7).
- **Photos:** 14 venues include verified Wikimedia Commons images with author and license attribution persisted in `place_images.caption`; 4 venues have `null` photos where a venue-specific Commons image could not be verified. Preserve attribution when displaying images.
- **Search tags:** The seed loads candidate amenities from `venues.json` and editorial mood tags based on venue descriptions. Confirm candidate amenities before using them in production.
- **Schema mapping:** Price tiers, verification notes and nullable accessibility remain in `venues.json` because the original boolean columns cannot distinguish unknown from verified false.

---

## Repository Testing

MySQL repository integration tests live under `backend/src/test/java/com/bbsrexplore/repository/` and run under the `mysql-test` profile when `RUN_MYSQL_TESTS=true`:

```sql
CREATE DATABASE IF NOT EXISTS bbsr_explore_test;
```

```powershell
$env:RUN_MYSQL_TESTS="true"
$env:TEST_DB_URL="jdbc:mysql://localhost:3306/bbsr_explore_test"
$env:DB_USERNAME="root"
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
.\mvnw.cmd "-Dtest=*RepositoryTest" test
```
