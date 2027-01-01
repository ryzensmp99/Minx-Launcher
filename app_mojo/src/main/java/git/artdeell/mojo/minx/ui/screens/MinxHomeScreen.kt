package git.artdeell.mojo.minx.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.MinxBranding
import git.artdeell.mojo.minx.MinxWatermarkOverlay
import git.artdeell.mojo.minx.data.AccountType
import git.artdeell.mojo.minx.data.DeviceMemoryInfo
import git.artdeell.mojo.minx.data.MinxAccount
import git.artdeell.mojo.minx.data.MinxSettings
import git.artdeell.mojo.minx.data.RendererType
import git.artdeell.mojo.minx.data.SidePanelType
import git.artdeell.mojo.minx.ui.theme.MinxGlassCard
import git.artdeell.mojo.minx.ui.theme.MinxGlassPill
import git.artdeell.mojo.minx.ui.theme.MinxPalette
import kotlin.math.roundToInt

private val AVAILABLE_VERSIONS = listOf(
    "1.21.5",
    "1.21.4",
    "1.21.1",
    "1.20.6",
    "1.20.4",
    "1.20.1",
    "1.19.4",
    "1.18.2",
    "1.16.5",
    "1.12.2",
    "1.8.9"
)

@Composable
fun MinxHomeScreen(
    settings: MinxSettings,
    activeAccount: MinxAccount,
    memoryInfo: DeviceMemoryInfo,
    effectiveRenderer: RendererType,
    effectiveRamMb: Int,
    onVersionSelected: (String) -> Unit,
    onAccountUpdated: (MinxAccount) -> Unit,
    onOpenPanel: (SidePanelType) -> Unit,
    onOpenSkinStudio: () -> Unit,
    onOpenControlsEditor: () -> Unit,
    onLaunchClick: () -> Unit
) {
    var showVersionMenu by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar: Minx Edition branding + Account badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = MinxBranding.APP_NAME,
                    color = MinxPalette.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                MinxWatermarkOverlay(compact = true)
            }

            MinxGlassPill(
                borderColor = MinxPalette.AccentCyan.copy(alpha = 0.55f),
                onClick = { showAccountDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MinxPalette.AccentViolet.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Person, null, tint = MinxPalette.AccentCyan, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(activeAccount.username, color = MinxPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(activeAccount.type.label, color = MinxPalette.AccentCyan, fontSize = 10.sp)
                    }
                }
            }
        }

        // Center play hero + version selector pill
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Version selector pill
            Box {
                MinxGlassPill(
                    borderColor = MinxPalette.GlassBorder,
                    onClick = { showVersionMenu = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Minecraft", color = MinxPalette.TextSecondary, fontSize = 13.sp)
                        Text(settings.selectedVersion, color = MinxPalette.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                DropdownMenu(
                    expanded = showVersionMenu,
                    onDismissRequest = { showVersionMenu = false },
                    modifier = Modifier.background(Color(0xFF101A33))
                ) {
                    AVAILABLE_VERSIONS.forEach { ver ->
                        DropdownMenuItem(
                            text = { Text("Minecraft $ver", color = MinxPalette.TextPrimary) },
                            onClick = {
                                onVersionSelected(ver)
                                showVersionMenu = false
                            }
                        )
                    }
                }
            }

            // Glowing center Play button
            Box(
                modifier = Modifier
                    .size(width = 236.dp, height = 74.dp)
                    .clip(RoundedCornerShape(37.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(MinxPalette.AccentCyan, MinxPalette.AccentViolet)
                        )
                    )
                    .border(
                        BorderStroke(2.dp, Color.White.copy(alpha = 0.55f)),
                        RoundedCornerShape(37.dp)
                    )
                    .clickable(onClick = onLaunchClick),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = Color(0xFF041018),
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "PLAY",
                        color = Color(0xFF041018),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Status strip (RAM, FPS profile, Renderer, Scale)
            MinxGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                borderColor = MinxPalette.GlassBorderSubtle
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusMetric(
                        icon = Icons.Rounded.Memory,
                        label = "RAM",
                        value = "${effectiveRamMb}MB",
                        accent = MinxPalette.AccentCyan
                    )
                    StatusMetric(
                        icon = Icons.Rounded.Bolt,
                        label = "FPS",
                        value = if (settings.turboFpsMode) "60+ TURBO" else settings.fpsProfile.badge,
                        accent = if (settings.turboFpsMode) MinxPalette.AccentAmber else MinxPalette.AccentEmerald
                    )
                    StatusMetric(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "RENDER",
                        value = effectiveRenderer.shortLabel,
                        accent = MinxPalette.AccentViolet
                    )
                    StatusMetric(
                        icon = Icons.Rounded.Settings,
                        label = "SCALE",
                        value = "${(settings.resolutionScale * 100f).roundToInt()}%",
                        accent = MinxPalette.TextPrimary
                    )
                }
            }
        }

        // Bottom quick-access glass dock
        MinxGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            borderColor = MinxPalette.GlassBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockItem("Mods", Icons.Rounded.Extension, MinxPalette.AccentCyan) { onOpenPanel(SidePanelType.MODS) }
                DockItem("Shaders", Icons.Rounded.AutoAwesome, MinxPalette.AccentViolet) { onOpenPanel(SidePanelType.SHADERS) }
                DockItem("Packs", Icons.Rounded.Layers, MinxPalette.AccentEmerald) { onOpenPanel(SidePanelType.RESOURCE_PACKS) }
                DockItem("Skins", Icons.Rounded.Palette, MinxPalette.AccentAmber) { onOpenSkinStudio() }
                DockItem("Controls", Icons.Rounded.SportsEsports, Color(0xFF38BDF8)) { onOpenControlsEditor() }
                DockItem("Settings", Icons.Rounded.Settings, MinxPalette.TextSecondary) { onOpenPanel(SidePanelType.SETTINGS) }
            }
        }
    }

    if (showAccountDialog) {
        AccountDialog(
            current = activeAccount,
            onDismiss = { showAccountDialog = false },
            onSave = {
                onAccountUpdated(it)
                showAccountDialog = false
            }
        )
    }
}

