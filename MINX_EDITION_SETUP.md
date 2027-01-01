# Minx-Launcher (Minx Edition) Setup & Integration

This fork builds **Minx-Launcher** (`Minx Edition`) with a sleek Glass UI, motion-reactive parallax background, Turbo FPS optimization engine, slide-out content panels, 120-skin Skin Studio, and custom touch/gamepad controls editor while preserving the existing `applicationId` (`com.maxjubayeryt.copper`) and `signingConfigs`.

## What's Included

1. **Performance & FPS Engine (`MinxPerformanceEngine.kt`)**
   - Smart RAM detection with safe LMK/OOM cap for budget devices (e.g., Galaxy A04e 4GB RAM).
   - Low-pause G1GC flags (`-XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20 -XX:MaxGCPauseMillis=50 -XX:G1HeapRegionSize=32M`).
   - Renderer switcher (`GL4ES`, `Angle/Zink`, `OpenLTW`, `LWJGL`) with GLES auto-fallback.
   - **Turbo FPS Mode** toggle writing low-particle/fast-render `options.txt`, applying `THREAD_PRIORITY_URGENT_DISPLAY`, and purging launcher bitmap caches on launch.
   - Telemetry disabled (`MINX_TELEMETRY_ENABLED = false`).

2. **Glass UI & Motion-Reactive Parallax (`ui/`)**
   - Modern translucent Glass UI cards with glowing cyan/violet accents and **Minx Edition** badge.
   - Accelerometer-driven layered parallax background with lifecycle-safe listener cleanup and Static Dark Mode toggle.

3. **Slide-out Side Panels (`MinxSidePanels.kt` + `MinxContentManager.kt`)**
   - **Mods:** Local `.jar` importer, enable/disable toggle, delete, and search.
   - **Shaders:** `.zip` importer, active toggle, and Lite / Medium / High presets (`optionsshaders.txt`).
   - **Resource Packs:** `.zip` importer, priority reorder up/down, and `options.txt` persistence.
   - **Settings:** Renderer, Resolution Scale (70%–100%), RAM slider, Custom JVM args, Turbo FPS, Parallax toggle, and cache trim.

4. **Skin Studio (`MinxSkinCatalog.kt` + `MinxSkinRenderer.kt` + `MinxSkinStudioScreen.kt`)**
   - 120 built-in skins across **Gaming**, **PvP**, **Anime**, **Aesthetic**, and **Classic**.
   - Procedural 64x64 Minecraft PNG generator with crisp pixel-art front/back preview.
   - Custom `.png` upload and offline/Ely.by account support.

5. **Custom Controls & Gamepad (`MinxControlsManager.kt` + `MinxControlsEditorScreen.kt`)**
   - Draggable touch buttons (resize, opacity, label/keycode, add/remove) with **PvP**, **Survival**, and **Building** layouts.
   - `.json` import/export via Android Storage Access Framework.
   - Bluetooth/OTG gamepad detection and live key input readout.

## Automated Build via GitHub Actions

The workflow `.github/workflows/minx-android.yml` automatically:
1. Enables `org.jetbrains.kotlin.plugin.compose` and applies `app_mojo/minx.gradle` in `app_mojo/build.gradle`.
2. Registers `git.artdeell.mojo.minx.MinxLauncherActivity` in `app_mojo/src/main/AndroidManifest.xml`.
3. Caches Gradle 8.14.5 and CCache.
4. Builds `Minx-Launcher-debug-full.apk`, `Minx-Launcher-debug-noruntime.apk`, and signed release APK (when signing secrets are configured).
