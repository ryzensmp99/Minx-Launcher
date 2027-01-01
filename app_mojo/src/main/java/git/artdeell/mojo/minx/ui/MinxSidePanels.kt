package git.artdeell.mojo.minx.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.ContentItem
import git.artdeell.mojo.minx.DeviceRamInfo
import git.artdeell.mojo.minx.MinxPerformanceEngine
import git.artdeell.mojo.minx.MinxRenderer
import git.artdeell.mojo.minx.MinxSettings
import git.artdeell.mojo.minx.ShaderPreset
import git.artdeell.mojo.minx.SidePanelType

@Composable
fun MinxSidePanelOverlay(
    activePanel: SidePanelType,
    settings: MinxSettings,
    ramInfo: DeviceRamInfo,
    mods: List<ContentItem>,
    shaders: List<ContentItem>,
    resourcePacks: List<ContentItem>,
    onDismiss: () -> Unit,
    onImportMod: () -> Unit,
    onToggleMod: (ContentItem) -> Unit,
    onDeleteMod: (ContentItem) -> Unit,
    onImportShader: () -> Unit,
    onSelectShader: (String) -> Unit,
    onSelectShaderPreset: (ShaderPreset) -> Unit,
    onDeleteShader: (ContentItem) -> Unit,
    onImportPack: () -> Unit,
    onTogglePack: (ContentItem) -> Unit,
    onMovePackUp: (Int) -> Unit,
    onMovePackDown: (Int) -> Unit,
    onDeletePack: (ContentItem) -> Unit,
    onSettingsChanged: (MinxSettings) -> Unit,
    onClearCache: () -> Unit
) {
    val visible = activePanel != SidePanelType.NONE

    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x9902050D))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it }),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            MinxGlassCard(
                strong = true,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(410.dp)
                    .safeDrawingPadding()
                    .padding(10.dp)
            ) {
                when (activePanel) {
                    SidePanelType.MODS -> ModsPanelContent(
                        mods = mods,
                        onDismiss = onDismiss,
                        onImport = onImportMod,
                        onToggle = onToggleMod,
                        onDelete = onDeleteMod
                    )
                    SidePanelType.SHADERS -> ShadersPanelContent(
                        shaders = shaders,
                        activeShader = settings.activeShader,
                        preset = settings.shaderPreset,
                        onDismiss = onDismiss,
                        onImport = onImportShader,
                        onSelectShader = onSelectShader,
                        onSelectPreset = onSelectShaderPreset,
                        onDelete = onDeleteShader
                    )
                    SidePanelType.RESOURCE_PACKS -> ResourcePacksPanelContent(
                        packs = resourcePacks,
                        onDismiss = onDismiss,
                        onImport = onImportPack,
                        onToggle = onTogglePack,
                        onMoveUp = onMovePackUp,
                        onMoveDown = onMovePackDown,
                        onDelete = onDeletePack
                    )
                    SidePanelType.SETTINGS -> SettingsPanelContent(
                        settings = settings,
                        ramInfo = ramInfo,
                        onDismiss = onDismiss,
                        onChanged = onSettingsChanged,
                        onClearCache = onClearCache
                    )
                    SidePanelType.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun PanelHeader(title: String, subtitle: String, onDismiss: () -> Unit, action: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MinxColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MinxColors.TextSecondary, fontSize = 11.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            action?.invoke()
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = MinxColors.TextSecondary)
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    HorizontalDivider(color = MinxColors.GlassBorderSubtle)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun ModsPanelContent(
    mods: List<ContentItem>,
    onDismiss: () -> Unit,
    onImport: () -> Unit,
    onToggle: (ContentItem) -> Unit,
    onDelete: (ContentItem) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(mods, search) {
        if (search.isBlank()) mods else mods.filter { it.name.contains(search, true) || it.fileName.contains(search, true) }
    }

    PanelHeader(
        title = "Mods Manager",
        subtitle = "${mods.count { it.enabled }} active / ${mods.size} installed (.jar)",
        onDismiss = onDismiss,
        action = {
            Button(
                onClick = onImport,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentCyan)
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color(0xFF04111D), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Import", color = Color(0xFF04111D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    )

    OutlinedTextField(
        value = search,
        onValueChange = { search = it },
        placeholder = { Text("Search mods...", fontSize = 12.sp) },
        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MinxColors.TextMuted) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))

    if (filtered.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Tap Import to add local .jar mods", color = MinxColors.TextMuted, fontSize = 13.sp)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.path }) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x3D1B2A4A))
                        .border(1.dp, MinxColors.GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = MinxColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(MinxPerformanceEngine.formatFileSize(item.sizeBytes), color = MinxColors.TextMuted, fontSize = 10.sp)
                    }
                    Switch(
                        checked = item.enabled,
                        onCheckedChange = { onToggle(item) },
                        colors = SwitchDefaults.colors(checkedTrackColor = MinxColors.AccentEmerald)
                    )
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Rounded.Delete, "Delete", tint = MinxColors.AccentDanger, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShadersPanelContent(
    shaders: List<ContentItem>,
    activeShader: String,
    preset: ShaderPreset,
    onDismiss: () -> Unit,
    onImport: () -> Unit,
    onSelectShader: (String) -> Unit,
    onSelectPreset: (ShaderPreset) -> Unit,
    onDelete: (ContentItem) -> Unit
) {
    PanelHeader(
        title = "Shaders Panel",
        subtitle = if (activeShader.isBlank()) "No shader active" else activeShader,
        onDismiss = onDismiss,
        action = {
            Button(
                onClick = onImport,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentViolet)
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Import", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    )

    Text("Performance Preset", color = MinxColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ShaderPreset.entries.forEach { p ->
            val selected = p == preset
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) MinxColors.AccentViolet.copy(0.32f) else Color(0x33FFFFFF))
                    .border(1.dp, if (selected) MinxColors.AccentViolet else MinxColors.GlassBorderSubtle, RoundedCornerShape(12.dp))
                    .clickable { onSelectPreset(p) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(p.label, color = MinxColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Spacer(Modifier.height(10.dp))

    if (shaders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Tap Import to add .zip shaderpacks", color = MinxColors.TextMuted, fontSize = 13.sp)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shaders, key = { it.path }) { item ->
                val selected = item.fileName == activeShader
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) MinxColors.AccentViolet.copy(0.24f) else Color(0x3D1B2A4A))
                        .border(1.dp, if (selected) MinxColors.AccentViolet else MinxColors.GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .clickable { onSelectShader(if (selected) "" else item.fileName) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = MinxColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(MinxPerformanceEngine.formatFileSize(item.sizeBytes), color = MinxColors.TextMuted, fontSize = 10.sp)
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, "Active", tint = MinxColors.AccentEmerald, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Rounded.Delete, "Delete", tint = MinxColors.AccentDanger, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ResourcePacksPanelContent(
    packs: List<ContentItem>,
    onDismiss: () -> Unit,
    onImport: () -> Unit,
    onToggle: (ContentItem) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onDelete: (ContentItem) -> Unit
) {
    PanelHeader(
        title = "Resource Packs",
        subtitle = "Top packs take highest priority",
        onDismiss = onDismiss,
        action = {
            Button(
                onClick = onImport,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentEmerald)
            ) {
                Icon(Icons.Rounded.Add, null, tint = Color(0xFF04111D), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Import", color = Color(0xFF04111D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    )

    if (packs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Tap Import to add .zip resource packs", color = MinxColors.TextMuted, fontSize = 13.sp)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(packs, key = { _, it -> it.path }) { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x3D1B2A4A))
                        .border(1.dp, if (item.enabled) MinxColors.AccentEmerald.copy(0.6f) else MinxColors.GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = MinxColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(if (item.enabled) "Active #${index + 1}" else "Disabled", color = MinxColors.TextMuted, fontSize = 10.sp)
                    }
                    if (item.enabled && index > 0) {
                        IconButton(onClick = { onMoveUp(index) }) {
                            Icon(Icons.Rounded.ArrowUpward, "Up", tint = MinxColors.TextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (item.enabled && index < packs.lastIndex) {
                        IconButton(onClick = { onMoveDown(index) }) {
                            Icon(Icons.Rounded.ArrowDownward, "Down", tint = MinxColors.TextPrimary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Switch(
                        checked = item.enabled,
                        onCheckedChange = { onToggle(item) },
                        colors = SwitchDefaults.colors(checkedTrackColor = MinxColors.AccentEmerald)
                    )
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Rounded.Delete, "Delete", tint = MinxColors.AccentDanger, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPanelContent(
    settings: MinxSettings,
    ramInfo: DeviceRamInfo,
    onDismiss: () -> Unit,
    onChanged: (MinxSettings) -> Unit,
    onClearCache: () -> Unit
) {
    PanelHeader(
        title = "Minx Settings",
        subtitle = if (ramInfo.isLowEndDevice) "Budget device tuning enabled" else "High-performance tuning enabled",
        onDismiss = onDismiss
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Turbo FPS toggle
        SettingToggleRow(
            title = "Turbo FPS Mode",
            subtitle = "Low particles, fast render & thread boost",
            checked = settings.turboFpsEnabled,
            accent = MinxColors.AccentEmerald,
            onCheckedChange = { enabled ->
                onChanged(
                    settings.copy(
                        turboFpsEnabled = enabled,
                        resolutionScale = if (enabled) settings.resolutionScale.coerceAtMost(80) else settings.resolutionScale
                    )
                )
            }
        )

        // Parallax toggle
        SettingToggleRow(
            title = "Parallax Background",
            subtitle = "Disable for static dark mode & max battery",
            checked = settings.parallaxEnabled,
            accent = MinxColors.AccentCyan,
            onCheckedChange = { onChanged(settings.copy(parallaxEnabled = it)) }
        )

        // Auto fallback renderer
        SettingToggleRow(
            title = "Renderer Auto-Fallback",
            subtitle = "Prevents crashes on older GLES GPUs",
            checked = settings.autoFallbackRenderer,
            accent = MinxColors.AccentViolet,
            onCheckedChange = { onChanged(settings.copy(autoFallbackRenderer = it)) }
        )

        // Renderer selector
        Text("Renderer", color = MinxColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            MinxRenderer.entries.forEach { renderer ->
                val selected = settings.renderer == renderer
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) MinxColors.AccentViolet.copy(0.32f) else Color(0x33FFFFFF))
                        .border(1.dp, if (selected) MinxColors.AccentViolet else MinxColors.GlassBorderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onChanged(settings.copy(renderer = renderer)) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(renderer.shortLabel, color = MinxColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Resolution scale slider (70%-100%)
        Text(
            "Resolution Scale: ${settings.resolutionScale}%",
            color = MinxColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = settings.resolutionScale.toFloat(),
            onValueChange = { onChanged(settings.copy(resolutionScale = it.toInt())) },
            valueRange = 70f..100f,
            steps = 5,
            colors = SliderDefaults.colors(thumbColor = MinxColors.AccentCyan, activeTrackColor = MinxColors.AccentCyan)
        )

        // RAM allocation slider
        Text(
            "Memory Allocation: ${MinxPerformanceEngine.formatMb(settings.ramMb)} (safe cap ${MinxPerformanceEngine.formatMb(ramInfo.safeMaxMb)})",
            color = MinxColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = settings.ramMb.toFloat().coerceIn(512f, ramInfo.safeMaxMb.toFloat()),
            onValueChange = { onChanged(settings.copy(ramMb = ((it.toInt() / 128) * 128).coerceAtLeast(512))) },
            valueRange = 512f..ramInfo.safeMaxMb.toFloat().coerceAtLeast(1024f),
            colors = SliderDefaults.colors(thumbColor = MinxColors.AccentEmerald, activeTrackColor = MinxColors.AccentEmerald)
        )

        // Custom JVM args editor
        Text("Custom JVM Args (appended after G1GC flags)", color = MinxColors.TextSecondary, fontSize = 11.sp)
        OutlinedTextField(
            value = settings.customJvmArgs,
            onValueChange = { onChanged(settings.copy(customJvmArgs = it)) },
            placeholder = { Text(MinxPerformanceEngine.DEFAULT_G1GC_FLAGS.take(44) + "...", fontSize = 10.sp) },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
        )

        Button(
            onClick = onClearCache,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3D38BDF8)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Trim Launcher RAM Cache", color = MinxColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x381B2A4A))
            .border(1.dp, MinxColors.GlassBorderSubtle, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MinxColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MinxColors.TextMuted, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = accent)
        )
    }
}
