# Saving Group Management System - Documentation

## Overview
This repository contains a full-stack Saving Group Management System:
- `backend/`: Spring Boot (Java 21) REST API, Spring Security JWT, JPA, Flyway, PostgreSQL
- `frontend/`: React (Vite) + Tailwind PWA client
- `android/`: Native Android Java shell that loads the same web/PWA experience
- `database/`: DB notes
- `documentation/`: deployment and architecture notes

## Implemented (functional foundation)
- JWT authentication, role-based authorization (ADMINISTRATOR, CHAIRPERSON, SECRETARY, TREASURER, MEMBER)
- Member registration with user account creation, membership IDs (SG-xxx), multiple slots (default UGX 10,000/slot)
- Savings submission per slot/month with server-side reference, pending verification workflow, treasurer verification/rejection
- Verified savings post financial transactions (immutable ledger)
- Payment evidence upload (PDF/images) stored on server with authorized download
- Loans: apply, review/approve/reject, disburse, repay (simple interest 10%/month default), outstanding balances tracked
- Notifications: in-app notifications + scheduled reminders (14th/15th/17th/18th)
- Dashboards: role-based dashboard (admin/official aggregate, member personal)
- Admin: user/role management, audit log endpoint, system settings endpoint
- Finance: fines, exit requests with settlement calculation, transaction listing
- PWA manifest + service worker

## Key business rules (enforced in backend)
- Monthly savings window for member submissions: 15th–18th (configurable). Officials may record off-window.
- Default contribution: UGX 10,000 per slot (configurable).
- Loan interest: 10% per month simple interest (configurable). `total = principal * (1 + rate * months)`.
- Only verified savings update confirmed balances / financial ledger.
- Duplicate prevention: unique (slot_id, contribution_month) and unique references; resubmissions only for rejected/unpaid.
- Members can only access their own member/savings/loan data (service/controller checks).
- Money uses `BigDecimal`; financial posting is transactional.

## Database
Flyway migration: `backend/src/main/resources/db/migration/V1__init.sql` creates the normalized schema (users/roles/members/slots/savings/proofs/loans/repayments/transactions/fines/exit_requests/notifications/meetings/audit/settings).

## Default dev admin
Seeded at startup if no admin exists:
- `admin@sgms.local` / `Admin@12345` (must change password in production)

## API (main endpoints)
- `POST /api/auth/login` - login (returns JWT)
- `GET /api/auth/me` - current user
- `POST /api/auth/change-password`
- `GET/POST /api/members`, `GET /api/members/me`, `POST /api/members/{id}/slots`
- `GET/POST /api/savings/*` (submit, my, verify, proofs)
- `GET/POST /api/loans/*` (apply, my, review, disburse, repay)
- `GET /api/notifications`, `POST /api/notifications/{id}/read`
- `GET /api/reports/dashboard`
- `GET/POST /api/admin/users`, `GET /api/admin/audit-logs`
- `GET/PUT /api/finance/settings`, fines/exit endpoints, transactions

## Notes / next hardening steps
- Add rate limiting (Bucket4j) and account lockout for production.
- Add refresh tokens / token revocation list if needed.
- Add PDF receipt generation endpoint (OpenPDF dependency included).
- Add meeting/announcement CRUD UI (entities/tables present).
- Add end-to-end tests (Testcontainers) and CI DB service.
- Configure HTTPS-only cookies/headers at platform level and set strong `JWT_SECRET`.

See `DEPLOYMENT.md` for cloud deployment.
