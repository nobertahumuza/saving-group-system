# Database

The application uses PostgreSQL with Flyway migrations located at:
`backend/src/main/resources/db/migration/`

## Local setup
1. Install PostgreSQL.
2. Create database and user:
   ```sql
   CREATE DATABASE sgms;
   CREATE USER sgms_user WITH PASSWORD 'change_me';
   GRANT ALL PRIVILEGES ON DATABASE sgms TO sgms_user;
   ```
3. Set backend env vars (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).

Flyway will apply migrations on startup.
