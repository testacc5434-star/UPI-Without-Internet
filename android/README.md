# Android App (Phase 3)

Customer-facing Payplus mobile app — **not started yet**.

Will connect to the same backend APIs in `dashboard/backend/`:

- `POST /api/auth/login`
- `GET /api/mesh/availability`
- `POST /api/wallet/load` / `/api/wallet/pay`
- Mesh payment → encrypt locally → bridge → `POST /api/bridge/ingest`

**Planned stack:** Android Studio, Kotlin, Retrofit, Room (offline wallet cache)
