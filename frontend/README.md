# React + TypeScript + Vite

## Start both services on Windows

From the repository root in PowerShell, run:

```powershell
powershell -ExecutionPolicy Bypass -File .\start-dev.ps1
```

The script reads `backend/peaks/.env`, starts the backend, and then starts Vite.
Open the local URL Vite prints (usually http://localhost:5173). Press Ctrl+C to
stop both services. The script prints the paths to the backend log files. Java,
Node.js, frontend dependencies, and the backend `.env` must already be set up.

For Bash (including Git Bash), run `bash ./start-dev.sh` from the repository
root instead. It uses the existing backend `.env` file and starts Vite after the
backend is ready. Press Ctrl+C to stop the services.

## Neon Auth setup

Enable Managed Better Auth on the same Neon database branch, configure the frontend
origin as a trusted domain, and enable email/password sign-in and email verification.
In Settings > Better Auth, enable Sign-up with Email and Verify at Sign-up, and
choose verification codes. Neon sends the initial code and the app supports resending
it from the verification screen or from sign-in. Verification must be required on
the server; the code-entry screen alone does not enforce it. Neon supports codes
with its shared email provider or a custom provider. Verify these settings on each
branch before deploying. In
`backend/peaks/.env`, set `NEON_AUTH_URL` to the Auth Base URL shown in Neon.
In `frontend/.env.local`, set `VITE_NEON_AUTH_URL` to the same URL. Restart both
services after changing these values. The Auth URL is public configuration; do
not put database credentials or Neon API keys in frontend environment variables.

New users create a separate explorer profile after signing in. Existing seed
profiles are not automatically linked. Auth is branch-specific: use matching
Auth and database settings for each environment. Neon Auth uses cross-site cookies;
for browsers that block those cookies, configure a supported same-site proxy or
custom domain before deployment.

## Profile photos

Create a private Neon Object Storage bucket on the same branch as the database.
Add the branch's S3 endpoint and credentials to `backend/peaks/.env`:

```dotenv
AWS_ENDPOINT_URL_S3=https://your-storage-endpoint
AWS_REGION=us-east-2
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
NEON_PHOTO_BUCKET=your-private-bucket
```

Keep storage credentials on the backend only. The profile screen accepts JPEG and
PNG images up to 5 MB and 4096 pixels per dimension. Photos are available to
signed-in users in the explorer directory. Restart the backend after configuration.

This template provides a minimal setup to get React working in Vite with HMR and some Oxlint rules.

Currently, two official plugins are available:

- [@vitejs/plugin-react](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react) uses [Oxc](https://oxc.rs)
- [@vitejs/plugin-react-swc](https://github.com/vitejs/vite-plugin-react/blob/main/packages/plugin-react-swc) uses [SWC](https://swc.rs/)

## React Compiler

The React Compiler is not enabled on this template because of its impact on dev & build performances. To add it, see [this documentation](https://react.dev/learn/react-compiler/installation).

## Expanding the Oxlint configuration

If you are developing a production application, we recommend enabling type-aware lint rules by installing `oxlint-tsgolint` and editing `.oxlintrc.json`:

```json
{
  "$schema": "./node_modules/oxlint/configuration_schema.json",
  "plugins": ["react", "typescript", "oxc"],
  "options": {
    "typeAware": true
  },
  "rules": {
    "react/rules-of-hooks": "error",
    "react/only-export-components": ["warn", { "allowConstantExport": true }]
  }
}
```

See the [Oxlint rules documentation](https://oxc.rs/docs/guide/usage/linter/rules) for the full list of rules and categories.
