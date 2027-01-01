package git.artdeell.mojo.minx.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.ui.components.GlassCard
import git.artdeell.mojo.minx.ui.components.ParallaxBackground
import git.artdeell.mojo.minx.ui.panels.MinxSidePanels

@Composable
fun MinxHomeScreen() {
    var showSidePanel by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        ParallaxBackground()

        // Main Content
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Minx Edition",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = Color(0xFFBB86FC)
                )
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            GlassCard(modifier = Modifier.padding(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        onClick = { /* Launch Game */ },
                        modifier = Modifier.size(120.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF03DAC6))
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", modifier = Modifier.size(64.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Version: 1.21.1", color = Color.White.copy(alpha = 0.7f))
                }
            }
        }

        // Quick Access Strip
        Box(modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
            GlassCard {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    TextButton(onClick = { showSidePanel = "mods" }) { Text("MODS") }
                    TextButton(onClick = { showSidePanel = "shaders" }) { Text("SHADERS") }
                    TextButton(onClick = { showSidePanel = "skins" }) { Text("SKINS") }
                    TextButton(onClick = { showSidePanel = "settings" }) { Text("SETTINGS") }
                }
            }
        }

        // Side Panels Overlay
        if (showSidePanel != null) {
            MinxSidePanels(type = showSidePanel!!, onDismiss = { showSidePanel = null })
        }
    }
}