package git.artdeell.mojo.minx

import android.content.ComponentCallbacks2
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import git.artdeell.mojo.minx.data.ControlLayout
import git.artdeell.mojo.minx.data.MinxAccount
import git.artdeell.mojo.minx.data.MinxScreenRoute
import git.artdeell.mojo.minx.data.SidePanelType
import git.artdeell.mojo.minx.data.MinxPreferencesStore
import git.artdeell.mojo.minx.managers.MinxContentManager
import git.artdeell.mojo.minx.managers.MinxControlsManager
import git.artdeell.mojo.minx.managers.MinxSkinCatalog
import git.artdeell.mojo.minx.perf.MinxPerformanceEngine
import git.artdeell.mojo.minx.ui.screens.MinxControlsEditorScreen
import git.artdeell.mojo.minx.ui.screens.MinxHomeScreen
import git.artdeell.mojo.minx.ui.screens.MinxSidePanelHost
import git.artdeell.mojo.minx.ui.screens.MinxSkinStudioScreen
import git.artdeell.mojo.minx.ui.theme.MinxParallaxBackground
import git.artdeell.mojo.minx.ui.theme.MinxTheme

class MinxLauncherActivity : ComponentActivity() {

    private lateinit var store: MinxPreferencesStore
    private lateinit var contentManager: MinxContentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = MinxPreferencesStore(applicationContext)
        contentManager = MinxContentManager(applicationContext)

        val memoryInfo = MinxPerformanceEngine.detectDeviceMemory(applicationContext)
        val initialSettings = store.loadSettings()
        val initialGameDir = contentManager.resolveGameDir(initialSettings.customGameDir)

        setContent {
            MinxTheme {
                var settings by remember { mutableStateOf(initialSettings) }
                var accounts by remember { mutableStateOf(store.loadAccounts()) }
                var activeUsername by remember { mutableStateOf(store.loadActiveAccountUsername()) }
                var route by remember { mutableStateOf(MinxScreenRoute.HOME) }
                var activePanel by remember { mutableStateOf(SidePanelType.NONE) }

                val gameDir = remember(settings.customGameDir) {
                    contentManager.resolveGameDir(settings.customGameDir)
                }

                var mods by remember { mutableStateOf(contentManager.listMods(initialGameDir)) }
                var shaders by remember { mutableStateOf(contentManager.listShaders(initialGameDir)) }
                var resourcePacks by remember { mutableStateOf(contentManager.listResourcePacks(initialGameDir)) }
                var customSkins by remember { mutableStateOf(store.loadCustomSkins()) }

                var savedLayouts by remember {
                    val loaded = store.loadControlLayouts()
                    mutableStateOf(if (loaded.isEmpty()) MinxControlsManager.defaultLayouts() else loaded)
                }
                var activeLayoutId by remember {
                    mutableStateOf(store.loadActiveLayoutId() ?: savedLayouts.first().id)
                }
                var gamepadMappings by remember { mutableStateOf(store.loadGamepadMappings()) }
                var pendingExportLayout by remember { mutableStateOf<ControlLayout?>(null) }

                val activeAccount = remember(accounts, activeUsername) {
                    accounts.firstOrNull { it.username == activeUsername } ?: accounts.firstOrNull() ?: MinxAccount()
                }
                val activeLayout = remember(savedLayouts, activeLayoutId) {
                    savedLayouts.firstOrNull { it.id == activeLayoutId } ?: savedLayouts.first()
                }
                val effectiveRenderer = remember(settings.renderer, settings.autoFallbackRenderer) {
                    MinxPerformanceEngine.resolveRendererWithFallback(settings.renderer, memoryInfo, settings.autoFallbackRenderer)
                }
                val effectiveRamMb = remember(settings.autoDetectRam, settings.allocatedRamMb) {
                    MinxPerformanceEngine.resolveEffectiveRamMb(settings, memoryInfo)
                }

                // SAF pickers for .jar mods, .zip shaders/packs, .png skins, .json controls
                val modPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    uri ?: return@rememberLauncherForActivityResult
                    contentManager.importMod(gameDir, uri)
                        .onSuccess {
                            mods = contentManager.listMods(gameDir)
                            toast("Imported mod: $it")
                        }
                        .onFailure { toast("Mod import failed: ${it.message}") }
                }

                val shaderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    uri ?: return@rememberLauncherForActivityResult
                    contentManager.importShader(gameDir, uri)
                        .onSuccess {
                            shaders = contentManager.listShaders(gameDir)
                            toast("Imported shader: $it")
                        }
                        .onFailure { toast("Shader import failed: ${it.message}") }
                }

