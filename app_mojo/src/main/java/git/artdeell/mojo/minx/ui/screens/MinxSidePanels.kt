package git.artdeell.mojo.minx.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.MinxBranding
import git.artdeell.mojo.minx.data.DeviceMemoryInfo
import git.artdeell.mojo.minx.data.FpsProfile
import git.artdeell.mojo.minx.data.MinxModItem
import git.artdeell.mojo.minx.data.MinxResourcePackItem
import git.artdeell.mojo.minx.data.MinxSettings
import git.artdeell.mojo.minx.data.MinxShaderItem
import git.artdeell.mojo.minx.data.RendererType
import git.artdeell.mojo.minx.data.ShaderPreset
import git.artdeell.mojo.minx.data.SidePanelType
import git.artdeell.mojo.minx.ui.theme.MinxGlassCard
import git.artdeell.mojo.minx.ui.theme.MinxPalette
import kotlin.math.roundToInt

@Composable
fun MinxSidePanelHost(
    activePanel: SidePanelType,
    onDismiss: () -> Unit,
    mods: List<MinxModItem>,
    shaders: List<MinxShaderItem>,
    resourcePacks: List<MinxResourcePackItem>,
    settings: MinxSettings,
    memoryInfo: DeviceMemoryInfo,
    onImportMod: () -> Unit,
    onToggleMod: (MinxModItem) -> Unit,
    onDeleteMod: (MinxModItem) -> Unit,
    onImportShader: () -> Unit,
    onSelectShader: (MinxShaderItem?) -> Unit,
    onDeleteShader: (MinxShaderItem) -> Unit,
    onApplyShaderPreset: (ShaderPreset) -> Unit,
    onImportResourcePack: () -> Unit,
    onToggleResourcePack: (MinxResourcePackItem) -> Unit,
    onMoveResourcePack: (Int, Int) -> Unit,
    onDeleteResourcePack: (MinxResourcePackItem) -> Unit,
    onApplyResourcePacks: () -> Unit,
    onUpdateSettings: (MinxSettings) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = activePanel != SidePanelType.NONE,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x9902050C))
                    .clickable(onClick = onDismiss)
            )
        }

        AnimatedVisibility(
            visible = activePanel != SidePanelType.NONE,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            MinxGlassCard(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 430.dp)
                    .padding(10.dp),
                backgroundColor = Color(0xCC0D162B),
                borderColor = MinxPalette.GlassBorder,
                shape = RoundedCornerShape(24.dp)
            ) {
                when (activePanel) {
                    SidePanelType.MODS -> ModsPanelContent(
                        mods = mods,
                        onClose = onDismiss,
                        onImport = onImportMod,
                        onToggle = onToggleMod,
                        onDelete = onDeleteMod
                    )
                    SidePanelType.SHADERS -> ShadersPanelContent(
                        shaders = shaders,
                        activePreset = settings.activeShaderPreset,
                        onClose = onDismiss,
                        onImport = onImportShader,
                        onSelect = onSelectShader,
                        onDelete = onDeleteShader,
                        onApplyPreset = onApplyShaderPreset
                    )
                    SidePanelType.RESOURCE_PACKS -> ResourcePacksPanelContent(
                        packs = resourcePacks,
                        onClose = onDismiss,
                        onImport = onImportResourcePack,
                        onToggle = onToggleResourcePack,
                        onMove = onMoveResourcePack,
                        onDelete = onDeleteResourcePack,
                        onApply = onApplyResourcePacks
                    )
                    SidePanelType.SETTINGS -> SettingsPanelContent(
                        settings = settings,
                        memoryInfo = memoryInfo,
                        onClose = onDismiss,
                        onUpdate = onUpdateSettings
                    )
                    SidePanelType.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun PanelHeader(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MinxPalette.AccentCyan.copy(alpha = 0.16f))
                .border(1.dp, MinxPalette.AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MinxPalette.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MinxPalette.TextSecondary, fontSize = 12.sp)
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MinxPalette.TextSecondary)
        }
    }
}

