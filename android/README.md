# Native Android App (Java)

This is a lightweight native Android shell that loads the SGMS web application (which is the same system backed by the Spring Boot API).

## Why this approach
- Single source of business logic and financial rules (backend API).
- No separate financial database on mobile.
- Faster delivery while keeping a native Android installable app.

## Setup
1. Open the `android/` folder in Android Studio.
2. Update `APP_URL` in `app/src/main/java/com/sgms/app/MainActivity.java` to your deployed frontend URL (Vercel) or local URL.
3. Sync Gradle and run on a device/emulator.

## Production
- Point `APP_URL` to the production frontend (HTTPS).
- The frontend should point to the production backend via `VITE_API_BASE_URL`.
- For a fully native UI, build screens against the same REST endpoints in `/api/*`.