                val packPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    uri ?: return@rememberLauncherForActivityResult
                    contentManager.importResourcePack(gameDir, uri)
                        .onSuccess {
                            resourcePacks = contentManager.listResourcePacks(gameDir)
                            toast("Imported resource pack: $it")
                        }
                        .onFailure { toast("Pack import failed: ${it.message}") }
                }

                val skinPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    uri ?: return@rememberLauncherForActivityResult
                    MinxSkinCatalog.importCustomSkinPng(applicationContext, uri, gameDir)
                        .onSuccess {
                            customSkins = listOf(it) + customSkins
                            store.saveCustomSkins(customSkins)
                            val updatedAcc = activeAccount.copy(activeSkinId = it.id, customSkinPath = it.customFilePath)
                            accounts = accounts.map { a -> if (a.username == activeAccount.username) updatedAcc else a }
                            store.saveAccounts(accounts)
                            toast("Custom PNG skin imported!")
                        }
                        .onFailure { toast(it.message ?: "Invalid skin PNG") }
                }

                val importControlsPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                    uri ?: return@rememberLauncherForActivityResult
                    MinxControlsManager.importLayoutJson(applicationContext, uri)
                        .onSuccess {
                            savedLayouts = savedLayouts + it
                            activeLayoutId = it.id
                            store.saveControlLayouts(savedLayouts)
                            store.saveActiveLayoutId(it.id)
                            toast("Imported layout: ${it.name}")
                        }
                        .onFailure { toast("Import failed: ${it.message}") }
                }

                val exportControlsPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
                    val target = pendingExportLayout ?: return@rememberLauncherForActivityResult
                    uri ?: return@rememberLauncherForActivityResult
                    MinxControlsManager.exportLayoutJson(applicationContext, uri, target)
                        .onSuccess { toast("Exported ${target.name}.json") }
                        .onFailure { toast("Export failed: ${it.message}") }
                    pendingExportLayout = null
                }

                MinxParallaxBackground(parallaxEnabled = settings.parallaxEnabled) {
                    Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                        when (route) {
                            MinxScreenRoute.HOME -> MinxHomeScreen(
                                settings = settings,
                                activeAccount = activeAccount,
                                memoryInfo = memoryInfo,
                                effectiveRenderer = effectiveRenderer,
                                effectiveRamMb = effectiveRamMb,
                                onVersionSelected = {
                                    settings = settings.copy(selectedVersion = it)
                                    store.saveSettings(settings)
                                },
                                onAccountUpdated = { updated ->
                                    val exists = accounts.any { it.username == updated.username }
                                    accounts = if (exists) {
                                        accounts.map { if (it.username == updated.username) updated else aOr(it) }
                                    } else {
                                        accounts + updated
                                    }
                                    activeUsername = updated.username
                                    store.saveAccounts(accounts)
                                    store.saveActiveAccountUsername(updated.username)
                                },
                                onOpenPanel = { panel ->
                                    mods = contentManager.listMods(gameDir)
                                    shaders = contentManager.listShaders(gameDir)
                                    resourcePacks = contentManager.listResourcePacks(gameDir)
                                    activePanel = panel
                                },
                                onOpenSkinStudio = { route = MinxScreenRoute.SKIN_STUDIO },
                                onOpenControlsEditor = { route = MinxScreenRoute.CONTROLS_EDITOR },
                                onLaunchClick = {
                                    if (settings.prioritizeRenderThread) {
                                        MinxPerformanceEngine.prioritizeRenderThread()
                                    }
                                    MinxPerformanceEngine.applyTurboFpsOptions(gameDir, settings)
                                    val jvmArgs = MinxPerformanceEngine.buildOptimizedJvmArgs(settings, memoryInfo)
                                    val activeSkin = MinxSkinCatalog.findById(activeAccount.activeSkinId, customSkins)
                                    val skinFile = MinxSkinCatalog.saveActiveSkinPng(applicationContext, activeSkin, gameDir)

                                    val launchIntent = MinxLaunchContract.buildLaunchIntent(
                                        version = settings.selectedVersion,
                                        account = activeAccount,
                                        renderer = effectiveRenderer,
                                        ramMb = effectiveRamMb,
                                        resolutionScale = settings.resolutionScale,
                                        turboFps = settings.turboFpsMode,
                                        jvmArgs = jvmArgs,
                                        activeSkinPath = skinFile?.absolutePath,
                                        gameDirPath = gameDir.absolutePath,
                                        showWatermark = settings.showMinxWatermark
                                    )
                                    sendBroadcast(launchIntent)
                                    MinxPerformanceEngine.trimLauncherMemory()
                                    toast("Launching ${settings.selectedVersion} (${effectiveRenderer.shortLabel}, ${effectiveRamMb}MB, G1GC)…")
                                }
                            )

                            MinxScreenRoute.SKIN_STUDIO -> MinxSkinStudioScreen(
                                activeAccount = activeAccount,
                                customSkins = customSkins,
                                onBack = { route = MinxScreenRoute.HOME },
                                onApplySkin = {
                                    val skinFile = MinxSkinCatalog.saveActiveSkinPng(applicationContext, it, gameDir)
                                    val updatedAcc = activeAccount.copy(
                                        activeSkinId = it.id,
                                        customSkinPath = skinFile?.absolutePath
                                    )
                                    accounts = accounts.map { a -> if (a.username == activeAccount.username) updatedAcc else a }
                                    store.saveAccounts(accounts)
                                    toast("Applied skin: ${it.name}")
                                },
                                onUploadPng = { skinPicker.launch(arrayOf("image/png")) }
                            )

                            MinxScreenRoute.CONTROLS_EDITOR -> MinxControlsEditorScreen(
                                layouts = savedLayouts,
                                activeLayout = activeLayout,
                                gamepadMappings = gamepadMappings,
                                onBack = { route = MinxScreenRoute.HOME },
                                onSelectLayout = {
                                    activeLayoutId = it.id
                                    store.saveActiveLayoutId(it.id)
                                },
                                onSaveLayout = {
                                    savedLayouts = savedLayouts.map { l -> if (l.id == it.id) it else l }
                                    store.saveControlLayouts(savedLayouts)
                                    toast("Saved layout: ${it.name}")
                                },
                                onImportJson = { importControlsPicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                onExportJson = { layout ->
                                    pendingExportLayout = layout
                                    exportControlsPicker.launch("${layout.name.replace(" ", "_")}.json")
                                },
                                onUpdateGamepadMappings = {
                                    gamepadMappings = it
                                    store.saveGamepadMappings(it)
                                }
                            )
                        }

                        MinxSidePanelHost(
                            activePanel = activePanel,
                            onDismiss = { activePanel = SidePanelType.NONE },
                            mods = mods,
                            shaders = shaders,
                            resourcePacks = resourcePacks,
                            settings = settings,
                            memoryInfo = memoryInfo,
                            onImportMod = { modPicker.launch(arrayOf("application/java-archive", "application/octet-stream", "*/*")) },
                            onToggleMod = { mod ->
                                if (contentManager.toggleMod(mod)) {
                                    mods = contentManager.listMods(gameDir)
                                }
                            },
                            onDeleteMod = {
                                if (contentManager.deleteFile(it.filePath)) {
                                    mods = contentManager.listMods(gameDir)
                                }
                            },
                            onImportShader = { shaderPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            onSelectShader = { shader ->
                                contentManager.setActiveShader(gameDir, shader?.fileName)
                                shaders = contentManager.listShaders(gameDir)
                            },
                            onDeleteShader = {
                                if (contentManager.deleteFile(it.filePath)) {
                                    shaders = contentManager.listShaders(gameDir)
                                }
                            },
                            onApplyShaderPreset = {
                                settings = settings.copy(activeShaderPreset = it)
                                store.saveSettings(settings)
                                contentManager.applyShaderPreset(gameDir, it)
                                toast("Applied ${it.displayName} shader preset")
                            },
                            onImportResourcePack = { packPicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            onToggleResourcePack = {
                                val updated = resourcePacks.map { p -> if (p.filePath == it.filePath) p.copy(enabled = !p.enabled) else p }
                                resourcePacks = updated
                                contentManager.applyResourcePacksOrder(gameDir, updated.filter { p -> p.enabled }.map { p -> p.fileName })
                            },
                            onMoveResourcePack = {
                                from, to ->
                                val mutable = resourcePacks.toMutableList()
                                val moved = mutable.removeAt(from)
                                mutable.add(to, moved)
                                resourcePacks = mutable.mapIndexed { idx, p -> p.copy(priorityIndex = idx) }
                                contentManager.applyResourcePacksOrder(gameDir, resourcePacks.filter { p -> p.enabled }.map { p -> p.fileName })
                            },
                            onDeleteResourcePack = {
                                if (contentManager.deleteFile(it.filePath)) {
                                    resourcePacks = contentManager.listResourcePacks(gameDir)
                                }
                            },
                            onApplyResourcePacks = {
                                contentManager.applyResourcePacksOrder(
                                    gameDir,
                                    resourcePacks.filter { it.enabled }.map { it.fileName }
                                )
                                toast("Applied resource pack order to options.txt")
                            },
                            onUpdateSettings = {
                                settings = it
                                store.saveSettings(settings)
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            MinxPerformanceEngine.trimLauncherMemory()
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun aOr(account: MinxAccount): MinxAccount = account
}
