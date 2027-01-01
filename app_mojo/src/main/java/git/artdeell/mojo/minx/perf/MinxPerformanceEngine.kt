package git.artdeell.mojo.minx.perf

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import git.artdeell.mojo.minx.MinxBranding
import git.artdeell.mojo.minx.data.DeviceMemoryInfo
import git.artdeell.mojo.minx.data.MinxSettings
import git.artdeell.mojo.minx.data.RendererType
import java.io.File
import kotlin.math.roundToInt

object MinxPerformanceEngine {

    fun detectDeviceMemory(context: Context): DeviceMemoryInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(1024)
        val availMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceAtLeast(512)
        val isLowMem = am.isLowRamDevice || totalMb <= 4600

        // Leave safe headroom for Android SystemUI/Kernel so LMK/OOM does not kill the game
        val reservedForOsMb = when {
            totalMb <= 3200 -> 1400
            totalMb <= 4600 -> 1900
            totalMb <= 6500 -> 2200
            else -> 2600
        }
        val safeMaxMb = (totalMb - reservedForOsMb).coerceIn(768, 6144)
        val roundedMax = (safeMaxMb / 128) * 128

        // Conservative sweet spot for smooth G1GC frame pacing on budget phones (e.g. Galaxy A04e 4GB)
        val recommendedMb = when {
            totalMb <= 2600 -> 896
            totalMb <= 3500 -> 1152
            totalMb <= 4600 -> 1536
            totalMb <= 6500 -> 2560
            totalMb <= 8800 -> 3584
            else -> 4096
        }.coerceAtMost(roundedMax)

        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"
        val abiShort = when {
            abi.contains("arm64") -> "ARM64"
            abi.contains("armeabi") -> "ARMv7"
            abi.contains("x86_64") -> "x86_64"
            else -> abi.uppercase()
        }

