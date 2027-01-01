package git.artdeell.mojo.minx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.data.ControlButtonItem
import git.artdeell.mojo.minx.data.ControlLayout
import git.artdeell.mojo.minx.data.GamepadMapping
import git.artdeell.mojo.minx.managers.MinxControlsManager
import git.artdeell.mojo.minx.ui.theme.MinxGlassCard
import git.artdeell.mojo.minx.ui.theme.MinxPalette
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun MinxControlsEditorScreen(
    layouts: List<ControlLayout>,
    activeLayout: ControlLayout,
    gamepadMappings: List<GamepadMapping>,
    onBack: () -> Unit,
    onSelectLayout: (ControlLayout) -> Unit,
    onSaveLayout: (ControlLayout) -> Unit,
    onImportJson: () -> Unit,
    onExportJson: (ControlLayout) -> Unit,
    onUpdateGamepadMappings: (List<GamepadMapping>) -> Unit
) {
    var editingLayout by remember(activeLayout.id) { mutableStateOf(activeLayout) }
    var selectedButtonId by remember(activeLayout.id) { mutableStateOf(activeLayout.buttons.firstOrNull()?.id) }
    var showGamepadTab by remember { mutableStateOf(false) }
    val connectedPads = remember { MinxControlsManager.listConnectedGamepads() }

    val selectedButton = editingLayout.buttons.firstOrNull { it.id == selectedButtonId }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Top toolbar
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MinxPalette.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Custom Controls", color = MinxPalette.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(editingLayout.name, color = MinxPalette.AccentCyan, fontSize = 11.sp)
            }
            IconButton(onClick = onImportJson) {
                Icon(Icons.Rounded.Upload, contentDescription = "Import JSON", tint = MinxPalette.AccentCyan)
            }
            IconButton(onClick = { onExportJson(editingLayout) }) {
                Icon(Icons.Rounded.Download, contentDescription = "Export JSON", tint = MinxPalette.AccentViolet)
            }
            Button(
                onClick = { onSaveLayout(editingLayout) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MinxPalette.AccentCyan)
            ) {
                Icon(Icons.Rounded.Save, null, tint = Color(0xFF041018), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save", color = Color(0xFF041018), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))
        // Mode tabs & layout presets
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(
                selected = !showGamepadTab,
                onClick = { showGamepadTab = false },
                leadingIcon = { Icon(Icons.Rounded.TouchApp, null, modifier = Modifier.size(16.dp)) },
                label = { Text("Touch Editor") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MinxPalette.AccentCyan.copy(alpha = 0.25f))
            )
            FilterChip(
                selected = showGamepadTab,
                onClick = { showGamepadTab = true },
                leadingIcon = { Icon(Icons.Rounded.SportsEsports, null, modifier = Modifier.size(16.dp)) },
                label = { Text("Gamepad (${connectedPads.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MinxPalette.AccentViolet.copy(alpha = 0.30f))
            )
        }

        Spacer(Modifier.height(6.dp))

        if (showGamepadTab) {
            GamepadMappingSection(
                connectedPads = connectedPads,
                mappings = gamepadMappings,
                onUpdate = onUpdateGamepadMappings
            )
        } else {
            // Layout preset pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(layouts, key = { it.id }) { layout ->
                    FilterChip(
                        selected = layout.id == editingLayout.id,
                        onClick = { onSelectLayout(layout) },
                        label = { Text(layout.name, fontSize = 12.sp) }
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            val newId = "btn_${UUID.randomUUID().toString().take(6)}"
                            val newBtn = ControlButtonItem(newId, "NEW", "KEY_F", 0.50f, 0.50f, 52f, 0.75f)
                            editingLayout = editingLayout.copy(buttons = editingLayout.buttons + newBtn)
                            selectedButtonId = newId
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Text("Add Button", fontSize = 11.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Interactive drag-and-drop canvas
            MinxGlassCard(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = Color(0x66060C18),
                borderColor = MinxPalette.GlassBorder
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val density = LocalDensity.current
                    val canvasW = with(density) { maxWidth.toPx() }
                    val canvasH = with(density) { maxHeight.toPx() }

                    Text(
                        text = "Drag buttons to reposition • Tap to edit size & opacity",
                        color = MinxPalette.TextSecondary.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
                    )

                    editingLayout.buttons.forEach { btn ->
                        val isSelected = btn.id == selectedButtonId
                        val btnSizePx = with(density) { btn.sizeDp.dp.toPx() }
                        val offsetX = (btn.xPercent * canvasW - btnSizePx / 2f).roundToInt()
                        val offsetY = (btn.yPercent * canvasH - btnSizePx / 2f).roundToInt()
                        val shape = if (btn.isCircle) CircleShape else RoundedCornerShape(12.dp)

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(offsetX, offsetY) }
                                .size(btn.sizeDp.dp)
                                .clip(shape)
                                .background(MinxPalette.AccentCyan.copy(alpha = btn.opacity * 0.35f))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MinxPalette.AccentCyan else MinxPalette.TextPrimary.copy(alpha = 0.55f),
                                    shape = shape
                                )
                                .clickable { selectedButtonId = btn.id }
                                .pointerInput(btn.id, canvasW, canvasH) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        selectedButtonId = btn.id
                                        editingLayout = editingLayout.copy(
                                            buttons = editingLayout.buttons.map { item ->
                                                if (item.id == btn.id) {
                                                    item.copy(
                                                        xPercent = ((item.xPercent * canvasW + dragAmount.x) / canvasW).coerceIn(0.05f, 0.95f),
                                                        yPercent = ((item.yPercent * canvasH + dragAmount.y) / canvasH).coerceIn(0.08f, 0.92f)
                                                    )
                                                } else item
                                            }
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                btn.label,
                                color = MinxPalette.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Inspector bar for selected button
            selectedButton?.let { btn ->
                MinxGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    borderColor = MinxPalette.AccentCyan.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Selected: ${btn.label} (${btn.keycode})",
                                color = MinxPalette.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    editingLayout = editingLayout.copy(
                                        buttons = editingLayout.buttons.filterNot { it.id == btn.id }
                                    )
                                    selectedButtonId = editingLayout.buttons.firstOrNull()?.id
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, null, tint = MinxPalette.Danger)
                            }
                        }
                        Text("Size: ${btn.sizeDp.roundToInt()} dp", color = MinxPalette.TextSecondary, fontSize = 11.sp)
                        Slider(
                            value = btn.sizeDp,
                            onValueChange = { size ->
                                editingLayout = editingLayout.copy(
                                    buttons = editingLayout.buttons.map { if (it.id == btn.id) it.copy(sizeDp = size) else it }
                                )
                            },
                            valueRange = 36f..86f,
                            colors = SliderDefaults.colors(thumbColor = MinxPalette.AccentCyan, activeTrackColor = MinxPalette.AccentCyan)
                        )
                        Text("Opacity: ${(btn.opacity * 100).roundToInt()}%", color = MinxPalette.TextSecondary, fontSize = 11.sp)
                        Slider(
                            value = btn.opacity,
                            onValueChange = { alpha ->
                                editingLayout = editingLayout.copy(
                                    buttons = editingLayout.buttons.map { if (it.id == btn.id) it.copy(opacity = alpha) else it }
                                )
                            },
                            valueRange = 0.25f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = MinxPalette.AccentViolet, activeTrackColor = MinxPalette.AccentViolet)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GamepadMappingSection(
    connectedPads: List<String>,
    mappings: List<GamepadMapping>,
    onUpdate: (List<GamepadMapping>) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MinxGlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Connected Bluetooth / OTG Gamepads", color = MinxPalette.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                if (connectedPads.isEmpty()) {
                    Text(
                        "No physical controller detected. Connect a Bluetooth or USB OTG gamepad and reopen this tab.",
                        color = MinxPalette.TextSecondary,
                        fontSize = 12.sp
                    )
                } else {
                    connectedPads.forEach { name ->
                        Text("• $name", color = MinxPalette.AccentEmerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(mappings, key = { it.action }) { mapping ->
                MinxGlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(mapping.action, color = MinxPalette.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text(
                            mapping.androidKeyName,
                            color = MinxPalette.AccentCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            mapping.mcKeycode,
                            color = MinxPalette.AccentViolet,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