@Composable
private fun StatusMetric(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(13.dp))
            Text(label, color = MinxPalette.TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
        Text(value, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DockItem(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        }
        Text(label, color = MinxPalette.TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AccountDialog(
    current: MinxAccount,
    onDismiss: () -> Unit,
    onSave: (MinxAccount) -> Unit
) {
    var username by remember { mutableStateOf(current.username) }
    var type by remember { mutableStateOf(current.type) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0E172E),
        title = { Text("Account • Minx Edition", color = MinxPalette.TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' }.take(16) },
                    label = { Text("Player Username") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountType.entries.forEach { accType ->
                        FilterChip(
                            selected = type == accType,
                            onClick = { type = accType },
                            label = { Text(accType.label, fontSize = 11.sp) }
                        )
                    }
                }
                Text(
                    text = when (type) {
                        AccountType.OFFLINE -> "Offline mode works without Microsoft sign-in and uses your Skin Studio skin."
                        AccountType.ELY_BY -> "Configured for Ely.by skin system (${MinxBranding.DEFAULT_ELY_BY_SKIN_BASE})."
                        AccountType.MICROSOFT -> "Launch triggers the core launcher's Microsoft OAuth sign-in flow."
                    },
                    color = MinxPalette.TextSecondary,
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = username.trim().ifEmpty { "MinxPlayer" }
                    onSave(
                        current.copy(
                            username = cleanName,
                            uuid = MinxAccount.offlineUuidFor(cleanName),
                            type = type
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MinxPalette.AccentCyan)
            ) {
                Text("Save", color = Color(0xFF041018), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MinxPalette.TextSecondary)
            }
        }
    )
}
