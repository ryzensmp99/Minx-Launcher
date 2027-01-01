package git.artdeell.mojo.minx

import android.content.Context
import android.content.Intent
import com.google.gson.GsonBuilder
import java.io.File

object MinxCoreBridge {

    data class LaunchSummary(
        val resolvedRenderer: MinxRenderer,
        val jvmArgs: String,
        val skinPath: String,
        val handoffOpenedCore: Boolean
    )

    fun launchGame(
        context: Context,
        account: MinxAccount,
        settings: MinxSettings,
        ramInfo: DeviceRamInfo,
        contentManager: MinxContentManager,
        activeLayout: MinxControlLayout,
        controlsManager: MinxControlsManager
    ): LaunchSummary {
        val resolvedRenderer = MinxPerformanceEngine.resolveRendererWithFallback(
            requested = settings.renderer,
            context = context,
            autoFallback = settings.autoFallbackRenderer
        )

        val jvmArgs = MinxPerformanceEngine.buildOptimizedJvmArgs(
            ramMb = settings.ramMb,
            turboFps = settings.turboFpsEnabled,
            customArgs = settings.customJvmArgs,
            safeMaxMb = ramInfo.safeMaxMb
        )

        val activeSkinFile = contentManager.getActiveSkinOutputFile()
        if (settings.customSkinPath.isNotBlank() && File(settings.customSkinPath).exists()) {
            MinxSkinRenderer.copyCustomSkinToActive(settings.customSkinPath, activeSkinFile)
        } else {
            val preset = MinxSkinCatalog.findById(settings.activeSkinId)
            MinxSkinRenderer.exportPresetSkinToPng(preset, activeSkinFile)
        }

        MinxPerformanceEngine.applyTurboOptionsToGameDir(contentManager.gameDir, settings)
        contentManager.applyShaderConfig(settings.activeShader, settings.shaderPreset)
        MinxPerformanceEngine.applyRenderThreadPriority(settings.turboFpsEnabled)

        val layoutJson = controlsManager.exportLayoutJson(activeLayout)

        // Persist launch snapshot for the Java launcher core hook to inspect
        writeLaunchSnapshot(
            gameDir = contentManager.gameDir,
            version = settings.selectedVersion,
            account = account,
            settings = settings,
            renderer = resolvedRenderer,
            jvmArgs = jvmArgs,
            skinPath = activeSkinFile.absolutePath
        )

        // Release launcher preview bitmaps to minimize RAM footprint during gameplay
        MinxPerformanceEngine.releaseLauncherCachesBeforeLaunch()

        val launchIntent = MinxLaunchContract.buildLaunchIntent(
            version = settings.selectedVersion,
            account = account,
            settings = settings,
            resolvedRenderer = resolvedRenderer,
            jvmArgs = jvmArgs,
            skinPath = activeSkinFile.absolutePath,
            gameDir = contentManager.gameDir,
            controlLayoutJson = layoutJson
        ).apply {
            setPackage(context.packageName)
        }
        context.sendBroadcast(launchIntent)

        val openedCore = tryOpenLegacyCoreActivity(context, launchIntent)

        return LaunchSummary(
            resolvedRenderer = resolvedRenderer,
            jvmArgs = jvmArgs,
            skinPath = activeSkinFile.absolutePath,
            handoffOpenedCore = openedCore
        )
    }

    private fun writeLaunchSnapshot(
        gameDir: File,
        version: String,
        account: MinxAccount,
        settings: MinxSettings,
        renderer: MinxRenderer,
        jvmArgs: String,
        skinPath: String
    ) {
        runCatching {
            val map = linkedMapOf(
                "edition" to MinxBranding.EDITION_NAME,
                "watermark" to MinxBranding.WATERMARK,
                "telemetry" to false,
                "version" to version,
                "username" to account.username,
                "uuid" to account.uuid,
                "accountType" to account.type.id,
                "renderer" to renderer.id,
                "ramMb" to settings.ramMb,
                "resolutionScale" to settings.resolutionScale,
                "turboFps" to settings.turboFpsEnabled,
                "jvmArgs" to jvmArgs,
                "skinPath" to skinPath,
                "shader" to settings.activeShader,
                "shaderPreset" to settings.shaderPreset.id
            )
            val json = GsonBuilder().setPrettyPrinting().create().toJson(map)
            File(gameDir, "minx_launch_config.json").writeText(json)
        }
    }

    private fun tryOpenLegacyCoreActivity(context: Context, launchIntent: Intent): Boolean {
        val candidates = listOf(
            "git.artdeell.mojo.LauncherActivity",
            "net.kdt.pojavlaunch.LauncherActivity"
        )
        for (className in candidates) {
            val target = runCatching { Class.forName(className) }.getOrNull() ?: continue
            val activityIntent = Intent(context, target).apply {
                putExtras(launchIntent)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return runCatching {
                context.startActivity(activityIntent)
                true
            }.getOrDefault(false)
        }
        return false
    }
}
