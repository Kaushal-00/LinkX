# LinkX — Database Design

## Database Configuration

- Database engine: MySQL
- Database name: `linkx_db`
- Persistence framework: Spring Data JPA
- ORM framework: Hibernate
- Connection pooling: HikariCP

## Core Entities

| Entity | Table | Implementation |
|---|---|---|
| User | users | Phase 03 |
| Link | links | Phase 02 |
| ClickEvent | click_events | Phase 04 |

## Entity Relationships

- User to Link: One-to-Many
- Link to ClickEvent: One-to-Many

## Design Decisions

- Use BIGINT auto-generated primary keys.
- Maintain globally unique, case-sensitive short aliases.
- Store aliases instead of complete shortened URLs.
- Generate QR codes dynamically.
- Store individual click events for analytics.
- Use UTC consistently for timestamps.
- Keep database credentials outside source code.
- Finalize authentication-related fields during Phase 03.
- Introduce database indexes alongside entity implementation.

## Environment Variables

| Variable | Purpose |
|---|---|
| DB_URL | MySQL connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| DDL_AUTO | Hibernate schema management |
| SHOW_SQL | SQL logging configuration |

## Development Database

```sql
CREATE DATABASE IF NOT EXISTS linkx_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;
```

Database tables will be introduced incrementally through JPA entity mappings during development. Production schema management will be reviewed before deployment.