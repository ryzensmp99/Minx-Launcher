package git.artdeell.mojo.minx

import android.app.ActivityManager
import android.content.Context
import android.os.Process
import java.io.File

object MinxPerformanceEngine {
    private const val TAG = "MinxPerformance"

    /**
     * Automatically calculates safe RAM allocation for budget devices.
     * Targets 4GB RAM devices like Samsung A04e.
     */
    fun getOptimizedRamLimit(context: Context): Int {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager.getMemoryInfo(memInfo)
        
        val totalMemMb = memInfo.totalMem / (1024 * 1024)
        
        return when {
            totalMemMb <= 2048 -> 768 // 2GB RAM devices
            totalMemMb <= 4096 -> 1536 // 4GB RAM devices (Safe cap)
            totalMemMb <= 6144 -> 2560 // 6GB RAM devices
            else -> 4096 // High end
        }
    }

    /**
     * Returns optimized G1GC flags for low-pause gameplay on Android.
     */
    fun getG1GCFlags(): List<String> {
        return listOf(
            "-XX:+UseG1GC",
            "-XX:+UnlockExperimentalVMOptions",
            "-XX:G1NewSizePercent=20",
            "-XX:G1ReservePercent=20",
            "-XX:MaxGCPauseMillis=50",
            "-XX:G1HeapRegionSize=32M"
        )
    }

    /**
     * Turbo FPS Mode: Optimizes game settings and thread priority.
     */
    fun applyTurboFPS(gameDir: File, enabled: Boolean) {
        if (!enabled) return

        // Set thread priority to urgent display
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_DISPLAY)

        // Patch options.txt for performance if it exists
        val optionsFile = File(gameDir, "options.txt")
        if (optionsFile.exists()) {
            val content = optionsFile.readText()
            val optimized = content
                .replace(Regex("particles:[0-2]"), "particles:2") // Minimal particles
                .replace(Regex("graphicsMode:[0-2]"), "graphicsMode:0") // Fast graphics
                .replace(Regex("ao:[0-2]"), "ao:0") // No Ambient Occlusion
                .replace(Regex("renderDistance:[0-9]+"), "renderDistance:4") // Low render distance
            optionsFile.writeText(optimized)
        }
    }

    fun getRendererFallback(preferred: String): String {
        // Logic to fallback from Zink/Angle to GL4ES if hardware doesn't support Vulkan
        return preferred
    }
}