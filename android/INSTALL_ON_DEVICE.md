# Install Payplus on Your Android Phone

Step-by-step guide to build and install the app on a **real device** for testing.

---

## Status checklist

| Feature | Status |
|---------|--------|
| Backend (Spring Boot + MongoDB) | Done |
| Android login | Done |
| Mesh indicator | Done |
| Load wallet / Pay from wallet | Done |
| Mesh payment on phone (encrypt + gossip + bridge) | Done (Phase 2) |

---

## What you need

1. **Android Studio** (latest) — [developer.android.com/studio](https://developer.android.com/studio)
2. **Android phone** (Android 7.0+ / API 24+)
3. **USB cable** (or same Wi‑Fi for wireless debugging)
4. **Backend running** on your laptop

---

## Step 1 — Start the backend on your laptop

```powershell
cd "C:\Users\dasmi\OneDrive\college project\UPI_Without_Internet-main\dashboard\backend"
.\mvnw.cmd spring-boot:run
```

Wait until you see: `Started UpiMeshApplication`

Test in browser on laptop: **http://localhost:8080**

---

## Step 2 — Find your laptop IP address

On Windows PowerShell:

```powershell
ipconfig
```

Look for **IPv4 Address** under your Wi‑Fi adapter, e.g. `192.168.1.42`

Your phone will use: **`http://192.168.1.42:8080/`** (replace with your IP)

> Phone and laptop must be on the **same Wi‑Fi network**.

---

## Step 3 — Open project in Android Studio

1. Open **Android Studio**
2. **File → Open**
3. Select folder: `UPI_Without_Internet-main\android`
4. Wait for **Gradle Sync** to finish (first time may take 5–10 minutes)

If Gradle asks to create wrapper / download SDK — click **Accept**.

---

## Step 4 — Enable USB debugging on phone

1. **Settings → About phone → Build number** — tap 7 times (enables Developer options)
2. **Settings → Developer options → USB debugging** — turn **ON**
3. Connect phone to laptop with USB
4. On phone, tap **Allow** when asked to trust this computer

In Android Studio top bar, your phone name should appear in the device dropdown.

---

## Step 5 — Install and run

1. Select your **phone** in the device dropdown (not emulator)
2. Click the green **Run ▶** button
3. App installs and opens on your phone

---

## Step 6 — Login on phone

On the login screen:

| Field | Value |
|-------|--------|
| **Server URL** | `http://YOUR_LAPTOP_IP:8080/` (e.g. `http://192.168.1.42:8080/`) |
| **VPA** | `alice@demo` |
| **Password** | `1234` |

Tap **Sign in**.

---

## Step 7 — Test the demo flow

### Phase 1 (wallet)
1. Home screen — check **mesh indicator** (green/yellow/red dot)
2. **Load wallet** — move ₹ from bank to wallet
3. **Pay from wallet** — send to `bob@demo`, PIN `1234`
4. Pull down to **refresh** — see updated balances and transactions

### Phase 2 (mesh payment)
1. **Mesh pay (offline encrypt)** — amount e.g. ₹50, PIN `1234`, receiver `bob@demo`
2. **Mesh hub** — tap **Gossip once** until `phone-bridge` shows packet(s)
3. **Bridge upload** — backend must be running; check log for `SETTLED` or `DUPLICATE`
4. Pull to refresh on home — transaction should appear

See [README.md](README.md) for full mesh demo details.

---

## Alternative — Install APK without USB (share file)

1. In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. APK path: `android/app/build/outputs/apk/debug/app-debug.apk`
3. Copy APK to phone (WhatsApp, Google Drive, USB)
4. On phone: open APK → **Install unknown app** (allow from Files/WhatsApp)
5. Open **Payplus** app

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Login fails / network error | Check backend is running; use correct laptop IP; same Wi‑Fi |
| Connection refused | Windows Firewall — allow port **8080** for Java |
| Gradle sync failed | Install SDK 34 in Android Studio SDK Manager |
| Phone not detected | Reinstall USB driver; try another cable; enable USB debugging |
| Works on emulator but not phone | Emulator uses `10.0.2.2`; phone needs real laptop IP |

### Allow firewall (Windows)

```powershell
netsh advfirewall firewall add rule name="Payplus Backend 8080" dir=in action=allow protocol=TCP localport=8080
```

---

## After Render deploy (optional)

When backend is on Render, use:

```
https://your-app-name.onrender.com/
```

as Server URL on login (HTTPS — no firewall issues).
