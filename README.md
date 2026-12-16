# ZX GLORY OB56

Native Android (Kotlin + Jetpack Compose) Free Fire Guild Glory telemetry console and authorized HTTPS backend management client.

## Features

- **Dark Terminal UI**: Black & dark navy palette (`#06090F` / `#0D1524`) with neon cyan telemetry text, pulsing green connection indicators, and yellow tactical highlights.
- **Region & Routing**: Switch between **BD** and **IND** nodes with live **BD DIRECT** status indicators.
- **In-App OVERLAY HUD**: Toggleable floating telemetry overlay inside the app window (zero `SYSTEM_ALERT_WINDOW` permission required).
- **Guild ID Validation & Dispatch**: Enforces 8–12 digit numeric Guild IDs before transmitting to your configured HTTPS backend.
- **Live Terminal Logs & Persistent History**: Bounded monospace `LOGS` viewport (180 entries max for 4GB RAM devices) and Room-backed persistent request history.
- **Modular HTTPS Backend Layer**: Retrofit 2 + OkHttp 4 + Moshi with TLS 1.2+ enforcement, configurable request timeouts, redacted `Authorization` header logging, `ConnectivityManager` network monitoring, and deterministic error mapping.
- **Compliance**: Strictly uses your configured authorized HTTPS backend. Does not include unauthorized game APIs, automated gameplay, security bypasses, or fake Glory transactions.

## Authorized Backend API Contract

Configure your HTTPS base URL and optional Bearer token inside the **Settings** tab:

- `GET /v1/health?country=BD|IND`
  - Returns JSON: `{ "status": "OK", "region": "BD", "bd_direct_available": true, "api_version": "1.0" }`
- `POST /v1/guild/glory-sync`
  - Request JSON:
    ```json
    {
      "guild_id": "3048291045",
      "country": "BD",
      "bd_direct": true,
      "overlay_mode": false,
      "client_build": "ZX_GLORY_OB56",
      "timestamp_utc": 1765900000
    }
    ```
  - Response JSON:
    ```json
    {
      "status": "ACKNOWLEDGED",
      "request_id": "req_12345",
      "guild_id": "3048291045",
      "guild_name": "ALPHA SQUAD",
      "glory_points": 148500,
      "member_count": 42,
      "route_node": "BD-DAC-01",
      "message": "Synced via authorized backend"
    }
    ```

## Build & Installation

### 1. Debug APK Build
```bash
./gradlew :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

### 2. Run Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### 3. Release APK Build
Set your keystore environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) or use Android Studio **Build > Generate Signed Bundle / APK**, then run:
```bash
./gradlew :app:assembleRelease
```
Output APK: `app/build/outputs/apk/release/app-release.apk`
