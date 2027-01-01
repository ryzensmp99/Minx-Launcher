package git.artdeell.mojo.minx

import android.content.Intent
import git.artdeell.mojo.minx.data.MinxAccount
import git.artdeell.mojo.minx.data.RendererType

/**
 * Structured launch payload passed from the Compose Glass UI to the core Java launcher.
 */
object MinxLaunchContract {
    const val EXTRA_VERSION = "minx_version"
    const val EXTRA_USERNAME = "minx_username"
    const val EXTRA_UUID = "minx_uuid"
    const val EXTRA_ACCOUNT_TYPE = "minx_account_type"
    const val EXTRA_RENDERER = "minx_renderer"
    const val EXTRA_RAM_MB = "minx_ram_mb"
    const val EXTRA_RESOLUTION_SCALE = "minx_resolution_scale"
    const val EXTRA_TURBO_FPS = "minx_turbo_fps"
    const val EXTRA_JVM_ARGS = "minx_jvm_args"
    const val EXTRA_SKIN_PATH = "minx_skin_path"
    const val EXTRA_GAME_DIR = "minx_game_dir"
    const val EXTRA_WATERMARK = "minx_watermark"

    fun buildLaunchIntent(
        version: String,
        account: MinxAccount,
        renderer: RendererType,
        ramMb: Int,
        resolutionScale: Float,
        turboFps: Boolean,
        jvmArgs: List<String>,
        activeSkinPath: String?,
        gameDirPath: String,
        showWatermark: Boolean
    ): Intent {
        return Intent(MinxBranding.ACTION_LAUNCH_GAME).apply {
            putExtra(EXTRA_VERSION, version)
            putExtra(EXTRA_USERNAME, account.username)
            putExtra(EXTRA_UUID, account.uuid)
            putExtra(EXTRA_ACCOUNT_TYPE, account.type.name)
            putExtra(EXTRA_RENDERER, renderer.id)
            putExtra(EXTRA_RAM_MB, ramMb)
            putExtra(EXTRA_RESOLUTION_SCALE, resolutionScale)
            putExtra(EXTRA_TURBO_FPS, turboFps)
            putExtra(EXTRA_JVM_ARGS, jvmArgs.joinToString(" "))
            putExtra(EXTRA_SKIN_PATH, activeSkinPath ?: "")
            putExtra(EXTRA_GAME_DIR, gameDirPath)
            putExtra(EXTRA_WATERMARK, showWatermark)
        }
    }
}
