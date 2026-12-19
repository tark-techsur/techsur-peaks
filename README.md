# TechSur Peaks

TechSur Peaks is a learning and collaboration prototype. Explorers complete Missions, track Journey progress, and earn tickets for the prototype Marketplace.

## Tech stack

| Area | Technology |
| --- | --- |
| Frontend | React 19, TypeScript, Vite |
| UI and styling | Tailwind CSS, Base UI, shadcn-style components, Lucide React |
| Backend | Java 21, Spring Boot 4, Spring Web |
| Data access | Spring Data JPA and Hibernate |
| Database | PostgreSQL on Neon |
| Authentication | Neon Managed Better Auth and Spring Security |
| Database migrations | Flyway |
| Profile photos | Optional S3-compatible object storage |
| Testing and tools | JUnit, Mockito, H2, Maven, npm, Oxlint |
<<<<<<< HEAD
| AI-assisted development | OpenAI Codex |
=======
>>>>>>> 4aa505d40e6337a9cd8724ba5b6f6e177eec7669

The React frontend calls the Spring Boot API. The backend connects to PostgreSQL and validates authentication tokens issued by Neon Auth.

## Prerequisites

- Git and Java 21.
- Node.js 20.19 or later within the 20.x line, or Node.js 22.12 or later. npm is included with Node.js.
- Bash and `curl`. On Windows, Git Bash can run the included scripts.
- A Neon PostgreSQL database and matching Neon Auth configuration for development.
- Network access to install frontend dependencies and for the Maven wrapper to download Maven and backend dependencies on the first run.

## Local setup

### 1. Prepare a development database and Neon Auth