        val configInfo = am.deviceConfigurationInfo
        val glEsMajor = (configInfo.reqGlEsVersion shr 16).coerceAtLeast(2)
        val hasVulkan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION) ||
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL)
        } else {
            false
        }

        return DeviceMemoryInfo(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            recommendedRamMb = recommendedMb,
            safeMaxRamMb = roundedMax,
            isLowMemoryDevice = isLowMem,
            abiLabel = abiShort,
            glEsMajor = glEsMajor,
            hasVulkan = hasVulkan
        )
    }

    fun resolveEffectiveRamMb(settings: MinxSettings, memoryInfo: DeviceMemoryInfo): Int {
        val raw = if (settings.autoDetectRam) memoryInfo.recommendedRamMb else settings.allocatedRamMb
        return raw.coerceIn(512, memoryInfo.safeMaxRamMb)
    }

    fun resolveRendererWithFallback(
        requested: RendererType,
        memoryInfo: DeviceMemoryInfo,
        autoFallback: Boolean
    ): RendererType {
        val candidates = if (autoFallback) requested.fallbackChain() else listOf(requested)
        for (candidate in candidates) {
            if (candidate == RendererType.AUTO) continue
            val supported = (!candidate.requiresVulkan || memoryInfo.hasVulkan) &&
                memoryInfo.glEsMajor >= candidate.minGlEsMajor
            if (supported) return candidate
        }
        return RendererType.GL4ES
    }

    fun buildOptimizedJvmArgs(settings: MinxSettings, memoryInfo: DeviceMemoryInfo): List<String> {
        val ramMb = resolveEffectiveRamMb(settings, memoryInfo)
        val minRamMb = if (memoryInfo.isLowMemoryDevice) {
            (ramMb * 0.50f).roundToInt().coerceAtLeast(256)
        } else {
            (ramMb * 0.65f).roundToInt().coerceAtLeast(512)
        }

        val flags = linkedSetOf<String>()
        flags.add("-Xms${minRamMb}M")
        flags.add("-Xmx${ramMb}M")

        // Core low-pause G1GC tuning requested for smooth 60+ FPS frame pacing
        val coreG1Flags = listOf(
            "-XX:+UseG1GC",
            "-XX:+UnlockExperimentalVMOptions",
            "-XX:G1NewSizePercent=20",
            "-XX:G1ReservePercent=20",
            "-XX:MaxGCPauseMillis=50",
            "-XX:G1HeapRegionSize=32M",
            "-XX:+DisableExplicitGC",
            "-XX:+PerfDisableSharedMem",
            "-XX:MaxTenuringThreshold=1",
            "-XX:SurvivorRatio=32",
            "-Dusing.aikars.flags=minx-edition",
            "-Dfile.encoding=UTF-8",
            "-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=false",
            "-Djava.awt.headless=false"
        )
        flags.addAll(coreG1Flags)

        if (settings.turboFpsMode) {
            flags.add("-Dminx.turbo.fps=true")
            flags.add("-Dminx.particles.mode=minimal")
            flags.add("-Dminx.render.scale=${"%.2f".format(settings.resolutionScale)}")
            flags.add("-Dminx.bg.cap=true")
            flags.add("-Dminx.render.priority=high")
            flags.add("-XX:+UseStringDeduplication")
        }

        if (settings.telemetryDisabled) {
            flags.add("-Dminx.telemetry=false")
            flags.add("-Dminecraft.applet.TargetDirectory=minx")
            flags.add("-Dlog4j2.formatMsgNoLookups=true")
        }

        if (settings.showMinxWatermark) {
            flags.add("-Dminx.branding=${MinxBranding.EDITION_NAME.replace(" ", "_")}")
        }

        // Append user custom JVM args without duplicating -Xmx/-Xms
        val userTokens = settings.customJvmArgs
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        for (token in userTokens) {
            if (token.startsWith("-Xmx") || token.startsWith("-Xms")) continue
            flags.add(token)
        }

        return flags.toList()
    }

    fun applyTurboFpsOptions(gameDir: File, settings: MinxSettings): Boolean {
        return runCatching {
            if (!gameDir.exists()) gameDir.mkdirs()
            val optionsFile = File(gameDir, "options.txt")
            val map = linkedMapOf<String, String>()

            if (optionsFile.exists()) {
                optionsFile.readLines().forEach { line ->
                    val idx = line.indexOf(':')
                    if (idx > 0) {
                        map[line.substring(0, idx).trim()] = line.substring(idx + 1).trim()
                    }
                }
            }

            if (settings.turboFpsMode) {
                val profile = settings.fpsProfile
                map["particles"] = "2"
                map["entityShadows"] = "false"
                map["ao"] = "false"
                map["renderClouds"] = "\"fast\""
                map["graphicsMode"] = "0"
                map["fancyGraphics"] = "false"
                map["enableVsync"] = "false"
                map["maxFps"] = profile.maxFps.toString()
                map["renderDistance"] = profile.renderDistance.toString()
                map["simulationDistance"] = profile.renderDistance.coerceAtMost(6).toString()
                map["mipmapLevels"] = "0"
                map["biomeBlendRadius"] = "0"
                map["entityDistanceScaling"] = "0.6"
                map["snooperEnabled"] = "false"
                map["prioritizeChunkUpdates"] = "0"
            } else {
                map["particles"] = "0"
                map["ao"] = "true"
                map["entityShadows"] = "true"
                map["renderDistance"] = settings.fpsProfile.renderDistance.toString()
                map["maxFps"] = settings.fpsProfile.maxFps.toString()
                map["snooperEnabled"] = "false"
            }

            val serialized = map.entries.joinToString("\n") { "${it.key}:${it.value}" } + "\n"
            optionsFile.writeText(serialized)
            true
        }.getOrDefault(false)
    }

    fun prioritizeRenderThread() {
        runCatching {
            Process.setThreadPriority(Process.THREAD_PRIORITY_DISPLAY)
        }
    }

    fun trimLauncherMemory() {
        System.runFinalization()
        Runtime.getRuntime().gc()
    }
}
