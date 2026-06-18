# OpenFin Backend

Express 5 + MongoDB (Mongoose) REST API for the OpenFin personal-finance Android app.

## Run locally
```bash
npm install
npm start          # node index.js — listens on $PORT (default 5000)
```

## Deploy (Render)
- **Build command:** `npm install`
- **Start command:** `node index.js`
- **Runtime:** Node (auto-detected). `PORT` is injected by Render.
- Config (DB connection string, JWT signing secrets, mail credentials, Google client ID) lives in `src/config/.env`, which is committed deliberately for this graduation project so the deploy is turnkey.

The database is a free MongoDB Atlas M0 cluster (see `DB_URL`); ensure Atlas **Network Access** allows `0.0.0.0/0` so the host can connect.

## Health check
`GET /` → `{ "message": "Done" }`
