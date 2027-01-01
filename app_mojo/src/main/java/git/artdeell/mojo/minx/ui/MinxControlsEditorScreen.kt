package git.artdeell.mojo.minx.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.MinxControlLayout
import git.artdeell.mojo.minx.MinxGamepadBinding
import git.artdeell.mojo.minx.MinxTouchButton
import kotlin.math.roundToInt

@Composable
fun MinxControlsEditorScreen(
    layouts: List<MinxControlLayout>,
    activeLayoutId: String,
    gamepadBindings: List<MinxGamepadBinding>,
    connectedGamepads: List<String>,
    lastGamepadKeyLabel: String,
    onSelectLayout: (String) -> Unit,
    onUpdateLayout: (MinxControlLayout) -> Unit,
    onImportJson: () -> Unit,
    onExportJson: (MinxControlLayout) -> Unit,
    onBack: () -> Unit
) {
    val currentLayout = layouts.firstOrNull { it.id == activeLayoutId } ?: layouts.first()
    var selectedButtonId by remember(currentLayout.id) { mutableStateOf(currentLayout.buttons.firstOrNull()?.id) }
    var showGamepadTab by remember { mutableStateOf(false) }
    val selectedButton = currentLayout.buttons.firstOrNull { it.id == selectedButtonId }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left: Interactive Touch Canvas
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xA6081020))
                .border(1.dp, MinxColors.GlassBorder, RoundedCornerShape(22.dp))
        ) {
            val density = LocalDensity.current
            val canvasW = with(density) { maxWidth.toPx() }
            val canvasH = with(density) { maxHeight.toPx() }

            Text(
                text = "Drag buttons to reposition • ${currentLayout.name} Layout",
                color = MinxColors.TextSecondary,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )

            currentLayout.buttons.forEach { btn ->
                val isSelected = btn.id == selectedButtonId
                val bwPx = with(density) { btn.widthDp.dp.toPx() }
                val bhPx = with(density) { btn.heightDp.dp.toPx() }
                val offsetX = (btn.xPercent * canvasW - bwPx / 2f).roundToInt()
                val offsetY = (btn.yPercent * canvasH - bhPx / 2f).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .size(width = btn.widthDp.dp, height = btn.heightDp.dp)
                        .alpha(btn.opacity)
                        .clip(RoundedCornerShape(if (btn.isCircle) 50 else 22))
                        .background(if (isSelected) MinxColors.AccentCyan.copy(0.45f) else Color(0x661E293B))
                        .border(if (isSelected) 2.dp else 1.dp, if (isSelected) MinxColors.AccentCyan else Color.White, RoundedCornerShape(if (btn.isCircle) 50 else 22))
                        .clickable { selectedButtonId = btn.id }
                        .pointerInput(currentLayout.id, btn.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                selectedButtonId = btn.id
                                val nx = (btn.xPercent + dragAmount.x / canvasW).coerceIn(0.05f, 0.95f)
                                val ny = (btn.yPercent + dragAmount.y / canvasH).coerceIn(0.08f, 0.92f)
                                val updatedButtons = currentLayout.buttons.map { existing ->
                                    if (existing.id == btn.id) existing.copy(xPercent = nx, yPercent = ny) else existing
                                }
                                onUpdateLayout(currentLayout.copy(buttons = updatedButtons))
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = btn.label,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Right: Inspector + JSON Import/Export + Gamepad
        MinxGlassCard(
            strong = true,
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier
                .width(260.dp)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Controls", color = MinxColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, "Back", tint = MinxColors.TextSecondary)
                }
            }

            // Touch / Gamepad toggle
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!showGamepadTab) MinxColors.AccentCyan.copy(0.28f) else Color(0x28FFFFFF))
                        .clickable { showGamepadTab = false }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Touch", color = MinxColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (showGamepadTab) MinxColors.AccentViolet.copy(0.28f) else Color(0x28FFFFFF))
                        .clickable { showGamepadTab = true }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Gamepad", color = MinxColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!showGamepadTab) {
                    // Layout presets
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        layouts.forEach { layout ->
                            val active = layout.id == currentLayout.id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) MinxColors.AccentEmerald.copy(0.32f) else Color(0x28FFFFFF))
                                    .border(1.dp, if (active) MinxColors.AccentEmerald else MinxColors.GlassBorderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { onSelectLayout(layout.id) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(layout.name.take(8), color = MinxColors.TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }

                    if (selectedButton != null) {
                        OutlinedTextField(
                            value = selectedButton.label,
                            onValueChange = { txt ->
                                val updated = currentLayout.buttons.map {
                                    if (it.id == selectedButton.id) it.copy(label = txt.take(5)) else it
                                }
                                onUpdateLayout(currentLayout.copy(buttons = updated))
                            },
                            label = { Text("Label", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = selectedButton.keyCode,
                            onValueChange = { txt ->
                                val updated = currentLayout.buttons.map {
                                    if (it.id == selectedButton.id) it.copy(keyCode = txt.uppercase()) else it
                                }
                                onUpdateLayout(currentLayout.copy(buttons = updated))
                            },
                            label = { Text("Keycode", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Size: ${selectedButton.widthDp.toInt()}dp", color = MinxColors.TextSecondary, fontSize = 10.sp)
                        Slider(
                            value = selectedButton.widthDp,
                            onValueChange = { s ->
                                val updated = currentLayout.buttons.map {
                                    if (it.id == selectedButton.id) it.copy(widthDp = s, heightDp = s) else it
                                }
                                onUpdateLayout(currentLayout.copy(buttons = updated))
                            },
                            valueRange = 36f..92f
                        )
                        Text("Opacity: ${(selectedButton.opacity * 100).toInt()}%", color = MinxColors.TextSecondary, fontSize = 10.sp)
                        Slider(
                            value = selectedButton.opacity,
                            onValueChange = { o ->
                                val updated = currentLayout.buttons.map {
                                    if (it.id == selectedButton.id) it.copy(opacity = o) else it
                                }
                                onUpdateLayout(currentLayout.copy(buttons = updated))
                            },
                            valueRange = 0.25f..1f
                        )
                        Button(
                            onClick = {
                                val remaining = currentLayout.buttons.filterNot { it.id == selectedButton.id }
                                onUpdateLayout(currentLayout.copy(buttons = remaining))
                                selectedButtonId = remaining.firstOrNull()?.id
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentDanger.copy(0.75f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Delete, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Remove", fontSize = 11.sp)
                        }
                    }

                    Button(
                        onClick = {
                            val newBtn = MinxTouchButton(label = "NEW", keyCode = "SPACE", xPercent = 0.5f, yPercent = 0.5f)
                            onUpdateLayout(currentLayout.copy(buttons = currentLayout.buttons + newBtn))
                            selectedButtonId = newBtn.id
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentCyan.copy(0.32f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Button", fontSize = 11.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onImportJson,
                            contentPadding = PaddingValues(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3D38BDF8)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Upload, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Import", fontSize = 10.sp)
                        }
                        Button(
                            onClick = { onExportJson(currentLayout) },
                            contentPadding = PaddingValues(6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3DA855F7)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export", fontSize = 10.sp)
                        }
                    }
                } else {
                    // Bluetooth / OTG Gamepad panel
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.VideogameAsset, null, tint = MinxColors.AccentViolet, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (connectedGamepads.isEmpty()) "No gamepad detected" else connectedGamepads.joinToString(),
                            color = MinxColors.TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (lastGamepadKeyLabel.isNotBlank()) {
                        Text("Last input: $lastGamepadKeyLabel", color = MinxColors.AccentEmerald, fontSize = 10.sp)
                    }
                    gamepadBindings.forEach { binding ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x331B2A4A))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(binding.gamepadButton, color = MinxColors.TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Text("${binding.actionLabel} → ${binding.minecraftKey}", color = MinxColors.AccentCyan, fontSize = 10.sp)
                        }
                    }
                }
            }

            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Save, null, tint = Color(0xFF04111D), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Done", color = Color(0xFF04111D), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
