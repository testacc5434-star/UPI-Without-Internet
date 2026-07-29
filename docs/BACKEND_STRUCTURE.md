# Payplus Backend Structure

Organized Spring Boot backend for **Payplus — Offline Digital Payments**.

## Package layout

```
dashboard/backend/src/main/java/com/demo.upimesh/
├── UpiMeshApplication.java          # Spring Boot entry point
│
├── config/                          # Cross-cutting configuration
│   ├── AppConfig.java               # Scheduling enable
│   ├── DataSeeder.java              # Demo accounts on startup
│   └── WebConfig.java               # CORS for /api/**
│
├── controller/
│   ├── api/                         # REST APIs (JSON)
│   │   ├── AccountController.java   # GET /api/accounts, /api/transactions
│   │   ├── AuthController.java      # POST /api/auth/login, GET /api/auth/me
│   │   ├── WalletController.java    # POST /api/wallet/load, /pay, GET /sync
│   │   ├── MeshController.java      # GET /api/mesh/state, /availability
│   │   ├── BridgeController.java    # POST /api/bridge/ingest (production)
│   │   └── DemoController.java      # GET /api/server-key, demo send, mesh flush
│   └── web/
│       └── DashboardController.java # Serves Angular admin dashboard at /
│
├── domain/
│   ├── entity/                      # JPA entities (DB tables)
│   │   ├── Account.java             # bankBalance + walletBalance
│   │   ├── Transaction.java         # ledger with mode + status
│   │   └── User.java                # login users (demo)
│   ├── dto/                         # Request/response payloads
│   │   ├── MeshPacket, PaymentInstruction
│   │   ├── LoginRequest, AuthResponse
│   │   ├── WalletLoadRequest, WalletPayRequest
│   │   ├── MeshAvailabilityResponse, DemoSendRequest
│   └── enums/
│       ├── PaymentMode              # MESH | WALLET
│       ├── TransactionStatus        # SETTLED | REJECTED | EXPIRED
│       ├── MeshIndicatorStatus      # GREEN | YELLOW | RED
│       └── UserRole                 # CUSTOMER | ADMIN
│
├── repository/                      # Spring Data JPA
│   ├── AccountRepository.java
│   ├── TransactionRepository.java
│   └── UserRepository.java
│
└── service/
    ├── auth/
    │   └── AuthService.java         # Demo login + token validation
    ├── crypto/
    │   ├── HybridCryptoService.java # RSA-OAEP + AES-GCM
    │   └── ServerKeyHolder.java     # Server RSA key pair
    ├── mesh/
    │   ├── VirtualDevice.java       # Simulated phone in mesh
    │   ├── MeshSimulatorService.java# Gossip + bridge collection
    │   ├── MeshPacketFactory.java   # Encrypt payment → packet
    │   ├── MeshAvailabilityService.java  # Green/yellow/red indicator
    │   └── DemoService.java         # Demo packet creation
    ├── settlement/
    │   ├── IdempotencyService.java  # Duplicate packet dedup
    │   ├── SettlementService.java   # MESH + WALLET settlement
    │   └── BridgeIngestionService.java   # Decrypt, validate, settle
    └── wallet/
        └── WalletService.java       # Load wallet, instant wallet pay
```

## API endpoints

| Method | Path | Purpose |
|--------|------|---------|
| GET | `/api/server-key` | Public key for phone-side encryption |
| POST | `/api/auth/login` | Demo login (returns token) |
| GET | `/api/auth/me` | Validate Bearer token |
| GET | `/api/accounts` | List accounts (bank + wallet balances) |
| GET | `/api/transactions` | Last 20 transactions |
| POST | `/api/wallet/load` | Move bank → wallet |
| POST | `/api/wallet/pay` | Instant offline wallet payment |
| GET | `/api/mesh/availability` | Mesh indicator (GREEN/YELLOW/RED) |
| GET | `/api/mesh/state` | Simulator device snapshot |
| POST | `/api/mesh/gossip` | Run one gossip round |
| POST | `/api/mesh/flush` | Bridge nodes upload to backend |
| POST | `/api/mesh/reset` | Clear mesh + idempotency cache |
| POST | `/api/bridge/ingest` | **Production** bridge upload endpoint |
| POST | `/api/demo/send` | Create + inject encrypted packet |

## Profiles

| Profile | Database | Config |
|---------|----------|--------|
| `prod` (default) | **MongoDB Atlas** | `application-prod.properties` + `MONGODB_URI` env var |

H2 and MySQL have been removed. All data persists in MongoDB Atlas.

Set connection string in:
- **Local:** `src/main/resources/application-secrets.properties` (gitignored)
- **Render:** `MONGODB_URI` environment variable

Format:
```
mongodb+srv://USER:PASS@cluster0.xxxxx.mongodb.net/payplus?retryWrites=true&w=majority
```

## Demo credentials

| VPA | Password | Role |
|-----|----------|------|
| alice@demo | 1234 | CUSTOMER |
| bob@demo | 1234 | CUSTOMER |
| admin@demo | admin | ADMIN |

## Run locally

```bash
cd dashboard/backend
./mvnw spring-boot:run
# Dashboard: http://localhost:8080
# Tests:     ./mvnw test
```

Rebuild admin UI after frontend changes:

```bash
cd dashboard/frontend
npm install && npm run build
```

## Android integration (Phase 3)

The Android app should call only `/api/**` endpoints — never connect to the database directly. Key flows:

1. **Login** → `POST /api/auth/login`
2. **Mesh check** → `GET /api/mesh/availability?nearbyDevices=N`
3. **Wallet load** (online) → `POST /api/wallet/load`
4. **Wallet pay** (offline-capable) → `POST /api/wallet/pay`
5. **Mesh pay** → encrypt locally, gossip via BLE, bridge → `POST /api/bridge/ingest`
