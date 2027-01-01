package git.artdeell.mojo.minx

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object MinxBranding {
    const val APP_NAME = "Minx-Launcher"
    const val EDITION_NAME = "Minx Edition"
    const val WATERMARK_TEXT = "Minx-Launcher • Minx Edition"
    const val VERSION_TAG = "1.0.0-minx"
    const val DEFAULT_G1GC_FLAGS =
        "-XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:G1NewSizePercent=20 " +
            "-XX:G1ReservePercent=20 -XX:MaxGCPauseMillis=50 -XX:G1HeapRegionSize=32M"
    const val DEFAULT_ELY_BY_AUTH_SERVER = "https://authserver.ely.by"
    const val DEFAULT_ELY_BY_SKIN_BASE = "http://skinsystem.ely.by/skins/"
    const val PREFS_NAME = "minx_edition_prefs"
    const val ACTION_LAUNCH_GAME = "git.artdeell.mojo.minx.ACTION_LAUNCH_GAME"
}

@Composable
fun MinxWatermarkOverlay(
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0x99060B18),
                        Color(0x99161233)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xAA38E8FF), Color(0xAA8B5CF6))
                ),
                shape = shape
            )
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 6.dp else 8.dp)
                .clip(CircleShape)
                .background(Color(0xFF38E8FF))
        )
        Text(
            text = if (compact) MinxBranding.EDITION_NAME else MinxBranding.WATERMARK_TEXT,
            color = Color(0xFFF4F7FF),
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
    }
}
