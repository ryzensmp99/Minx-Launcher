package git.artdeell.mojo.minx.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
        MinxSkinCatalog.allSkins.filter { preset ->
            (selectedCategory == SkinCategory.ALL || preset.category == selectedCategory) &&
                (query.isBlank() || preset.name.contains(query, ignoreCase = true) ||
                    preset.tags.any { it.contains(query, ignoreCase = true) })
        }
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
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Column: Live Preview & Action Card
        MinxGlassCard(
            modifier = Modifier
                .width(280.dp)
                .fillMaxHeight(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MinxColors.TextPrimary
                    )
                }
                Text(
                    text = "Skin Studio",
                    color = MinxColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { backView = !backView }) {
                    Icon(
                        imageVector = Icons.rounded.FlipCameraAndroid,
                        contentDescription = "Flip View",
                        tint = MinxColors.AccentCyan
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Preview Canvas Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF090E1A))
                    .border(1.dp, MinxColors.GlassBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                MinxSkinCheckerboard(Modifier.fillMaxSize())
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Skin Preview",
                        filterQuality = FilterQuality.None,
                        modifier = Modifier
                            .fillMaxSize(0.85f)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = previewPreset.name,
                color = MinxColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Category: ${previewPreset.category.label} • ${if (backView) "Back View" else "Front View"}",
                color = MinxColors.TextSecondary,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(14.dp))

            val isCurrentActive = previewPreset.id == activeSkinId && customSkinPath.isBlank()
            Button(
                onClick = { onApplyPreset(previewPreset) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isCurrentActive,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MinxColors.AccentCyan,
                    contentColor = Color(0xFF02101A),
                    disabledContainerColor = Color(0x3310B981),
                    disabledContentColor = MinxColors.AccentEmerald
                )
            ) {
                Icon(
                    imageVector = Icons.rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isCurrentActive) "CURRENT SKIN" else "APPLY SKIN",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = onUploadCustomPng,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x3338BDF8),
                    contentColor = MinxColors.TextPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.rounded.Upload,
                    contentDescription = null,
                    tint = MinxColors.AccentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "Custom PNG", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Right Column: Gallery & Filters
        MinxGlassCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Search input
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search 120 built-in skins...", color = MinxColors.TextMuted, fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.rounded.Search, contentDescription = null, tint = MinxColors.TextSecondary)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MinxColors.AccentCyan,
                    unfocusedBorderColor = MinxColors.GlassBorder,
                    focusedTextColor = MinxColors.TextPrimary,
                    unfocusedTextColor = MinxColors.TextPrimary
                )
            )

            Spacer(Modifier.height(10.dp))

            // Category chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SkinCategory.entries) { category ->
                    val selected = category == selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        label = { Text(category.label, fontSize = 12.sp) },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MinxColors.AccentCyan,
                            selectedLabelColor = Color(0xFF02101A),
                            containerColor = Color(0x3316213C),
                            labelColor = MinxColors.TextSecondary
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Preset Gallery Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filtered, key = { it.id }) { preset ->
                    val isSelected = preset.id == previewPreset.id
                    val isActive = preset.id == activeSkinId
                    val thumbBitmap = remember(preset.id) {
                        MinxSkinRenderer.getPresetPreview(preset, backView = false)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) Color(0x4038BDF8) else Color(0x24111B33))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MinxColors.AccentCyan else MinxColors.GlassBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { previewPreset = preset }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0A0F1D)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = thumbBitmap.asImageBitmap(),
                                    contentDescription = preset.name,
                                    filterQuality = FilterQuality.None,
                                    modifier = Modifier.fillMaxSize(0.9f)
                                )
                            }
                            Text(
                                text = preset.name,
                                color = if (isSelected) MinxColors.AccentCyan else MinxColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isActive) {
                                Text(
                                    text = "ACTIVE",
                                    color = MinxColors.AccentEmerald,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MinxSkinCheckerboard(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawCheckerboardPattern(
            squareSize = 16f,
            colorDark = Color(0x18000000),
            colorLight = Color(0x18FFFFFF)
        )
    }
}

fun DrawScope.drawCheckerboardPattern(
    squareSize: Float,
    colorDark: Color,
    colorLight: Color
) {
    val cols = (size.width / squareSize).toInt() + 1
    val rows = (size.height / squareSize).toInt() + 1
    for (i in 0 until cols) {
        for (j in 0 until rows) {
            val c = if ((i + j) % 2 == 0) colorDark else colorLight
            drawRect(
                color = c,
                topLeft = Offset(i * squareSize, j * squareSize),
                size = Size(squareSize, squareSize)
            )
        }
    }
}
