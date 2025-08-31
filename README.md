# oauth-edu

Google OAuth2 login and JWT/refresh authentication for educational platforms.

## Local Run

1. Start Postgres and run `infra/sql/ddl.sql`.
2. Generate RSA keys: `infra/scripts/gen-dev-keys.sh`.
3. Set backend env vars (`DB_`, `JWT_`, `GOOGLE_CLIENT_ID`). Example: `source infra/env/eduapp.env.example`.
4. Run backend: `./mvnw spring-boot:run` (from `backend/`).
5. Set frontend env: `VITE_GOOGLE_CLIENT_ID=...` (from Google Cloud console).
6. Run frontend: `npm i && npm run dev` (from `frontend/`).

## Deploy to EC2/RDS

1. Create RDS DB and user, run DDL, grant privileges, configure security groups.
2. Copy final JAR to `/opt/eduapp/app.jar`.
3. Place generated keys and `/etc/eduapp.env` from example.
4. Install systemd unit: `infra/systemd/eduapp.service`, enable and start:  
   `sudo systemctl enable --now eduapp`.
5. Ensure CORS and cookie envs are set for your domain.

## Switching to Code+PKCE

See [Google's own docs](https://oauth2.googleapis.com/token) for server-side token exchange and update backend endpoints accordingly.

## Environment Variables

See `infra/env/eduapp.env.example` and `.env.example` for required variables.