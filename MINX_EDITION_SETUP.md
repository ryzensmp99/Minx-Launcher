# Minx-Launcher (Minx Edition) Setup & Integration

This fork adds the **Minx Edition** Glass UI, FPS optimization engine, slide-out content panels, 120-skin Skin Studio, and custom touch/gamepad controls editor while preserving the existing `applicationId` (`com.maxjubayeryt.copper`) and `signingConfigs`.

## 1. Enable Compose in `app_mojo/build.gradle`

1. In the `plugins {}` block of `app_mojo/build.gradle`, add:
   ```gradle
   id 'org.jetbrains.kotlin.plugin.compose' version '2.2.10'
   ```
2. At the bottom of `app_mojo/build.gradle`, add:
   ```gradle
   apply from: 'minx.gradle'
   ```

## 2. Register `MinxLauncherActivity` in `app_mojo/src/main/AndroidManifest.xml`

```xml
<activity
    android:name="git.artdeell.mojo.minx.MinxLauncherActivity"
    android:exported="true"
    android:label="@string/minx_app_name"
    android:theme="@style/Theme.MinxEdition"
    android:screenOrientation="sensorLandscape" />
```

To make **Minx-Launcher** the entry launcher activity, move the `MAIN` / `LAUNCHER` intent-filter to `MinxLauncherActivity`.

## 3. Connect Launch Intent to the Core Java Launcher

Register a `BroadcastReceiver` (or invoke your existing `Tools.launchMinecraft(...)` method directly) for `MinxBranding.ACTION_LAUNCH_GAME` (`git.artdeell.mojo.minx.ACTION_LAUNCH_GAME`) reading the extras defined in `MinxLaunchContract`:

- `minx_version`
- `minx_username`, `minx_uuid`, `minx_account_type`
- `minx_renderer` (`gl4es`, `angle_zink`, `ltw`, `lwjgl`)
- `minx_ram_mb`
- `minx_resolution_scale`
- `minx_turbo_fps`
- `minx_jvm_args` (includes low-pause G1GC tuning)
- `minx_skin_path`
- `minx_game_dir`
- `minx_watermark`

## 4. Build via GitHub Actions

Workflow `.github/workflows/minx-android.yml` builds and caches:
- `gradle :app_mojo:assembleFullDebug`
- `gradle :app_mojo:assembleNoruntimeDebug`
- `gradle :app_mojo:assembleFullPubRelease` (when release signing secrets are configured)
