package git.artdeell.mojo.minx.ui.panels

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import git.artdeell.mojo.minx.ui.components.GlassCard

@Composable
fun MinxSidePanels(type: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onDismiss() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.4f)
                .align(Alignment.CenterEnd)
                .background(Color(0xFF121212))
                .clickable(enabled = false) {} // Prevent click through
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(type.uppercase(), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp), color = Color.White.copy(alpha = 0.1f))

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    when (type) {
                        "settings" -> item { SettingsContent() }
                        "mods" -> item { Text("Mod Manager Coming Soon", color = Color.Gray) }
                        "shaders" -> item { Text("Shader Manager Coming Soon", color = Color.Gray) }
                        "skins" -> item { Text("Skin Studio Coming Soon", color = Color.Gray) }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsContent() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Performance", style = MaterialTheme.typography.labelLarge, color = Color(0xFFBB86FC))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Turbo FPS Mode", modifier = Modifier.weight(1f), color = Color.White)
            Switch(checked = true, onCheckedChange = {})
        }

        Text("Renderer", color = Color.White.copy(alpha = 0.6f))
        GlassCard {
            Text("GL4ES (Recommended)", color = Color.White)
        }

        Text("RAM Allocation", color = Color.White.copy(alpha = 0.6f))
        Slider(value = 0.5f, onValueChange = {})
        Text("1536 MB", color = Color.White, modifier = Modifier.align(Alignment.End))
    }
}