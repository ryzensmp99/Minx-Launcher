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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.MinxSkinCatalog
import git.artdeell.mojo.minx.MinxSkinPreset
import git.artdeell.mojo.minx.MinxSkinRenderer
import git.artdeell.mojo.minx.SkinCategory

@Composable
fun MinxSkinStudioScreen(
    activeSkinId: String,
    customSkinPath: String,
    onApplyPreset: (MinxSkinPreset) -> Unit,
    onUploadCustomPng: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(SkinCategory.ALL) }
    var query by remember { mutableStateOf("") }
    var backView by remember { mutableStateOf(false) }
    var previewPreset by remember { mutableStateOf(MinxSkinCatalog.findById(activeSkinId)) }

    val filtered = remember(selectedCategory, query) {
        MinxSkinCatalog.filter(selectedCategory, query)
    }

    val previewBitmap = remember(previewPreset, customSkinPath, backView, activeSkinId) {
        if (customSkinPath.isNotBlank() && previewPreset.id == activeSkinId) {
            MinxSkinRenderer.getCustomSkinPreview(customSkinPath, backView)
                ?: MinxSkinRenderer.getPresetPreview(previewPreset, backView)
        } else {
            MinxSkinRenderer.getPresetPreview(previewPreset, backView)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Live Preview & Apply
        MinxGlassCard(
            strong = true,
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier
                .width(230.dp)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Skin Studio", color = MinxColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { backView = !backView }) {
                        Icon(Icons.Rounded.Refresh, "Rotate", tint = MinxColors.AccentCyan)
                    }
                }

                Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = previewPreset.name,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.size(width = 112.dp, height = 216.dp)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = previewPreset.name,
                        color = MinxColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = "${previewPreset.category.label} • ${if (previewPreset.isSlim) "Slim" else "Classic"}",
                        color = MinxColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onApplyPreset(previewPreset) },
                        colors = ButtonDefaults.buttonColors(containerColor = MinxColors.AccentCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Check, null, tint = Color(0xFF04111D), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Apply Skin", color = Color(0xFF04111D), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onUploadCustomPng,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x45A855F7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Upload, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Upload .PNG", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        // Right: 120-skin Gallery
        MinxGlassCard(
            strong = true,
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search ${MinxSkinCatalog.allSkins.size}+ skins...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MinxColors.TextMuted) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.Close, "Back", tint = MinxColors.TextSecondary)
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SkinCategory.entries) { cat ->
                    val selected = cat == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MinxColors.AccentCyan.copy(0.28f),
                            selectedLabelColor = MinxColors.TextPrimary
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.id }) { skin ->
                    val isSelected = skin.id == previewPreset.id
                    val isApplied = skin.id == activeSkinId && customSkinPath.isBlank()
                    val thumb = remember(skin.id) { MinxSkinRenderer.getPresetPreview(skin, false) }

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) MinxColors.AccentCyan.copy(0.22f) else Color(0x381B2A4A))
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isApplied) MinxColors.AccentEmerald else if (isSelected) MinxColors.AccentCyan else MinxColors.GlassBorderSubtle,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { previewPreset = skin }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = skin.name,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(width = 48.dp, height = 84.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = skin.name,
                            color = MinxColors.TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
