# Payplus Android App (Java)

Customer-facing mobile app for **Payplus — Offline Digital Payments**.

## Features

### Phase 1
- Login with demo VPA (`alice@demo` / `1234`)
- Mesh indicator (green / yellow / red)
- Bank + wallet balances
- Load wallet (online)
- Pay from wallet (instant)
- Local Room cache for last known balances
- Transaction history from backend

### Phase 2
- **Hybrid encryption** on device (RSA-OAEP + AES-GCM, matches backend)
- Server public key fetch/cache from `/api/server-key`
- **Local mesh simulator** — virtual devices gossip encrypted packets
- **Bridge upload** to `/api/bridge/ingest` when online
- Mesh Pay + Mesh Hub screens

## Tech stack

| Layer | Technology |
|-------|------------|
| Language | **Java 17** |
| UI | Material 3, View Binding |
| Networking | Retrofit 2 + Gson |
| Local storage | Room (wallet cache + mesh packets) |
| Crypto | Java Cryptography Extension (JCE) |

## Open in Android Studio

1. Open Android Studio → **Open** → select the `android/` folder
2. Wait for Gradle sync to finish
3. Start backend: `cd dashboard/backend && .\mvnw.cmd spring-boot:run`
4. Run app on **emulator** (API 24+) or physical device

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
│   ├── crypto/        HybridCryptoService, ServerKeyCache
│   ├── data/          SessionManager, Room cache
│   ├── mesh/          Packet store, gossip simulator, bridge upload
│   ├── ui/            Activities (Login, Home, Load, Pay, Mesh)
│   └── util/          API helpers
└── app/src/main/res/  Layouts, themes, strings
```

## Demo flow (Phase 1)

1. Sign in as `alice@demo`
2. Check mesh indicator on home screen
3. **Load wallet** — move ₹ from bank → wallet
4. **Pay from wallet** — send to `bob@demo` with PIN `1234`
5. Pull to refresh — see updated balances and transactions

## Demo flow (Phase 2 — mesh payment)

1. Sign in as `alice@demo` (backend must be running for server key fetch)
2. **Mesh pay** — enter amount + PIN, tap **Create encrypted packet**
   - Fetches server public key, encrypts payment instruction, stores packet on `phone-self`
3. **Mesh hub** — tap **Gossip once** (repeat 2–3 times)
   - Watch packet counts spread to `stranger-1`, `stranger-2`, `phone-bridge`
4. **Bridge upload** — sends packets from `phone-bridge` to `/api/bridge/ingest`
   - Backend decrypts, validates PIN hash, settles payment
5. Return to home — pull to refresh — see new transaction and updated balances

> **Note:** Server key fetch needs network once. Packet creation and gossip work fully offline after the key is cached.

## Virtual mesh devices

| Device ID | Role |
|-----------|------|
| `phone-self` | Your phone — creates packets |
| `stranger-1` | Offline relay |
| `stranger-2` | Offline relay |
| `phone-bridge` | Has connectivity — uploads to backend |
