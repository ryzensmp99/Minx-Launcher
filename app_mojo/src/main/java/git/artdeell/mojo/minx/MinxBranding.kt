package git.artdeell.mojo.minx

import android.content.Intent
import java.io.File

object MinxBranding {
    const val APP_NAME = "Minx-Launcher"
    const val EDITION_NAME = "Minx Edition"
    const val WATERMARK = "Minx Edition • 60+ FPS"
    const val TAGLINE = "Ultra-Smooth Java Edition on Android"
    const val ACTION_LAUNCH_GAME = "git.artdeell.mojo.minx.ACTION_LAUNCH_GAME"
    const val TELEMETRY_ENABLED = false

    val SUPPORTED_VERSIONS = listOf(
        "1.21.4",
        "1.21.1",
        "1.20.4",
        "1.20.1",
        "1.19.4",
        "1.18.2",
        "1.16.5",
        "1.12.2",
        "1.8.9",
        "fabric-loader-0.16.10-1.21.1",
        "fabric-loader-0.16.10-1.20.4",
        "forge-1.20.1-47.3.0"
    )
}

object MinxLaunchContract {
    const val EXTRA_VERSION = "minx_version"
    const val EXTRA_USERNAME = "minx_username"
    const val EXTRA_UUID = "minx_uuid"
    const val EXTRA_ACCOUNT_TYPE = "minx_account_type"
    const val EXTRA_ELY_BY_URL = "minx_ely_by_url"
    const val EXTRA_RENDERER = "minx_renderer"
    const val EXTRA_RAM_MB = "minx_ram_mb"
    const val EXTRA_RESOLUTION_SCALE = "minx_resolution_scale"
    const val EXTRA_TURBO_FPS = "minx_turbo_fps"
    const val EXTRA_JVM_ARGS = "minx_jvm_args"
    const val EXTRA_SKIN_PATH = "minx_skin_path"
    const val EXTRA_GAME_DIR = "minx_game_dir"
    const val EXTRA_WATERMARK = "minx_watermark"
    const val EXTRA_SHADER_PRESET = "minx_shader_preset"
    const val EXTRA_CONTROL_LAYOUT_JSON = "minx_control_layout_json"

    fun buildLaunchIntent(
        version: String,
        account: MinxAccount,
        settings: MinxSettings,
        resolvedRenderer: MinxRenderer,
        jvmArgs: String,
        skinPath: String,
        gameDir: File,
        controlLayoutJson: String
    ): Intent {
        return Intent(MinxBranding.ACTION_LAUNCH_GAME).apply {
            putExtra(EXTRA_VERSION, version)
            putExtra(EXTRA_USERNAME, account.username)
            putExtra(EXTRA_UUID, account.uuid)
            putExtra(EXTRA_ACCOUNT_TYPE, account.type.id)
            putExtra(EXTRA_ELY_BY_URL, account.elyByServerUrl)
            putExtra(EXTRA_RENDERER, resolvedRenderer.id)
            putExtra(EXTRA_RAM_MB, settings.ramMb)
            putExtra(EXTRA_RESOLUTION_SCALE, settings.resolutionScale)
            putExtra(EXTRA_TURBO_FPS, settings.turboFpsEnabled)
            putExtra(EXTRA_JVM_ARGS, jvmArgs)
            putExtra(EXTRA_SKIN_PATH, skinPath)
            putExtra(EXTRA_GAME_DIR, gameDir.absolutePath)
            putExtra(EXTRA_WATERMARK, MinxBranding.WATERMARK)
            putExtra(EXTRA_SHADER_PRESET, settings.shaderPreset.id)
            putExtra(EXTRA_CONTROL_LAYOUT_JSON, controlLayoutJson)
        }
    }
}
