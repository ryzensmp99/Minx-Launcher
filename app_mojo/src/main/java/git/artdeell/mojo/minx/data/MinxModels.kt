package git.artdeell.mojo.minx.data

import git.artdeell.mojo.minx.MinxBranding
import java.util.UUID

enum class RendererType(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val description: String,
    val requiresVulkan: Boolean = false,
    val minGlEsMajor: Int = 2
) {
    AUTO(
        id = "auto",
        displayName = "Auto (Smart Fallback)",
        shortLabel = "AUTO",
        description = "Picks the fastest stable renderer for your GPU automatically"
    ),
    GL4ES(
        id = "gl4es",
        displayName = "GL4ES (Holy GL4ES)",
        shortLabel = "GL4ES",
        description = "Best 60+ FPS performance on budget ARM64/ARMv7 phones",
        minGlEsMajor = 2
    ),
    ANGLE_ZINK(
        id = "angle_zink",
        displayName = "ANGLE / Zink",
        shortLabel = "ZINK",
        description = "Modern shader compatibility over Vulkan/GLES translation",
        requiresVulkan = true,
        minGlEsMajor = 3
    ),
    LTW(
        id = "ltw",
        displayName = "LTW (GLES 3)",
        shortLabel = "LTW",
        description = "Fast OpenGL core context on top of OpenGL ES 3.0+",
        minGlEsMajor = 3
    ),
    LWJGL(
        id = "lwjgl",
        displayName = "LWJGL Native",
        shortLabel = "LWJGL",
        description = "Standard desktop-bridge OpenGL backend with wide compatibility",
        minGlEsMajor = 2
    );

    fun fallbackChain(): List<RendererType> = when (this) {
        AUTO -> listOf(GL4ES, LTW, ANGLE_ZINK, LWJGL)
        ANGLE_ZINK -> listOf(ANGLE_ZINK, LTW, GL4ES, LWJGL)
        LTW -> listOf(LTW, GL4ES, LWJGL)
        GL4ES -> listOf(GL4ES, LTW, LWJGL)
        LWJGL -> listOf(LWJGL, GL4ES, LTW)
    }
}

enum class FpsProfile(
    val displayName: String,
    val badge: String,
    val defaultScale: Float,
    val renderDistance: Int,
    val maxFps: Int
) {
    TURBO_60("Turbo 60+", "60+ FPS", 0.75f, 6, 120),
    ULTRA_POTATO("Ultra Low-End", "MAX FPS", 0.70f, 4, 90),
    BALANCED("Balanced", "BALANCED", 0.85f, 8, 60),
    QUALITY("Quality", "QUALITY", 1.00f, 10, 60)
}

enum class ShaderPreset(
    val displayName: String,
    val shadowResolution: Int,
    val renderQuality: Float,
    val shadowDistance: Float,
    val cloudsEnabled: Boolean,
    val bloomEnabled: Boolean
) {
    LITE("Lite", 512, 0.70f, 48f, false, false),
    MEDIUM("Medium", 1024, 0.85f, 80f, true, false),
    HIGH("High", 2048, 1.00f, 128f, true, true)
}

enum class AccountType(val label: String) {
    OFFLINE("Offline"),
    ELY_BY("Ely.by"),
    MICROSOFT("Microsoft")
}

data class MinxAccount(
    val username: String = "MinxPlayer",
    val uuid: String = offlineUuidFor("MinxPlayer"),
    val type: AccountType = AccountType.OFFLINE,
    val activeSkinId: String = "gaming_01",
    val customSkinPath: String? = null,
    val accessToken: String = "0"
) {
    companion object {
        fun offlineUuidFor(name: String): String {
            return UUID.nameUUIDFromBytes("OfflinePlayer:$name".toByteArray(Charsets.UTF_8)).toString()
        }
    }
}

data class MinxSettings(
    val selectedVersion: String = "1.21.4",
    val renderer: RendererType = RendererType.AUTO,
    val autoFallbackRenderer: Boolean = true,
    val turboFpsMode: Boolean = true,
    val resolutionScale: Float = 0.80f,
    val autoDetectRam: Boolean = true,
    val allocatedRamMb: Int = 1536,
    val customJvmArgs: String = MinxBranding.DEFAULT_G1GC_FLAGS,
    val parallaxEnabled: Boolean = true,
    val fpsProfile: FpsProfile = FpsProfile.TURBO_60,
    val activeShaderPreset: ShaderPreset = ShaderPreset.LITE,
    val showMinxWatermark: Boolean = true,
    val prioritizeRenderThread: Boolean = true,
    val telemetryDisabled: Boolean = true,
    val elyByApiUrl: String = MinxBranding.DEFAULT_ELY_BY_AUTH_SERVER,
    val customGameDir: String = ""
)

data class DeviceMemoryInfo(
    val totalRamMb: Int,
    val availableRamMb: Int,
    val recommendedRamMb: Int,
    val safeMaxRamMb: Int,
    val isLowMemoryDevice: Boolean,
    val abiLabel: String,
    val glEsMajor: Int,
    val hasVulkan: Boolean
)

data class MinxModItem(
    val fileName: String,
    val displayName: String,
    val filePath: String,
    val sizeBytes: Long,
    val enabled: Boolean
)

data class MinxShaderItem(
    val fileName: String,
    val displayName: String,
    val filePath: String,
    val sizeBytes: Long,
    val active: Boolean
)

data class MinxResourcePackItem(
    val fileName: String,
    val displayName: String,
    val filePath: String,
    val sizeBytes: Long,
    val enabled: Boolean,
    val priorityIndex: Int
)

enum class SkinCategory(val label: String) {
    GAMING("Gaming"),
    PVP("PvP"),
    ANIME("Anime"),
    AESTHETIC("Aesthetic"),
    CLASSIC("Classic")
}

enum class SkinStyle {
    HOODIE,
    ARMOR,
    NINJA,
    CYBER,
    JACKET,
    CLASSIC,
    CAPE_HERO,
    PASTEL
}

data class MinxSkinItem(
    val id: String,
    val name: String,
    val category: SkinCategory,
    val author: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val skinToneHex: Long,
    val hairHex: Long,
    val eyeHex: Long,
    val style: SkinStyle,
    val slimModel: Boolean = false,
    val isCustom: Boolean = false,
    val customFilePath: String? = null
)

enum class ControlPresetType(val label: String) {
    PVP("PvP"),
    SURVIVAL("Survival"),
    BUILDING("Building"),
    CUSTOM("Custom")
}

data class ControlButtonItem(
    val id: String,
    val label: String,
    val keycode: String,
    val xPercent: Float,
    val yPercent: Float,
    val sizeDp: Float = 54f,
    val opacity: Float = 0.72f,
    val isCircle: Boolean = true
)

data class ControlLayout(
    val id: String,
    val name: String,
    val preset: ControlPresetType,
    val buttons: List<ControlButtonItem>,
    val globalOpacity: Float = 0.85f,
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class GamepadMapping(
    val action: String,
    val androidKeyName: String,
    val mcKeycode: String
)

enum class SidePanelType {
    NONE,
    MODS,
    SHADERS,
    RESOURCE_PACKS,
    SETTINGS
}

enum class MinxScreenRoute {
    HOME,
    SKIN_STUDIO,
    CONTROLS_EDITOR
}
