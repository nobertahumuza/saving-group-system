# Saving Group Management System

A production-oriented, cloud-ready Saving Group Management System for managing members, membership slots, monthly savings, loans (10% monthly interest), payment evidence, fines, transactions, notifications, and financial reports.

## Stack
- **Backend:** Java 21, Spring Boot 3, Spring Security (JWT), Spring Data JPA, Maven, Flyway
- **Frontend:** React (Vite), JavaScript, Tailwind CSS, Font Awesome
- **Database:** PostgreSQL (managed/cloud-hosted)
- **Mobile:** Installable PWA + native Android (Java) shell using the same backend API
- **Deployment:** GitHub + Render (backend) + Neon (PostgreSQL) + Vercel (frontend)

## Repository Structure
```
saving-group-system/
  backend/        # Spring Boot REST API
  frontend/       # React web + PWA client
  android/        # Native Android (Java) client shell
  database/       # Database notes / seed references
  documentation/  # Architecture, deployment, API notes
  .github/        # CI workflows
```

## Core Features
- Role-based access: Administrator, Chairperson, Secretary, Treasurer, Member
- Member registration with multiple contribution slots (UGX 10,000 per slot/month)
- Monthly savings window (15th–18th) with verification workflow
- Loan applications, approval workflow, 10% monthly simple interest, repayment tracking
- Payment evidence uploads with verification and printable receipts
- Exit requests with settlement calculation and configurable fines
- Notification center + scheduled reminders (14th/15th/17th/18th)
- Dashboards and financial reports per role
- Audit logging and immutable financial history (reversals, not deletes)

## Local Development (requires JDK 21+, Maven, Node 18+, PostgreSQL)

### 1. Database
Create a PostgreSQL database (e.g. `sgms`) and a user with access.

### 2. Backend
```bash
cd backend
cp .env.example .env   # or set environment variables
mvn spring-boot:run
```
Backend runs on `http://localhost:8080` by default. Flyway runs migrations automatically.

### 3. Frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```
Frontend runs on `http://localhost:5173` and proxies `/api` to the backend in dev.

## Environment Variables

### Backend
See `backend/.env.example`:
- `DB_URL` - JDBC URL (e.g. `jdbc:postgresql://localhost:5432/sgms`)
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` - long random secret (>= 32 chars)
- `JWT_EXPIRATION_MS` - token lifetime (default 86400000)
- `CORS_ALLOWED_ORIGINS` - frontend origin(s)
- `FILE_UPLOAD_DIR` - server path for uploaded evidence
- `PORT` - server port (default 8080)

### Frontend
See `frontend/.env.example`:
- `VITE_API_BASE_URL` - backend API base (e.g. `http://localhost:8080/api`)

## Deployment (Production)
1. **Database:** Provision a managed PostgreSQL instance (Neon recommended). Note the JDBC URL, user, password.
2. **Backend (Render):** Create a Web Service from the `backend` directory (Docker or Maven). Set environment variables from `.env.example`. Set build command `mvn -DskipTests package` and start command `java -jar target/sgms-backend-*.jar`.
3. **Frontend (Vercel):** Import the `frontend` directory. Set `VITE_API_BASE_URL` to your backend URL (e.g. `https://your-backend.onrender.com/api`).
4. **GitHub:** Push this repo to GitHub and connect Render/Vercel for automatic deploys. CI workflow runs tests/build on push.

See `documentation/DEPLOYMENT.md` for details.

## Security Notes
- Passwords are hashed with BCrypt.
- Stateless JWT authentication with role-based authorization.
- Members can only access their own financial data (enforced in services).
- Financial amounts use `BigDecimal`; money-moving operations run in DB transactions.
- Verified financial records are not deleted; corrections use reversal transactions.
- Uploaded files are stored outside static public roots and served via authorized endpoints.

## Default Seed (dev only)
Flyway seeds roles and a default admin (change immediately in production):
- Email: `admin@sgms.local`
- Password: `Admin@12345`

## License
Proprietary / internal use (adjust as needed).
