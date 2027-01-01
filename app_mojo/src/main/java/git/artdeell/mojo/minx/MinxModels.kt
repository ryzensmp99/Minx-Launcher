package git.artdeell.mojo.minx

import java.util.UUID

enum class MinxRenderer(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String
) {
    GL4ES(
        id = "gl4es",
        label = "GL4ES (Fastest)",
        shortLabel = "GL4ES",
        description = "Best 60+ FPS option on budget GPUs (Mali / PowerVR / Adreno)"
    ),
    ANGLE_ZINK(
        id = "angle_zink",
        label = "Angle / Zink",
        shortLabel = "ZINK",
        description = "Modern Vulkan translation with improved shader stability"
    ),
    LTW(
        id = "ltw",
        label = "OpenLTW (GLES 3)",
        shortLabel = "LTW",
        description = "Core profile compatibility for 1.17+ and modern mods"
    ),
    LWJGL(
        id = "lwjgl",
        label = "LWJGL Auto",
        shortLabel = "LWJGL",
        description = "Native LWJGL pipeline with automatic fallback"
    );

    companion object {
        fun fromId(id: String?): MinxRenderer {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GL4ES
        }
    }
}

enum class ShaderPreset(
    val id: String,
    val label: String,
    val shadowMapRes: Int,
    val renderQuality: Float,
    val cloudMode: String
) {
    LITE("lite", "Lite", 512, 0.70f, "OFF"),
    MEDIUM("medium", "Medium", 1024, 0.85f, "FAST"),
    HIGH("high", "High", 2048, 1.00f, "FANCY");

    companion object {
        fun fromId(id: String?): ShaderPreset {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: LITE
        }
    }
}

enum class AccountType(val id: String, val label: String) {
    OFFLINE("offline", "Offline"),
    ELY_BY("ely_by", "Ely.by"),
    MICROSOFT("microsoft", "Microsoft");

    companion object {
        fun fromId(id: String?): AccountType {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: OFFLINE
        }
    }
}

enum class SkinCategory(val id: String, val label: String) {
    ALL("all", "All"),
    GAMING("gaming", "Gaming"),
    PVP("pvp", "PvP"),
    ANIME("anime", "Anime"),
    AESTHETIC("aesthetic", "Aesthetic"),
    CLASSIC("classic", "Classic")
}

enum class SidePanelType {
    NONE,
    MODS,
    SHADERS,
    RESOURCE_PACKS,
    SETTINGS
}

enum class MinxScreen {
    HOME,
    SKIN_STUDIO,
    CONTROLS_EDITOR
}

data class MinxAccount(
    val username: String = "MinxPlayer",
    val uuid: String = UUID.nameUUIDFromBytes("OfflinePlayer:MinxPlayer".toByteArray()).toString(),
    val type: AccountType = AccountType.OFFLINE,
    val elyByServerUrl: String = "https://authserver.ely.by",
    val customSkinPath: String = ""
) {
    companion object {
        fun offline(name: String): MinxAccount {
            val clean = name.trim().ifEmpty { "MinxPlayer" }.take(16)
            val offlineUuid = UUID.nameUUIDFromBytes("OfflinePlayer:$clean".toByteArray()).toString()
            return MinxAccount(
                username = clean,
                uuid = offlineUuid,
                type = AccountType.OFFLINE
            )
        }
    }
}

data class DeviceRamInfo(
    val totalMb: Int,
    val availableMb: Int,
    val safeMaxMb: Int,
    val recommendedMb: Int,
    val isLowEndDevice: Boolean
)

data class MinxSettings(
    val selectedVersion: String = "1.20.4",
    val renderer: MinxRenderer = MinxRenderer.GL4ES,
    val autoFallbackRenderer: Boolean = true,
    val ramMb: Int = 1536,
    val resolutionScale: Int = 80,
    val turboFpsEnabled: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val customJvmArgs: String = "",
    val activeShader: String = "",
    val shaderPreset: ShaderPreset = ShaderPreset.LITE,
    val activeSkinId: String = "gaming_01",
    val customSkinPath: String = "",
    val elyByEnabled: Boolean = false,
    val elyByEndpoint: String = "https://authserver.ely.by",
    val activeControlLayoutId: String = "pvp"
)

data class ContentItem(
    val name: String,
    val fileName: String,
    val path: String,
    val sizeBytes: Long,
    val enabled: Boolean,
    val isActiveShader: Boolean = false,
    val priority: Int = 0
)

data class MinxSkinPreset(
    val id: String,
    val name: String,
    val category: SkinCategory,
    val isSlim: Boolean,
    val skinHex: String,
    val hairHex: String,
    val eyeHex: String,
    val topHex: String,
    val accentHex: String,
    val pantsHex: String,
    val shoesHex: String,
    val tags: List<String>
)

data class MinxTouchButton(
    val id: String = UUID.randomUUID().toString().take(8),
    val label: String = "BTN",
    val keyCode: String = "SPACE",
    val xPercent: Float = 0.5f,
    val yPercent: Float = 0.5f,
    val widthDp: Float = 56f,
    val heightDp: Float = 56f,
    val opacity: Float = 0.72f,
    val isCircle: Boolean = true
)

data class MinxControlLayout(
    val id: String,
    val name: String,
    val description: String,
    val buttons: List<MinxTouchButton>
)

data class MinxGamepadBinding(
    val gamepadButton: String,
    val androidKeyCode: Int,
    val actionLabel: String,
    val minecraftKey: String
)