1. Create an account at [Neon](https://console.neon.tech/) and create a project, or use an authorized development branch in an existing project.
<<<<<<< HEAD
2. In the Neon Console, select **Connect**, then choose the branch, database, and role you want to use. The default database, often named `neondb`, is fine; you do not need to create one called `techsur_peaks`.
3. Note the hostname, database name, role (username), and role password for the backend configuration below. Neon's [connection guide](https://neon.com/docs/connect/connect-from-any-app) shows where to find these values.

**Set up Managed Better Auth:**

1. In the same Neon project, select the same database branch, open the **Better Auth** page, and click **Enable Auth**.
2. Open **Settings → Better Auth → Project Info** and copy the **Auth Base URL**. You will use this URL for `NEON_AUTH_URL` in the backend and `VITE_NEON_AUTH_URL` in the frontend. Use the URL Neon gives you for your branch, including its `/auth` ending.
3. On **Settings → Better Auth**, enable **Sign-up with Email** and **Verify at Sign-up**. Choose verification **codes**, which match the Peaks sign-up screen, and require verification before sign-in. See Neon's [email verification guide](https://neon.com/docs/auth/guides/email-verification) for the current settings.
4. Neon automatically allows `http://localhost:5173` and other localhost ports. If you use a different hostname and receive an origin error, check **Auth → Configuration → Domains** and add the exact origin if needed. See [trusted domains](https://neon.com/docs/auth/guides/configure-domains).

Neon Auth handles sign-up and verification; Peaks' code-entry screen alone does not enforce verification. Neon can send verification codes using its shared email provider for local development.
=======
2. In the Neon Console, select **Connect**, then select the branch, database, and role you want to use. Note the hostname, database name, role (username), and role password. Neon's [connection guide](https://neon.com/docs/connect/connect-from-any-app) shows where to find these values.
3. Enable Managed Better Auth for that same database branch and copy its Auth base URL. See the [Neon Auth overview](https://neon.com/docs/auth/overview) for setup.

Configure the frontend origin, normally `http://localhost:5173`, as a trusted origin in Neon Auth. Enable email/password sign-in and email verification with verification codes. These settings must be enforced in Neon Auth; the code-entry screen alone does not enforce verification.
>>>>>>> 4aa505d40e6337a9cd8724ba5b6f6e177eec7669

Use a fresh or dedicated development database. A branch copied from an existing branch can include its existing data and migration history; creating a branch does not necessarily produce an empty database. Flyway applies pending migrations automatically when the backend starts. Some historical migrations refresh Mission data, delete Mission assignments, and reset Explorer reward balances; do not point a new setup at shared data without reviewing the pending migrations.

### 2. Configure the backend

Create `backend/peaks/.env` with your own connection details:

```dotenv
DB_URL='jdbc:postgresql://<host>/<database>?sslmode=require'
DB_USERNAME='<database-user>'
DB_PASSWORD='<database-password>'
NEON_AUTH_URL='https://<your-neon-auth-base-url>'
```

Replace every placeholder in the example:

| Placeholder | Where to get the value |
| --- | --- |
| `<host>` | Hostname in the Neon Console's **Connect** details. |
| `<database>` | Database name selected in those connection details. |
| `<database-user>` | Role selected in those connection details. |
| `<database-password>` | Password for that role, available in the connection details. |
| `<your-neon-auth-base-url>` | Auth base URL for the matching Neon database branch. |

Neon's PostgreSQL connection string contains these values in a form like `postgresql://USER:PASSWORD@HOST/DATABASE?...`. Peaks uses a **JDBC** URL instead: put only the host and database into `DB_URL`, keep `sslmode=require`, and put the role and password in `DB_USERNAME` and `DB_PASSWORD` separately. Do not copy the entire PostgreSQL connection string into `DB_URL` or leave the `<...>` placeholders in place. If your password is URL-encoded in the connection string, use the actual password value for `DB_PASSWORD`.

The Bash startup scripts source this file, so values must use valid shell syntax; a value containing a single quote requires appropriate shell escaping. Keep this file private; it is ignored by Git. Never put database credentials in a frontend environment variable.

### 3. Configure the frontend

Create `frontend/.env.local` and replace the placeholder with the same Neon Auth base URL used by the backend:

```dotenv
VITE_NEON_AUTH_URL=https://<your-neon-auth-base-url>
```

<<<<<<< HEAD
The `VITE_` URL is exposed to the browser and must not contain a secret. Restart the frontend after changing it.
=======
The `VITE_` URL is exposed to the browser and must not contain a secret. Restart the frontend after changing it. If Vite starts on a different port, add that exact origin to Neon Auth's trusted origins.
>>>>>>> 4aa505d40e6337a9cd8724ba5b6f6e177eec7669

When starting both services with `start-dev.sh`, the script also exports the backend's `NEON_AUTH_URL` as `VITE_NEON_AUTH_URL`, so both services use the same Auth branch. Keep `frontend/.env.local` configured for times when you run Vite separately.

### 4. Install and start the app

From the repository root in Bash or Git Bash:

```bash
cd frontend
npm ci
cd ..
bash ./start-dev.sh
```

Open the local URL printed by Vite, usually `http://localhost:5173`. The startup script loads and validates the required values from `backend/peaks/.env`, starts the Spring Boot backend on port `8080`, waits for it, and then starts Vite. The Vite development server forwards `/api` requests to the backend. Press `Ctrl+C` to stop the services.

If the backend fails to start, check the backend log path printed by the script, the local environment variables, the database connection, and whether port `8080` is already in use.

### 5. Create an Explorer

Sign up or sign in through the app, complete email verification as configured, and create an Explorer profile. Existing seeded Explorer profiles are not automatically linked to a new authentication account.

## Database tables and seed data

On backend startup, Flyway checks the database's migration history and applies pending scripts in `backend/peaks/src/main/resources/db/migration` in version order. On a fresh database, these scripts create the Peaks tables and seed prototype data, including Missions, labels, sample Explorer profiles, and Marketplace items. They also create tables for assignments, Expedition participation, rewards, purchases, and featured Journey masteries.

Successfully applied versioned migrations are recorded in `flyway_schema_history` and are not normally run again on every startup. Sample Explorer profiles are separate from sign-in accounts. Neon Auth has its own setup and authentication data; the Peaks migrations do not create a ready-to-use login.

The optional `backend/peaks/scripts/reset_and_seed_demo.sql` script is not run automatically. It deletes existing Peaks application data and replaces it with fictional demo data; use it only with a dedicated development database. It leaves Neon Auth accounts and object-storage files in place, so existing users would need new Explorer profiles afterward.

## Optional profile photo storage

Profile photo uploads require a private S3-compatible bucket and credentials. Add these settings to `backend/peaks/.env` if using Neon Object Storage:

```dotenv
AWS_ENDPOINT_URL_S3='https://<storage-endpoint>'
AWS_REGION='us-east-2'
AWS_ACCESS_KEY_ID='<access-key>'
AWS_SECRET_ACCESS_KEY='<secret-key>'
NEON_PHOTO_BUCKET='<private-bucket>'
```

Restart the backend after changing these values. Without storage configured, the rest of the app can run, but photo uploads are unavailable. The UI accepts JPEG and PNG images up to 5 MB and 4096 pixels per dimension.

