# Custom Cursor — Android 15 App

Configure mouse cursor shapes and colors, try native arrow icons in Live Preview, and experiment with an accessibility overlay.

---

## Architecture Overview

```
com.customcursor.app/
├── MainActivity.kt                      ← Single-activity Compose host
├── model/CursorConfig.kt                ← Data model (shape, size, colors, opacity)
├── viewmodel/CursorViewModel.kt         ← State + DataStore persistence
├── ui/
│   ├── theme/  Color.kt, Theme.kt       ← Material You dark theme
│   ├── screens/DashboardScreen.kt       ← Main Compose dashboard UI
│   └── components/
│       ├── CursorPreviewCanvas.kt       ← Animated live cursor preview
│       └── ColorPickerDialog.kt         ← Color swatch + hex input picker
├── accessibility/
│   └── CursorAccessibilityService.kt   ← METHOD 1: Overlay via AccessibilityService
├── service/
│   ├── CursorOverlayService.kt          ← Foreground service (keeps overlay alive)
│   └── BootReceiver.kt                  ← Auto-start on reboot
└── shizuku/
    └── ShizukuCursorHelper.kt           ← Android 15 compatibility notice
```

---

## Method 1: Accessibility Service + Overlay (No Root)

**How it works:**
1. `CursorAccessibilityService` registers as an Android Accessibility Service
2. On connect it adds a `TYPE_ACCESSIBILITY_OVERLAY` transparent window via `WindowManager`
3. The overlay window captures `MotionEvent` with `SOURCE_MOUSE` to track raw cursor X/Y coordinates
4. On each mouse move it calls `invalidate()` and redraws the custom cursor shape in `onDraw()`
5. Config updates are delivered via a local `BroadcastReceiver` — no service restart needed

**Permissions needed:**
- `BIND_ACCESSIBILITY_SERVICE` (granted by the user in Settings → Accessibility)
- `SYSTEM_ALERT_WINDOW` (for the overlay window)
- `FOREGROUND_SERVICE` (to keep service alive)

**Limitation** — A non-touchable overlay may receive no mouse hover events and cannot reliably hide the native cursor. Test movement on your device.

---

## Method 2 — Shizuku compatibility on Android 15

Stock [Android 15 IInputManager](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-15.0.0_r1/core/java/android/hardware/input/IInputManager.aidl) has no `setCustomPointerIcon()`. Its `setPointerIcon` takes display, device and pointer IDs and a window input token. Granting Shizuku access does not provide a persistent global override. The app skips that operation and does not request Shizuku authorization.

The macOS preset uses a black arrow with a white outline. Windows reverses those colors. Both use Android's public `PointerIcon.create` within Live Preview. Leaving the preview restores normal pointer handling.

---

## Build Instructions

### Option A — Android Studio (Recommended)
1. Extract this ZIP
2. Open the `CustomCursor/` folder in Android Studio Hedgehog or newer
3. Copy `local.properties.template` → `local.properties` and set your SDK path
4. Build → Make Project  (`Ctrl+F9`)
5. Run on device or emulator  (`Shift+F10`)

### Option B — Termux (on-device build)

```bash
# ── Install prerequisites ──────────────────────────────────────────────────
pkg update && pkg upgrade -y
pkg install -y openjdk-17 wget unzip git

# ── Install Android SDK command-line tools ─────────────────────────────────
mkdir -p ~/android-sdk/cmdline-tools
cd ~/android-sdk/cmdline-tools
wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip commandlinetools-linux-*.zip
mv cmdline-tools latest
rm commandlinetools-linux-*.zip

export ANDROID_HOME=~/android-sdk
export PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools

# ── Accept licenses & install SDK components ──────────────────────────────
yes | sdkmanager --licenses
sdkmanager "platforms;android-35" "build-tools;35.0.0" "platform-tools"

# ── Clone / extract project ───────────────────────────────────────────────
# (copy CustomCursor.zip to Termux storage first)
cp /sdcard/CustomCursor.zip ~/
cd ~
unzip CustomCursor.zip

# ── Write local.properties ────────────────────────────────────────────────
cd CustomCursor
echo "sdk.dir=$ANDROID_HOME" > local.properties

# ── Grant execute permission to gradlew ───────────────────────────────────
chmod +x gradlew

# ── Build debug APK ───────────────────────────────────────────────────────
./gradlew assembleDebug

# APK will be at:
# app/build/outputs/apk/debug/app-debug.apk

# ── Install directly to connected device ──────────────────────────────────
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Option C — GitHub Actions CI (auto-build on push)
Run **Build APK** on `main` or push to `main`. Download **CustomCursor-APK** from the successful run and unzip it to find `app-debug.apk`.

---

## Post-Install Setup

1. Connect a Bluetooth or USB mouse and open **Custom Cursor**.
2. Select **macOS** or **Windows** and move the mouse into and out of **Live Preview**. No special permissions are required for this check.
3. Optionally enable the accessibility service via the dashboard banner and tap **Set Now** to save and broadcast the configuration. Check overlay behavior separately.

---

## Feature Checklist

| Feature | Status |
|---|---|
| 6 cursor shapes (Arrow, Hand, Crosshair, Circle, Diamond, Star) | ✅ |
| Size slider (16–80 dp) | ✅ |
| Fill color picker (palette + hex input) | ✅ |
| Border color picker | ✅ |
| Border thickness slider | ✅ |
| Opacity control | ✅ |
| Animated live preview | ✅ |
| Material You (Dynamic Color) dark theme | ✅ |
| Android 15 haptic feedback on Set Now | ✅ |
| DataStore persistence across app restarts | ✅ |
| Auto-start on device reboot | ✅ |
| Accessibility Service overlay (no root) | ✅ |
| Shizuku global override | Unsupported on stock Android 15 |

---

## Troubleshooting

| Problem | Fix |
|---|---|
| Overlay not showing | Enable the Accessibility Service in Settings |
| Cursor position is offset | Rotate screen once to recalibrate overlay bounds |
| Build fails: `sdk.dir` not set | Copy `local.properties.template` → `local.properties` |
| Gradle download hangs in Termux | Use a VPN or set `distributionUrl` to a local cache |
