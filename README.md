> [!WARNING]
> **Archived / Discontinued**
>
> Development has ended. We found no practical way to deliver a lag-free, system-wide macOS- or Windows-style cursor while preserving normal mouse input on non-rooted Android 15.
>
> **Final device test** — [`d490eae`](https://github.com/sepseven/CustomCursor/commit/d490eae3b0d3c45398bcd218f3414f914091daa8) on a non-rooted Xiaomi Redmi Note 6 Pro (`tulip`), 4 GB RAM, Evolution X 10.3.1 (Android 15, API 35).
>
> - **Shizuku** could not provide a global pointer override because stock Android 15 does not expose `IInputManager.setCustomPointerIcon()`.
> - **Accessibility overlay** — After a clean install, enabling **Custom Cursor Overlay** in Accessibility Settings, force-stopping the app and retrying, the dashboard still showed **Service: Off**. The service never connected successfully on this device.
> - **Android 15 input limits** — Even with a working connection, ordinary apps cannot passively observe global mouse movement. Tracking intercepts clicks and scrolling, and `TYPE_ACCESSIBILITY_OVERLAY` leaves the native Android pointer visible.
>
> The build and setup instructions below remain for historical reference.

# Custom Cursor for Android 15

Try original macOS 26-style and Windows 11-style cursors in Live Preview. Each set has its own arrow, I-beam and pointing hand. The app also has crosshair, circle, diamond and star shapes. Choose the shape manually. Android does not report another app's cursor role to this service.

## Install and test

1. Extract `app-debug.apk` from **CustomCursor-APK** and install it. Connect a Bluetooth or USB mouse.
2. Select a set and shape. Move over Live Preview to test the native pointer. Try both sets and all three core shapes. The hotspot should be at the arrow tip, beam center or index fingertip.
3. Tap **Set Now** to save changes. **Saved** means the current settings match the stored cursor.
4. Tap the service banner and enable **Custom Cursor Overlay** under Accessibility. Return and check for **Service connected**. Neither display-over-other-apps permission nor unrestricted battery mode is required.
5. Only if you have touchscreen control, tap **Start tracking with saved cursor**. Move the mouse, check for **Mouse detected**, then use touch to open another app and check the overlay. The system pointer may remain visible.
6. Use touch to tap **Stop tracking** in Custom Cursor. Verify normal mouse clicks and scrolling resume. If needed, disable Custom Cursor Overlay in Accessibility. Tracking starts off after reconnection or reboot.

## Why tracking is optional

Android 14 and newer deliver mouse coordinates through [AccessibilityService.onMotionEvent](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService#onMotionEvent(android.view.MotionEvent)). **This intercepts the mouse stream, including clicks, dragging and scrolling.** Touch remains available. Android 15 reserves passive observation for a signature permission. The overlay is a visual tracking mode, not a replacement for normal mouse input. Use Live Preview with tracking off for ordinary mouse interaction.

The service uses a small non-touchable `TYPE_ACCESSIBILITY_OVERLAY` window on the default display. It moves the cached bitmap at most once per animation frame. The UI observes the service lifecycle and checks enabled components when Settings changes. The service does not inspect screen contents, poll, or start another service at boot. Configurations are shared through DataStore.

## Shizuku compatibility on Android 15

Stock [Android 15 IInputManager](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-15.0.0_r1/core/java/android/hardware/input/IInputManager.aidl) has no `setCustomPointerIcon()`. Its `setPointerIcon` takes display, device and pointer IDs and a window input token. Granting Shizuku access does not provide a persistent global override. The app skips that operation and does not request Shizuku authorization.

The macOS preset uses a black arrow with a white outline. Windows reverses those colors. All preview shapes use Android's public `PointerIcon.create` within Live Preview. Leaving the preview restores normal pointer handling.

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
