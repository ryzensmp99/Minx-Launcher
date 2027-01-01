package git.artdeell.mojo.minx.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.AccountType
import git.artdeell.mojo.minx.DeviceRamInfo
import git.artdeell.mojo.minx.MinxAccount
import git.artdeell.mojo.minx.MinxBranding
import git.artdeell.mojo.minx.MinxPerformanceEngine
import git.artdeell.mojo.minx.MinxSettings
import git.artdeell.mojo.minx.MinxSkinCatalog
import git.artdeell.mojo.minx.MinxSkinRenderer
import git.artdeell.mojo.minx.SidePanelType

@Composable
fun MinxHomeScreen(
    account: MinxAccount,
    settings: MinxSettings,
    ramInfo: DeviceRamInfo,
    activePanel: SidePanelType,
    statusMessage: String?,
    onVersionSelected: (String) -> Unit,
    onAccountUpdated: (MinxAccount) -> Unit,
    onOpenPanel: (SidePanelType) -> Unit,
    onOpenSkinStudio: () -> Unit,
    onOpenControlsEditor: () -> Unit,
    onPlayClicked: () -> Unit
) {
    var versionMenuOpen by remember { mutableStateOf(false) }
    var accountDialogOpen by remember { mutableStateOf(false) }

    val skinBitmap = remember(settings.activeSkinId, settings.customSkinPath) {
        if (settings.customSkinPath.isNotBlank()) {
            MinxSkinRenderer.getCustomSkinPreview(settings.customSkinPath)
                ?: MinxSkinRenderer.getPresetPreview(MinxSkinCatalog.findById(settings.activeSkinId))
        } else {
            MinxSkinRenderer.getPresetPreview(MinxSkinCatalog.findById(settings.activeSkinId))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Branding + Status Strip + Account Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = MinxBranding.APP_NAME,
                        color = MinxColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    MinxEditionBadge()
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MinxStatusPill(
                        icon = Icons.Rounded.Memory,
                        label = "${MinxPerformanceEngine.formatMb(settings.ramMb)} / ${MinxPerformanceEngine.formatMb(ramInfo.totalMb)}",
                        accent = MinxColors.AccentCyan
                    )
                    MinxStatusPill(
                        icon = Icons.Rounded.Bolt,
                        label = if (settings.turboFpsEnabled) "TURBO 60+" else "BALANCED",
                        accent = if (settings.turboFpsEnabled) MinxColors.AccentEmerald else MinxColors.AccentAmber
                    )
                    MinxStatusPill(
                        icon = Icons.Rounded.Speed,
                        label = settings.renderer.shortLabel,
                        accent = MinxColors.AccentViolet
                    )

                    MinxGlassCard(
                        cornerRadius = 50.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        onClick = { accountDialogOpen = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Account",
                                tint = MinxColors.AccentCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = account.username,
                                color = MinxColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Center hero: Skin Preview + Version Pill + Play Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Mini live skin card
                MinxGlassCard(
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenSkinStudio
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            bitmap = skinBitmap.asImageBitmap(),
                            contentDescription = "Active Skin",
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(width = 76.dp, height = 148.dp)
                        )
                        Text(
                            text = "Skin Studio",
                            color = MinxColors.AccentCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Center Play Cluster
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "READY FOR ${if (settings.turboFpsEnabled) "60+ FPS" else "GAMEPLAY"}",
                        color = MinxColors.TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )

                    // Glowing Play Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(MinxColors.AccentCyan, Color(0xFF6366F1), MinxColors.AccentViolet)
                                )
                            )
                            .border(1.5.dp, Color(0xCCFFFFFF), RoundedCornerShape(30.dp))
                            .clickable(onClick = onPlayClicked)
                            .padding(horizontal = 52.dp, vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = "PLAY",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp
                            )
                        }
                    }

                    // Version selector pill
                    Box {
                        MinxGlassCard(
                            cornerRadius = 50.dp,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 9.dp),
                            onClick = { versionMenuOpen = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Minecraft ${settings.selectedVersion}",
                                    color = MinxColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Select version",
                                    tint = MinxColors.AccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = versionMenuOpen,
                            onDismissRequest = { versionMenuOpen = false },
                            containerColor = Color(0xFF0E162B)
                        ) {
                            MinxBranding.SUPPORTED_VERSIONS.forEach { ver ->
                                DropdownMenuItem(
                                    text = { Text(ver, color = MinxColors.TextPrimary) },
                                    onClick = {
                                        onVersionSelected(ver)
                                        versionMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    if (!statusMessage.isNullOrBlank()) {
                        Text(
                            text = statusMessage,
                            color = MinxColors.AccentEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.width(96.dp))
            }

            // Bottom Quick-Access Dock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinxGlassCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MinxQuickTileButton(
                            icon = Icons.Rounded.Extension,
                            label = "Mods",
                            active = activePanel == SidePanelType.MODS,
                            accent = MinxColors.AccentCyan,
                            onClick = { onOpenPanel(SidePanelType.MODS) }
                        )
                        MinxQuickTileButton(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "Shaders",
                            active = activePanel == SidePanelType.SHADERS,
                            accent = MinxColors.AccentViolet,
                            onClick = { onOpenPanel(SidePanelType.SHADERS) }
                        )
                        MinxQuickTileButton(
                            icon = Icons.Rounded.Layers,
                            label = "Packs",
                            active = activePanel == SidePanelType.RESOURCE_PACKS,
                            accent = MinxColors.AccentEmerald,
                            onClick = { onOpenPanel(SidePanelType.RESOURCE_PACKS) }
                        )
                        MinxQuickTileButton(
                            icon = Icons.Rounded.Face,
                            label = "Skins",
                            accent = Color(0xFFF472B6),
                            onClick = onOpenSkinStudio
                        )
                        MinxQuickTileButton(
                            icon = Icons.Rounded.Gamepad,
                            label = "Controls",
                            accent = MinxColors.AccentAmber,
                            onClick = onOpenControlsEditor
                        )
                        MinxQuickTileButton(
                            icon = Icons.Rounded.Settings,
                            label = "Settings",
                            active = activePanel == SidePanelType.SETTINGS,
                            accent = MinxColors.AccentCyan,
                            onClick = { onOpenPanel(SidePanelType.SETTINGS) }
                        )
                    }
                }
            }
        }
    }

    if (accountDialogOpen) {
        var nameInput by remember { mutableStateOf(account.username) }
        var selectedType by remember { mutableStateOf(account.type) }
        var elyEndpoint by remember { mutableStateOf(account.elyByServerUrl) }

        AlertDialog(
            onDismissRequest = { accountDialogOpen = false },
            containerColor = Color(0xFF0E162B),
            title = { Text("Minx Account", color = MinxColors.TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(16) },
                        label = { Text("Username") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccountType.entries.forEach { type ->
                            val selected = type == selectedType
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MinxColors.AccentCyan.copy(0.28f) else Color(0x33FFFFFF))
                                    .border(
                                        1.dp,
                                        if (selected) MinxColors.AccentCyan else MinxColors.GlassBorderSubtle,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedType = type }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = type.label,
                                    color = MinxColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    if (selectedType == AccountType.ELY_BY) {
                        OutlinedTextField(
                            value = elyEndpoint,
                            onValueChange = { elyEndpoint = it },
                            label = { Text("Ely.by Auth Server") },
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = MinxAccount.offline(nameInput).copy(
                            type = selectedType,
                            elyByServerUrl = elyEndpoint.ifBlank { "https://authserver.ely.by" }
                        )
                        onAccountUpdated(updated)
                        accountDialogOpen = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentCyan)
                ) {
                    Text("Save", color = Color(0xFF04111D), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { accountDialogOpen = false }) {
                    Text("Cancel", color = MinxColors.TextSecondary)
                }
            }
        )
    }
}
