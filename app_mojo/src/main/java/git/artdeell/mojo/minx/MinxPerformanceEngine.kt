package git.artdeell.mojo.minx

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Process
import java.io.File
import kotlin.math.max
import kotlin.math.min

object MinxPerformanceEngine {

    const val DEFAULT_G1GC_FLAGS =
        "-XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20 -XX:MaxGCPauseMillis=50 -XX:G1HeapRegionSize=32M"

    private const val MIN_RAM_MB = 512
    private const val HARD_CAP_MB = 6144
    private const val MB_BYTES = 1024L * 1024L

    fun detectDeviceRam(context: Context): DeviceRamInfo {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(info)

        val totalMb = (info.totalMem / MB_BYTES).toInt().coerceAtLeast(2048)
        val availableMb = (info.availMem / MB_BYTES).toInt().coerceAtLeast(512)
        val isLowEnd = totalMb <= 4600

        val osReserveMb = when {
            totalMb <= 3200 -> 1300
            totalMb <= 4600 -> 1700
            totalMb <= 6500 -> 2200
            else -> 2800
        }

        val safeMaxMb = min(HARD_CAP_MB, max(1024, ((totalMb - osReserveMb) / 128) * 128))
        val recommendedMb = when {
            totalMb <= 3200 -> min(safeMaxMb, 1152)
            totalMb <= 4600 -> min(safeMaxMb, 1536)
            totalMb <= 6500 -> min(safeMaxMb, 2560)
            else -> min(safeMaxMb, 3584)
        }

        return DeviceRamInfo(
            totalMb = totalMb,
            availableMb = availableMb,
            safeMaxMb = safeMaxMb,
            recommendedMb = recommendedMb,
            isLowEndDevice = isLowEnd
        )
    }

    fun detectSupportedGlesMajor(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val glEsVersion = am?.deviceConfigurationInfo?.reqGlEsVersion ?: 0x20000
        return (glEsVersion shr 16) and 0xFFFF
    }

    fun resolveRendererWithFallback(
        requested: MinxRenderer,
        context: Context,
        autoFallback: Boolean
    ): MinxRenderer {
        if (!autoFallback) return requested
        val glesMajor = detectSupportedGlesMajor(context)
        val isOldApi = Build.VERSION.SDK_INT < Build.VERSION_CODES.P
        return when (requested) {
            MinxRenderer.ANGLE_ZINK -> if (glesMajor < 3 || isOldApi) MinxRenderer.GL4ES else MinxRenderer.ANGLE_ZINK
            MinxRenderer.LTW -> if (glesMajor < 3) MinxRenderer.GL4ES else MinxRenderer.LTW
            MinxRenderer.LWJGL -> if (glesMajor < 3) MinxRenderer.GL4ES else MinxRenderer.LWJGL
            MinxRenderer.GL4ES -> MinxRenderer.GL4ES
        }
    }

    fun buildOptimizedJvmArgs(
        ramMb: Int,
        turboFps: Boolean,
        customArgs: String,
        safeMaxMb: Int
    ): String {
        val clampedRam = ramMb.coerceIn(MIN_RAM_MB, safeMaxMb.coerceAtLeast(MIN_RAM_MB))
        val minHeap = (clampedRam / 2).coerceAtLeast(MIN_RAM_MB)

        val parts = mutableListOf(
            "-Xms${minHeap}M",
            "-Xmx${clampedRam}M",
            DEFAULT_G1GC_FLAGS,
            "-XX:+DisableExplicitGC",
            "-XX:+AlwaysPreTouch",
            "-XX:+ParallelRefProcEnabled",
            "-Djava.awt.headless=true",
            "-Dminx.edition=true",
            "-Dminx.telemetry=false"
        )

        if (turboFps) {
            parts.add("-Dminx.turboFps=true")
            parts.add("-Dorg.lwjgl.util.NoChecks=true")
            parts.add("-Dorg.lwjgl.opengl.Window.undecorated=true")
            parts.add("-XX:InitiatingHeapOccupancyPercent=15")
            parts.add("-XX:G1MixedGCLiveThresholdPercent=90")
        }

        val extra = customArgs.trim()
        if (extra.isNotEmpty()) {
            parts.add(extra)
        }

        return parts.joinToString(" ")
    }

    fun applyRenderThreadPriority(turboEnabled: Boolean) {
        runCatching {
            if (turboEnabled) {
                Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY)
            } else {
                Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT)
            }
        }
    }

    fun applyTurboOptionsToGameDir(gameDir: File, settings: MinxSettings) {
        runCatching {
            if (!gameDir.exists()) gameDir.mkdirs()
            val optionsFile = File(gameDir, "options.txt")
            val existing = if (optionsFile.exists()) {
                optionsFile.readLines().toMutableList()
            } else {
                mutableListOf()
            }

            val updates = if (settings.turboFpsEnabled) {
                mapOf(
                    "particles" to "2",
                    "graphicsMode" to "0",
                    "fancyGraphics" to "false",
                    "ao" to "0",
                    "renderClouds" to "false",
                    "enableVsync" to "false",
                    "maxFps" to "260",
                    "entityShadows" to "false",
                    "renderDistance" to "6",
                    "simulationDistance" to "5",
                    "mipmapLevels" to "0",
                    "biomeBlendRadius" to "0"
                )
            } else {
                mapOf(
                    "particles" to "1",
                    "enableVsync" to "false",
                    "maxFps" to "120",
                    "renderDistance" to "8"
                )
            }

            val remaining = updates.toMutableMap()
            val output = existing.map { line ->
                val idx = line.indexOf(':')
                if (idx > 0) {
                    val key = line.substring(0, idx)
                    val replacement = remaining.remove(key)
                    if (replacement != null) "$key:$replacement" else line
                } else {
                    line
                }
            }.toMutableList()

            remaining.forEach { (key, value) -> output.add("$key:$value") }
            optionsFile.writeText(output.joinToString("\n") + "\n")
        }
    }

    fun releaseLauncherCachesBeforeLaunch() {
        MinxSkinRenderer.clearCache()
        System.gc()
    }

    fun formatMb(mb: Int): String {
        return if (mb >= 1024) {
            String.format("%.1f GB", mb / 1024f)
        } else {
            "$mb MB"
        }
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024L * 1024L -> String.format("%.1f MB", bytes / (1024f * 1024f))
            bytes >= 1024L -> String.format("%.0f KB", bytes / 1024f)
            else -> "$bytes B"
        }
    }
}
