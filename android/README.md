# Payplus Android App (Java)

Customer-facing mobile app for **Payplus — Offline Digital Payments**.

## Features (Phase 1)

- Login with demo VPA (`alice@demo` / `1234`)
- Mesh indicator (green / yellow / red)
- Bank + wallet balances
- Load wallet (online)
- Pay from wallet (instant)
- Local Room cache for last known balances
- Transaction history from backend

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | **Java 17** |
| UI | Material 3, View Binding |
| Networking | Retrofit 2 + Gson |
| Local storage | Room |

## Open in Android Studio

1. Open Android Studio → **Open** → select the `android/` folder
2. Wait for Gradle sync to finish
3. Start backend: `cd dashboard/backend && .\mvnw.cmd spring-boot:run`
4. Run app on **emulator** (API 24+)

## Server URL

| Device | URL |
|--------|-----|
| Android Emulator | `http://10.0.2.2:8080/` (default) |
| Physical phone (same Wi‑Fi) | `http://YOUR_LAPTOP_IP:8080/` |
| Render deploy | `https://your-app.onrender.com/` |

Change URL on the login screen before signing in.

## Project structure

```
android/
├── app/src/main/java/com/payplus/app/
│   ├── api/           Retrofit client + DTOs
│   ├── data/          SessionManager, Room cache
│   ├── ui/            Activities (Login, Home, Load, Pay)
│   └── util/          API helpers
└── app/src/main/res/  Layouts, themes, strings
```

## Demo flow

1. Sign in as `alice@demo`
2. Check mesh indicator on home screen
3. **Load wallet** — move ₹ from bank → wallet
4. **Pay from wallet** — send to `bob@demo` with PIN `1234`
5. Pull to refresh — see updated balances and transactions

## Coming next (Phase 2)

- Mesh payment encryption on device
- BLE gossip simulation
- Bridge upload to `/api/bridge/ingest`
