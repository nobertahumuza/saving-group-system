# Deployment Guide (GitHub + Render + Neon + Vercel)

## 1) PostgreSQL (Neon)
1. Create a Neon project/database (e.g. `sgms`).
2. Copy the connection details. Use a JDBC URL like:
   `jdbc:postgresql://<host>/<db>?sslmode=require`
3. Create a DB user/password (Neon provides this).

## 2) Backend (Render)
1. Push repo to GitHub.
2. In Render, create a **Web Service** pointing to the repo.
3. Root directory: `backend`
4. Runtime: Docker (use provided Dockerfile) OR Native Java.
   - Docker: Render detects `backend/Dockerfile`.
   - Native: Build command `mvn -DskipTests package`, Start command `java -jar target/sgms-backend-*.jar`
5. Set environment variables:
   - `DB_URL` = Neon JDBC URL
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET` = long random secret
   - `CORS_ALLOWED_ORIGINS` = `https://your-frontend.vercel.app`
   - `FILE_UPLOAD_DIR` = `/var/data/uploads` (attach a persistent disk) or use object storage in production
   - `PORT` = `8080` (Render provides PORT automatically; app reads PORT)
6. Deploy. Verify `GET /actuator/health` returns UP.

## 3) Frontend (Vercel)
1. Import the same GitHub repo in Vercel.
2. Root directory: `frontend`
3. Build command: `npm run build`
4. Output: `dist`
5. Env var: `VITE_API_BASE_URL=https://<your-render-backend>/api`
6. Deploy.

## 4) GitHub Actions
The workflow at `.github/workflows/ci.yml` builds/tests backend and builds frontend on push/PR.

## 5) Production checklist
- Change default admin password immediately.
- Set a strong `JWT_SECRET` (32+ chars).
- Use HTTPS origins only in CORS.
- Enable managed backups on Neon.
- Use persistent storage for uploads (Render disk) or migrate to S3-compatible storage.
- Review role permissions and audit logs.
- Never commit real secrets; use platform env vars.