@Composable
private fun ModsPanelContent(
    mods: List<MinxModItem>,
    onClose: () -> Unit,
    onImport: () -> Unit,
    onToggle: (MinxModItem) -> Unit,
    onDelete: (MinxModItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(mods, query) {
        if (query.isBlank()) mods else mods.filter { it.displayName.contains(query, true) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        PanelHeader(
            title = "Mods Manager",
            subtitle = "${mods.count { it.enabled }} enabled • ${mods.size} total",
            icon = { Icon(Icons.Rounded.Extension, null, tint = MinxPalette.AccentCyan) },
            onClose = onClose
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search mods…", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MinxPalette.TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = minxTextFieldColors()
            )
            Button(
                onClick = onImport,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MinxPalette.AccentCyan),
                modifier = Modifier.height(54.dp)
            ) {
                Icon(Icons.Rounded.Upload, null, tint = Color(0xFF041018))
                Spacer(Modifier.width(4.dp))
                Text(".jar", color = Color(0xFF041018), fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(12.dp))
        if (filtered.isEmpty()) {
            EmptyPanelHint("No .jar mods found. Tap +.jar to import Fabric/Forge/Optimization mods.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.filePath }) { mod ->
                    MinxGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        borderColor = if (mod.enabled) MinxPalette.AccentCyan.copy(alpha = 0.5f) else MinxPalette.GlassBorderSubtle
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mod.displayName,
                                    color = MinxPalette.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatBytes(mod.sizeBytes),
                                    color = MinxPalette.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = mod.enabled,
                                onCheckedChange = { onToggle(mod) },
                                colors = SwitchDefaults.colors(checkedThumbColor = MinxPalette.AccentCyan)
                            )
                            IconButton(onClick = { onDelete(mod) }) {
                                Icon(Icons.Rounded.Delete, null, tint = MinxPalette.Danger.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShadersPanelContent(
    shaders: List<MinxShaderItem>,
    activePreset: ShaderPreset,
    onClose: () -> Unit,
    onImport: () -> Unit,
    onSelect: (MinxShaderItem?) -> Unit,
    onDelete: (MinxShaderItem) -> Unit,
    onApplyPreset: (ShaderPreset) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        PanelHeader(
            title = "Shaders Panel",
            subtitle = "Import .zip packs & tune presets",
            icon = { Icon(Icons.Rounded.AutoAwesome, null, tint = MinxPalette.AccentViolet) },
            onClose = onClose
        )

        Text("Performance Preset", color = MinxPalette.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ShaderPreset.entries.forEach { preset ->
                FilterChip(
                    selected = activePreset == preset,
                    onClick = { onApplyPreset(preset) },
                    label = { Text(preset.displayName, fontWeight = FontWeight.SemiBold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MinxPalette.AccentViolet.copy(alpha = 0.35f),
                        selectedLabelColor = MinxPalette.TextPrimary
                    )
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onImport,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MinxPalette.AccentViolet)
        ) {
            Icon(Icons.Rounded.Upload, null)
            Spacer(Modifier.width(6.dp))
            Text("Import Shaderpack (.zip)", fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = { onSelect(null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Disable Active Shader (Max FPS)", color = MinxPalette.TextPrimary, fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))
        if (shaders.isEmpty()) {
            EmptyPanelHint("No shaderpacks found. Import a lightweight .zip shaderpack for Minx Edition.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shaders, key = { it.filePath }) { shader ->
                    MinxGlassCard(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(shader) },
                        shape = RoundedCornerShape(14.dp),
                        borderColor = if (shader.active) MinxPalette.AccentViolet else MinxPalette.GlassBorderSubtle
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    shader.displayName,
                                    color = MinxPalette.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    if (shader.active) "ACTIVE • ${formatBytes(shader.sizeBytes)}" else formatBytes(shader.sizeBytes),
                                    color = if (shader.active) MinxPalette.AccentViolet else MinxPalette.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            if (shader.active) {
                                Icon(Icons.Rounded.Check, null, tint = MinxPalette.AccentViolet)
                            }
                            IconButton(onClick = { onDelete(shader) }) {
                                Icon(Icons.Rounded.Delete, null, tint = MinxPalette.Danger.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourcePacksPanelContent(
    packs: List<MinxResourcePackItem>,
    onClose: () -> Unit,
    onImport: () -> Unit,
    onToggle: (MinxResourcePackItem) -> Unit,
    onMove: (Int, Int) -> Unit,
    onDelete: (MinxResourcePackItem) -> Unit,
    onApply: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        PanelHeader(
            title = "Resource Packs",
            subtitle = "Reorder priority & apply to options.txt",
            icon = { Icon(Icons.Rounded.Layers, null, tint = MinxPalette.AccentEmerald) },
            onClose = onClose
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onImport,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MinxPalette.AccentEmerald)
            ) {
                Icon(Icons.Rounded.Upload, null, tint = Color(0xFF03140A))
                Spacer(Modifier.width(4.dp))
                Text("Import .zip", color = Color(0xFF03140A), fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onApply,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Check, null, tint = MinxPalette.AccentEmerald)
                Spacer(Modifier.width(4.dp))
                Text("Apply", color = MinxPalette.TextPrimary)
            }
        }

        Spacer(Modifier.height(12.dp))
        if (packs.isEmpty()) {
            EmptyPanelHint("No resource packs found. Import .zip texture or FPS boost packs here.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(packs, key = { _, p -> p.filePath }) { index, pack ->
                    MinxGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        borderColor = if (pack.enabled) MinxPalette.AccentEmerald.copy(alpha = 0.6f) else MinxPalette.GlassBorderSubtle
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                IconButton(
                                    onClick = { if (index > 0) onMove(index, index - 1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, null, tint = MinxPalette.TextSecondary, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { if (index < packs.lastIndex) onMove(index, index + 1) },
                                    enabled = index < packs.lastIndex,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, null, tint = MinxPalette.TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    pack.displayName,
                                    color = MinxPalette.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Priority #${index + 1} • ${formatBytes(pack.sizeBytes)}",
                                    color = MinxPalette.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = pack.enabled,
                                onCheckedChange = { onToggle(pack) },
                                colors = SwitchDefaults.colors(checkedThumbColor = MinxPalette.AccentEmerald)
                            )
                            IconButton(onClick = { onDelete(pack) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.Delete, null, tint = MinxPalette.Danger.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPanelContent(
    settings: MinxSettings,
    memoryInfo: DeviceMemoryInfo,
    onClose: () -> Unit,
    onUpdate: (MinxSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PanelHeader(
            title = "Performance & Settings",
            subtitle = "${memoryInfo.abiLabel} • ${memoryInfo.totalRamMb} MB RAM • GLES ${memoryInfo.glEsMajor}",
            icon = { Icon(Icons.Rounded.Settings, null, tint = MinxPalette.AccentCyan) },
            onClose = onClose
        )

        // Turbo FPS highlight card
        MinxGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            borderColor = if (settings.turboFpsMode) MinxPalette.AccentAmber else MinxPalette.GlassBorderSubtle,
            backgroundColor = if (settings.turboFpsMode) Color(0x33F59E0B) else MinxPalette.GlassSurface
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Bolt, null, tint = MinxPalette.AccentAmber, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Turbo FPS Mode", color = MinxPalette.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "Minimal particles, fast clouds, render thread priority & low-end optimizations",
                        color = MinxPalette.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = settings.turboFpsMode,
                    onCheckedChange = { enabled ->
                        onUpdate(
                            settings.copy(
                                turboFpsMode = enabled,
                                fpsProfile = if (enabled) FpsProfile.TURBO_60 else FpsProfile.BALANCED,
                                resolutionScale = if (enabled) settings.resolutionScale.coerceAtMost(0.80f) else settings.resolutionScale
                            )
                        )
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = MinxPalette.AccentAmber)
                )
            }
        }

        // Renderer selector
        Text("Renderer Backend", color = MinxPalette.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            RendererType.entries.forEach { renderer ->
                val selected = settings.renderer == renderer
                MinxGlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { onUpdate(settings.copy(renderer = renderer)) },
                    shape = RoundedCornerShape(12.dp),
                    borderColor = if (selected) MinxPalette.AccentCyan else MinxPalette.GlassBorderSubtle
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(renderer.displayName, color = MinxPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(renderer.description, color = MinxPalette.TextSecondary, fontSize = 11.sp)
                        }
                        if (selected) {
                            Icon(Icons.Rounded.Check, null, tint = MinxPalette.AccentCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        SettingSwitchRow(
            title = "Auto Renderer Fallback",
            subtitle = "Automatically fall back to GL4ES/LTW if selected backend fails",
            checked = settings.autoFallbackRenderer,
            onCheckedChange = { onUpdate(settings.copy(autoFallbackRenderer = it)) }
        )

        HorizontalDivider(color = MinxPalette.GlassBorderSubtle)

        // Resolution scale slider (70% - 100%)
        val scalePct = (settings.resolutionScale * 100f).roundToInt()
        Text("Resolution Scale: $scalePct%", color = MinxPalette.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Slider(
            value = settings.resolutionScale.coerceIn(0.70f, 1.00f),
            onValueChange = { onUpdate(settings.copy(resolutionScale = it)) },
            valueRange = 0.70f..1.00f,
            steps = 5,
            colors = SliderDefaults.colors(thumbColor = MinxPalette.AccentCyan, activeTrackColor = MinxPalette.AccentCyan)
        )

        // Smart RAM allocation slider
        SettingSwitchRow(
            title = "Smart Auto RAM Cap",
            subtitle = "Recommended safe cap: ${memoryInfo.recommendedRamMb} MB (avoids OOM/LMK crashes)",
            checked = settings.autoDetectRam,
            onCheckedChange = { onUpdate(settings.copy(autoDetectRam = it, allocatedRamMb = memoryInfo.recommendedRamMb)) }
        )
        val effectiveRam = if (settings.autoDetectRam) memoryInfo.recommendedRamMb else settings.allocatedRamMb
        Text("RAM Allocation: $effectiveRam MB / Safe Max ${memoryInfo.safeMaxRamMb} MB", color = MinxPalette.TextPrimary, fontSize = 13.sp)
        Slider(
            value = effectiveRam.toFloat().coerceIn(512f, memoryInfo.safeMaxRamMb.toFloat()),
            onValueChange = { onUpdate(settings.copy(autoDetectRam = false, allocatedRamMb = (it / 128f).roundToInt() * 128)) },
            valueRange = 512f..memoryInfo.safeMaxRamMb.toFloat().coerceAtLeast(1024f),
            enabled = !settings.autoDetectRam,
            colors = SliderDefaults.colors(thumbColor = MinxPalette.AccentViolet, activeTrackColor = MinxPalette.AccentViolet)
        )

        HorizontalDivider(color = MinxPalette.GlassBorderSubtle)

        // Visual & battery settings
        SettingSwitchRow(
            title = "Motion-Reactive Parallax",
            subtitle = if (settings.parallaxEnabled) "Gyro/accelerometer depth shift enabled" else "Static Dark Mode active (saves battery)",
            checked = settings.parallaxEnabled,
            onCheckedChange = { onUpdate(settings.copy(parallaxEnabled = it)) }
        )
        SettingSwitchRow(
            title = "Minx Edition Watermark",
            subtitle = "Display clean Minx Edition badge during loading",
            checked = settings.showMinxWatermark,
            onCheckedChange = { onUpdate(settings.copy(showMinxWatermark = it)) }
        )
        SettingSwitchRow(
            title = "Prioritize Render Thread",
            subtitle = "Boost game thread priority when launching",
            checked = settings.prioritizeRenderThread,
            onCheckedChange = { onUpdate(settings.copy(prioritizeRenderThread = it)) }
        )

        // Custom JVM arguments editor
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Custom JVM Arguments", color = MinxPalette.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            OutlinedButton(
                onClick = { onUpdate(settings.copy(customJvmArgs = MinxBranding.DEFAULT_G1GC_FLAGS)) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Reset G1GC", fontSize = 11.sp, color = MinxPalette.AccentCyan)
            }
        }
        OutlinedTextField(
            value = settings.customJvmArgs,
            onValueChange = { onUpdate(settings.copy(customJvmArgs = it)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            colors = minxTextFieldColors()
        )
        Text(
            text = "Background telemetry is permanently disabled in Minx Edition for lowest RAM overhead.",
            color = MinxPalette.AccentEmerald,
            fontSize = 11.sp
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MinxPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MinxPalette.TextSecondary, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = MinxPalette.AccentCyan)
        )
    }
}

@Composable
private fun EmptyPanelHint(message: String) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(message, color = MinxPalette.TextSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun minxTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = MinxPalette.TextPrimary,
    unfocusedTextColor = MinxPalette.TextPrimary,
    focusedBorderColor = MinxPalette.AccentCyan,
    unfocusedBorderColor = MinxPalette.GlassBorderSubtle,
    focusedContainerColor = Color(0x44060B18),
    unfocusedContainerColor = Color(0x44060B18)
)

private fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1024L * 1024L -> "%.1f MB".format(bytes / (1024f * 1024f))
        bytes >= 1024L -> "${bytes / 1024L} KB"
        else -> "$bytes B"
    }
}
