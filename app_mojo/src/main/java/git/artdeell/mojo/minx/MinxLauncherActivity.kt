package git.artdeell.mojo.minx

import android.content.ComponentCallbacks2
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import git.artdeell.mojo.minx.ui.MinxControlsEditorScreen
import git.artdeell.mojo.minx.ui.MinxHomeScreen
import git.artdeell.mojo.minx.ui.MinxParallaxBackground
import git.artdeell.mojo.minx.ui.MinxSidePanelOverlay
import git.artdeell.mojo.minx.ui.MinxSkinStudioScreen
import git.artdeell.mojo.minx.ui.MinxTheme

class MinxLauncherActivity : ComponentActivity() {

    private val lastGamepadKeyState = mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = MinxPreferences(this)
        val contentManager = MinxContentManager(this)
        val controlsManager = MinxControlsManager(this, prefs)
        val ramInfo = MinxPerformanceEngine.detectDeviceRam(this)

        setContent {
            MinxTheme {
                var settings by remember { mutableStateOf(prefs.loadSettings(ramInfo.recommendedMb)) }
                var account by remember { mutableStateOf(prefs.loadAccount()) }
                var currentScreen by remember { mutableStateOf(MinxScreen.HOME) }
                var activePanel by remember { mutableStateOf(SidePanelType.NONE) }
                var statusMessage by remember { mutableStateOf<String?>(null) }

                var mods by remember { mutableStateOf(contentManager.listMods()) }
                var shaders by remember { mutableStateOf(contentManager.listShaders(settings.activeShader)) }
                var packs by remember { mutableStateOf(contentManager.listResourcePacks()) }
                var layouts by remember { mutableStateOf(controlsManager.loadLayouts()) }
                val gamepadBindings = remember { controlsManager.loadGamepadBindings() }
                val connectedGamepads = remember { controlsManager.detectConnectedGamepads() }
                var pendingExportLayout by remember { mutableStateOf<MinxControlLayout?>(null) }

                val updateSettings: (MinxSettings) -> Unit = { updated ->
                    settings = updated
                    prefs.saveSettings(updated)
                }

                val modPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) {
                        val added = contentManager.importMod(uri)
                        mods = contentManager.listMods()
                        Toast.makeText(
                            this,
                            if (added != null) "Imported mod: ${added.name}" else "Failed to import mod",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                val shaderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) {
                        val added = contentManager.importShader(uri)
                        shaders = contentManager.listShaders(settings.activeShader)
                        Toast.makeText(
                            this,
                            if (added != null) "Imported shader: ${added.name}" else "Failed to import shader",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                val packPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) {
                        val added = contentManager.importResourcePack(uri)
                        packs = contentManager.listResourcePacks()
                        Toast.makeText(
                            this,
                            if (added != null) "Imported pack: ${added.name}" else "Failed to import pack",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                val skinPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) {
                        val file = contentManager.importCustomSkin(uri)
                        if (file != null) {
                            updateSettings(settings.copy(customSkinPath = file.absolutePath))
                            Toast.makeText(this, "Custom .PNG skin applied!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Failed to load skin PNG", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                val controlImportPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) {
                        val imported = controlsManager.importLayoutFromUri(uri)
                        if (imported != null) {
                            val next = layouts + imported
                            layouts = next
                            controlsManager.saveLayouts(next)
                            updateSettings(settings.copy(activeControlLayoutId = imported.id))
                            Toast.makeText(this, "Imported layout: ${imported.name}", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Invalid control JSON file", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                val controlExportPicker = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    val target = pendingExportLayout
                    if (uri != null && target != null) {
                        val ok = controlsManager.exportLayoutToUri(uri, target)
                        Toast.makeText(
                            this,
                            if (ok) "Exported ${target.name}.json" else "Export failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    pendingExportLayout = null
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    MinxParallaxBackground(parallaxEnabled = settings.parallaxEnabled)

                    when (currentScreen) {
                        MinxScreen.HOME -> {
                            MinxHomeScreen(
                                account = account,
                                settings = settings,
                                ramInfo = ramInfo,
                                activePanel = activePanel,
                                statusMessage = statusMessage,
                                onVersionSelected = { ver ->
                                    updateSettings(settings.copy(selectedVersion = ver))
                                },
                                onAccountUpdated = { updated ->
                                    account = updated
                                    prefs.saveAccount(updated)
                                    updateSettings(
                                        settings.copy(
                                            elyByEnabled = updated.type == AccountType.ELY_BY,
                                            elyByEndpoint = updated.elyByServerUrl
                                        )
                                    )
                                },
                                onOpenPanel = { panel ->
                                    if (panel == SidePanelType.MODS) mods = contentManager.listMods()
                                    if (panel == SidePanelType.SHADERS) shaders = contentManager.listShaders(settings.activeShader)
                                    if (panel == SidePanelType.RESOURCE_PACKS) packs = contentManager.listResourcePacks()
                                    activePanel = if (activePanel == panel) SidePanelType.NONE else panel
                                },
                                onOpenSkinStudio = {
                                    activePanel = SidePanelType.NONE
                                    currentScreen = MinxScreen.SKIN_STUDIO
                                },
                                onOpenControlsEditor = {
                                    activePanel = SidePanelType.NONE
                                    currentScreen = MinxScreen.CONTROLS_EDITOR
                                },
                                onPlayClicked = {
                                    val activeLayout = layouts.firstOrNull { it.id == settings.activeControlLayoutId } ?: layouts.first()
                                    val summary = MinxCoreBridge.launchGame(
                                        context = this@MinxLauncherActivity,
                                        account = account,
                                        settings = settings,
                                        ramInfo = ramInfo,
                                        contentManager = contentManager,
                                        activeLayout = activeLayout,
                                        controlsManager = controlsManager
                                    )
                                    statusMessage = "${MinxBranding.EDITION_NAME} • ${summary.resolvedRenderer.shortLabel} • ${settings.ramMb}MB G1GC"
                                    Toast.makeText(
                                        this@MinxLauncherActivity,
                                        if (summary.handoffOpenedCore) "Launching ${settings.selectedVersion}..." else "Launch profile ready (${summary.resolvedRenderer.shortLabel})",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )

                            MinxSidePanelOverlay(
                                activePanel = activePanel,
                                settings = settings,
                                ramInfo = ramInfo,
                                mods = mods,
                                shaders = shaders,
                                resourcePacks = resourcePacks,
                                onDismiss = { activePanel = SidePanelType.NONE },
                                onImportMod = { modPicker.launch(arrayOf("application/java-archive", "application/octet-stream", "*/*")) },
                                onToggleMod = { item ->
                                    contentManager.toggleMod(item)
                                    mods = contentManager.listMods()
                                },
                                onDeleteMod = { item ->
                                    contentManager.deleteContentItem(item)
                                    mods = contentManager.listMods()
                                },
                                onImportShader = { shaderPicker.launch(arrayOf("application/zip", "*/*")) },
                                onSelectShader = { fileName ->
                                    updateSettings(settings.copy(activeShader = fileName))
                                    contentManager.applyShaderConfig(fileName, settings.shaderPreset)
                                    shaders = contentManager.listShaders(fileName)
                                },
                                onSelectShaderPreset = { preset ->
                                    updateSettings(settings.copy(shaderPreset = preset))
                                    contentManager.applyShaderConfig(settings.activeShader, preset)
                                },
                                onDeleteShader = { item ->
                                    contentManager.deleteContentItem(item)
                                    if (settings.activeShader == item.fileName) {
                                        updateSettings(settings.copy(activeShader = ""))
                                    }
                                    shaders = contentManager.listShaders(settings.activeShader)
                                },
                                onImportPack = { packPicker.launch(arrayOf("application/zip", "*/*")) },
                                onTogglePack = { item ->
                                    contentManager.toggleMod(item)
                                    val nextActive = packs.mapNotNull {
                                        if (it.path == item.path) {
                                            if (!item.enabled) it.fileName else null
                                        } else if (it.enabled) {
                                            it.fileName
                                        } else null
                                    }
                                    contentManager.saveResourcePackOrder(nextActive)
                                    packs = contentManager.listResourcePacks()
                                },
                                onMovePackUp = { idx ->
                                    val active = packs.filter { it.enabled }.map { it.fileName }.toMutableList()
                                    if (idx > 0 && idx < active.size) {
                                        val moved = active.removeAt(idx)
                                        active.add(idx - 1, moved)
                                        contentManager.saveResourcePackOrder(active)
                                        packs = contentManager.listResourcePacks()
                                    }
                                },
                                onMovePackDown = { idx ->
                                    val active = packs.filter { it.enabled }.map { it.fileName }.toMutableList()
                                    if (idx >= 0 && idx < active.lastIndex) {
                                        val moved = active.removeAt(idx)
                                        active.add(idx + 1, moved)
                                        contentManager.saveResourcePackOrder(active)
                                        packs = contentManager.listResourcePacks()
                                    }
                                },
                                onDeletePack = { item ->
                                    contentManager.deleteContentItem(item)
                                    packs = contentManager.listResourcePacks()
                                },
                                onSettingsChanged = updateSettings,
                                onClearCache = {
                                    MinxPerformanceEngine.releaseLauncherCachesBeforeLaunch()
                                    Toast.makeText(this@MinxLauncherActivity, "Launcher RAM cache trimmed", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }

                        MinxScreen.SKIN_STUDIO -> {
                            MinxSkinStudioScreen(
                                activeSkinId = settings.activeSkinId,
                                customSkinPath = settings.customSkinPath,
                                onApplyPreset = { preset ->
                                    val out = contentManager.getActiveSkinOutputFile()
                                    MinxSkinRenderer.exportPresetSkinToPng(preset, out)
                                    updateSettings(settings.copy(activeSkinId = preset.id, customSkinPath = ""))
                                    Toast.makeText(this@MinxLauncherActivity, "Applied skin: ${preset.name}", Toast.LENGTH_SHORT).show()
                                },
                                onUploadCustomPng = { skinPicker.launch(arrayOf("image/png")) },
                                onBack = { currentScreen = MinxScreen.HOME }
                            )
                        }

                        MinxScreen.CONTROLS_EDITOR -> {
                            MinxControlsEditorScreen(
                                layouts = layouts,
                                activeLayoutId = settings.activeControlLayoutId,
                                gamepadBindings = gamepadBindings,
                                connectedGamepads = connectedGamepads,
                                lastGamepadKeyLabel = lastGamepadKeyState.value,
                                onSelectLayout = { id ->
                                    updateSettings(settings.copy(activeControlLayoutId = id))
                                },
                                onUpdateLayout = { updated ->
                                    val next = layouts.map { if (it.id == updated.id) updated else it }
                                    layouts = next
                                    controlsManager.saveLayouts(next)
                                },
                                onImportJson = { controlImportPicker.launch(arrayOf("application/json", "*/*")) },
                                onExportJson = { layout ->
                                    pendingExportLayout = layout
                                    controlExportPicker.launch("${layout.name.lowercase()}_controls.json")
                                },
                                onBack = { currentScreen = MinxScreen.HOME }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val source = event?.source ?: 0
        val isGamepad = (source and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (source and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
        if (isGamepad) {
            lastGamepadKeyState.value = "${KeyEvent.keyCodeToString(keyCode)} (code $keyCode)"
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            MinxSkinRenderer.clearCache()
        }
    }
}
