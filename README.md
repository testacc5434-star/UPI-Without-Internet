# Payplus — Offline Digital Payments

College project: offline UPI-style payments via mesh networking and pre-loaded wallet.

**Team:** Dasmita Gowari, Atharva Patil, Amit Ghule

## Project structure

```
payplus/
├── dashboard/
│   ├── backend/     Spring Boot API + MongoDB Atlas + serves admin UI
│   └── frontend/    Angular admin dashboard
├── android/         Mobile app (Java — login, wallet, mesh indicator)
└── docs/            SRS, PPT generators, architecture notes
```

## Quick start

### 1. Backend (requires MongoDB Atlas connection)

Copy `dashboard/backend/src/main/resources/application-secrets.properties.example` to `application-secrets.properties` and paste your Atlas URI.

```powershell
cd dashboard/backend
.\mvnw.cmd spring-boot:run
```

Open **http://localhost:8080**

### 2. Frontend (rebuild after UI changes)

```powershell
cd dashboard/frontend
npm install
npm run build
```

Build output goes to `dashboard/backend/src/main/resources/static/`.

### 3. Tests

```powershell
cd dashboard/backend
.\mvnw.cmd test
```

## Deploy (Render)

1. Push this repo to GitHub
2. Create Render Web Service from repo
3. Set `SPRING_DATA_MONGODB_URI` environment variable
4. Render uses `render.yaml` at repo root

## Docs

- [Backend structure & APIs](docs/BACKEND_STRUCTURE.md)
- Generated SRS/PPT: run scripts in `docs/`

## Demo accounts

| VPA | Password |
|-----|----------|
| alice@demo | 1234 |
| bob@demo | 1234 |
| admin@demo | admin |
