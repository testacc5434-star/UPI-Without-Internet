# Deploy Payplus Backend to Render

Step-by-step guide to put the backend online so the Android app works on any phone (no laptop IP needed).

---

## What you need

1. **GitHub repo** (already set up): `https://github.com/testacc5434-star/UPI-Without-Internet.git`
2. **MongoDB Atlas** connection string (same one used locally in `application-secrets.properties`)
3. **Render account** (free): [render.com](https://render.com)

---

## Step 1 — Get your MongoDB URI

1. Open your local file (do **not** commit this):
   `dashboard/backend/src/main/resources/application-secrets.properties`
2. Copy the full line value for `spring.data.mongodb.uri=...`

   Or from **MongoDB Atlas** → Database → Connect → Drivers → copy connection string.

3. Replace `<password>` with your real Atlas password if needed.

Example format:
```
mongodb+srv://testacc5434_db_user:YOUR_PASSWORD@cluster0.xxxxx.mongodb.net/payplus?retryWrites=true&w=majority
```

---

## Step 2 — Push latest code to GitHub

Render deploys from GitHub. Push any pending changes:

```powershell
cd "C:\Users\dasmi\OneDrive\college project\UPI_Without_Internet-main"
git add render.yaml run-backend.bat
git commit -m "Prepare Render deployment config"
git push origin main
```

(Android changes can be pushed later — Render only needs the backend.)

---

## Step 3 — Create Render Web Service

1. Go to [dashboard.render.com](https://dashboard.render.com)
2. Sign up / log in (use **Sign in with GitHub**)
3. Click **New +** → **Blueprint**
4. Connect your GitHub account if asked
5. Select repo: **UPI-Without-Internet**
6. Render reads `render.yaml` at the repo root
7. When prompted for **SPRING_DATA_MONGODB_URI**, paste your MongoDB Atlas URI
8. Click **Apply** / **Create**

**Alternative (manual):**
- **New +** → **Web Service** → select repo
- Root directory: `dashboard/backend`
- Build: `./mvnw -DskipTests clean package`
- Start: `java -Dserver.port=$PORT -Dspring.profiles.active=prod -jar target/*.jar`
- Add env var: `SPRING_DATA_MONGODB_URI` = your Atlas URI

---

## Step 4 — Wait for deploy

- First build takes **5–10 minutes** (Maven downloads dependencies)
- Status should become **Live** with a URL like:
  ```
  https://payplus-backend-xxxx.onrender.com
  ```

---

## Step 5 — Test

Open in browser:

```
https://YOUR-SERVICE-NAME.onrender.com
```

You should see the **admin dashboard**.

Test API:
```
https://YOUR-SERVICE-NAME.onrender.com/api/mesh/availability?nearbyDevices=0
```

> **Free tier:** Server sleeps after ~15 min idle. First request after sleep may take 30–60 seconds.

---

## Step 6 — MongoDB Atlas network access

If deploy succeeds but DB connection fails:

1. MongoDB Atlas → **Network Access**
2. Add **0.0.0.0/0** (allow from anywhere) for Render

---

## After deploy — Android app

Once you have the Render URL, we will:

1. Remove **Server URL** from login screen
2. Set that URL in `android/app/build.gradle` (release build)
3. Rebuild APK — users only enter VPA + password

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Build failed on Render | Check build logs; ensure Java 21 is selected |
| MongoDB connection error | Verify `SPRING_DATA_MONGODB_URI` and Atlas IP whitelist |
| 502 / service unavailable | Wait for cold start (free tier) |
| Works locally, not on Render | Env var name must be exactly `SPRING_DATA_MONGODB_URI` |

---

## Your Render URL (fill in after deploy)

```
https://________________________.onrender.com/
```

Save this — needed for the Android app release build.
