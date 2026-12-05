# iOS UI Launcher

An Android launcher that replicates iOS 18/26 UI exactly — Dynamic Island, Liquid Glass, Lock Screen, Notification Panel, Control Center, App Library, and more.

## Features

### Core UI
- **Home Screen** — iOS-style paginated grid, 4x5 icons, folders, drag-to-rearrange
- **App Library** — Auto-categorized (Social, Productivity, Entertainment, etc.) + alphabetical list
- **Dock** — 4 main apps + recent app indicator, liquid glass pill background
- **Page Indicator** — Animated dots at bottom

### Dynamic Island
- Media playback (title, artist, album art, play/pause, progress)
- Phone calls (incoming/outgoing/connected, contact photo)
- Timers, Face ID, AirDrop, Charging, Silent mode
- Smooth expand/collapse animations with OvershootInterpolator

### Liquid Glass (OpenGL ES 2.0)
- Multi-layer frosted glass blur simulation
- Chromatic aberration (RGB shift)
- Normal-map distortion with animated noise
- Specular highlights (view-dependent)
- Depth-aware tinting
- Runs at 60fps on mid-range devices (no live screen capture)

### Overlays (SYSTEM_ALERT_WINDOW)
- **Notification Panel** — Pull down from top-left, grouped notifications, swipe to dismiss
- **Control Center** — Swipe down from top-right, connectivity, system, brightness/volume sliders, media, HomeKit
- **Lock Screen Overlay** — Time/date, notifications, camera/flashlight shortcuts, swipe up to unlock, biometric prompt
- **Status Bar** — Time, battery, signal, WiFi, Bluetooth, VPN, alarm, location

### System Integration
- NotificationListenerService for notifications
- MediaController for Dynamic Island media
- TelecomManager/CallScreeningService for calls
- BroadcastReceivers for battery, connectivity, screen on/off, boot
- BiometricPrompt for lock screen unlock

## Requirements

- Android 7.0 (API 24) — Target: Android 14 (API 34)
- Launcher permission (HOME category)
- SYSTEM_ALERT_WINDOW (overlay permission)
- Notification access (for Notification Panel)
- Media projection (optional, for live screen color sampling)

## Building

### Local Build
```bash
./gradlew assembleDebug    # Debug APK
./gradlew assembleRelease  # Release APK (requires keystore)
```

### GitHub Actions
1. Push to GitHub
2. Go to Actions tab → "Build APK" → "Run workflow"
3. Choose `release` or `debug`
4. Download APK from artifacts

### Release Signing
Set these GitHub secrets:
- `KEYSTORE_PATH` — Path to keystore in repo (or base64 encoded)
- `KEYSTORE_PASSWORD` — Keystore password
- `KEY_ALIAS` — Key alias
- `KEY_PASSWORD` — Key password

Or set environment variables locally:
```bash
export KEYSTORE_PATH=~/keystore.jks
export KEYSTORE_PASSWORD=******
export KEY_ALIAS=my-key
export KEY_PASSWORD=******
./gradlew assembleRelease
```

## Project Structure

```
app/
├── src/main/
│   ├── java/com/iosuilauncher/
│   │   ├── data/           # Room database, repositories, models
│   │   ├── di/             # Hilt modules
│   │   ├── glass/          # LiquidGlassRenderer (OpenGL ES)
│   │   ├── island/         # DynamicIslandView
│   │   ├── notification/   # NotificationPanelView
│   │   ├── controlcenter/  # ControlCenterView
│   │   ├── lockscreen/     # LockScreenOverlayView
│   │   ├── statusbar/      # StatusBarOverlayView
│   │   ├── overlay/        # OverlayService (manages all overlays)
│   │   ├── service/        # NotificationListener, MediaController, Telecom
│   │   ├── receiver/       # Boot, Screen, Connectivity, Battery
│   │   ├── ui/launcher/    # LauncherActivity, Dock, Pages, AppLibrary, Folder, Search
│   │   └── util/           # ScreenUtils
│   ├── res/
│   │   ├── layout/         # XML layouts
│   │   ├── drawable/       # Vector icons, backgrounds
│   │   ├── values/         # Colors, strings, themes
│   │   └── xml/            # Backup rules, data extraction
│   └── AndroidManifest.xml
├── build.gradle.kts
└── proguard-rules.pro
```

## Permissions Explained

| Permission | Purpose |
|------------|---------|
| `SYSTEM_ALERT_WINDOW` | Draw Dynamic Island, Notification Panel, Control Center, Lock Screen, Status Bar overlays |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Read notifications for custom Notification Panel |
| `FOREGROUND_SERVICE_MEDIA_PROJECTION` | Optional: live screen capture for adaptive status bar icons |
| `READ_PHONE_STATE` | Signal strength for status bar |
| `USE_BIOMETRIC` | Fingerprint/Face unlock on lock screen |

## Known Limitations (Overlay Approach)

| Feature | Status | Notes |
|---------|--------|-------|
| Real Lock Screen replacement | ❌ | Overlay draws OVER system lock screen. Real one still handles secure unlock. |
| Real Status Bar hiding | ❌ | Can draw over it, but swipe-down still opens system shade. |
| Notification heads-up | ⚠️ | System heads-ups still appear over overlay. |
| Live screen color sampling | ⚠️ | Requires MediaProjection consent dialog every boot. Heavy on battery. |
| Control Center system toggles | ⚠️ | Some toggles (cellular, VPN) require system app/root. |

## Target Device: Samsung Galaxy A21s
- Android 12 (API 31)
- Exynos 850 (8 cores, Mali-G52)
- 720x1600 display
- 3GB/4GB RAM

Optimized for this hardware:
- Liquid Glass shader uses minimal texture lookups
- RecyclerView with ViewHolder pooling
- Coroutine-based background work
- No heavy allocations in draw loops

## License

MIT License — Use freely, modify, distribute.