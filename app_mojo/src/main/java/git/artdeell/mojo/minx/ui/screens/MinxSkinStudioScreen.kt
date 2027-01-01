package git.artdeell.mojo.minx.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import git.artdeell.mojo.minx.data.AccountType
import git.artdeell.mojo.minx.data.MinxAccount
import git.artdeell.mojo.minx.data.MinxSkinItem
import git.artdeell.mojo.minx.data.SkinCategory
import git.artdeell.mojo.minx.data.SkinStyle
import git.artdeell.mojo.minx.managers.MinxSkinCatalog
import git.artdeell.mojo.minx.ui.theme.MinxGlassCard
import git.artdeell.mojo.minx.ui.theme.MinxPalette

@Composable
fun MinxSkinStudioScreen(
    activeAccount: MinxAccount,
    customSkins: List<MinxSkinItem>,
    onBack: () -> Unit,
    onApplySkin: (MinxSkinItem) -> Unit,
    onUploadPng: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SkinCategory?>(null) }
    var query by remember { mutableStateOf("") }
    var showBack by remember { mutableStateOf(false) }

    val allSkins = remember(customSkins) { customSkins + MinxSkinCatalog.builtInSkins }
    var previewSkin by remember(activeAccount.activeSkinId, customSkins) {
        mutableStateOf(MinxSkinCatalog.findById(activeAccount.activeSkinId, customSkins))
    }

    val filtered = remember(allSkins, selectedCategory, query) {
        allSkins.filter { skin ->
            val matchesCat = selectedCategory == null || skin.category == selectedCategory
            val matchesQuery = query.isBlank() || skin.name.contains(query, true)
            matchesCat && matchesQuery
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "skin_bob")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "bob"
    )

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MinxPalette.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Skin Studio", color = MinxPalette.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${allSkins.size}+ skins • ${activeAccount.type.label} (${activeAccount.username})",
                    color = MinxPalette.TextSecondary,
                    fontSize = 12.sp
                )
            }
            OutlinedButton(onClick = onUploadPng, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.Upload, null, tint = MinxPalette.AccentCyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("PNG", color = MinxPalette.TextPrimary, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(10.dp))

        // Live Preview Card
        MinxGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            borderColor = MinxPalette.AccentCyan.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x66060913))
                        .border(1.dp, MinxPalette.GlassBorderSubtle, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    MinecraftSkinPreview(
                        skin = previewSkin,
                        showBack = showBack,
                        bobOffsetDp = bobOffset,
                        modifier = Modifier.size(86.dp)
                    )
                }

                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(previewSkin.name, color = MinxPalette.TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${previewSkin.category.label} • ${if (previewSkin.slimModel) "Slim (Alex)" else "Classic (Steve)"}",
                        color = MinxPalette.AccentCyan,
                        fontSize = 12.sp
                    )
                    Text(
                        if (activeAccount.type == AccountType.ELY_BY) "Ready for Ely.by Skin System" else "Applied locally for Offline & launcher",
                        color = MinxPalette.TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onApplySkin(previewSkin) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MinxPalette.AccentCyan),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF041018), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (activeAccount.activeSkinId == previewSkin.id) "Applied" else "Apply",
                                color = Color(0xFF041018),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(
                            onClick = { showBack = !showBack },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MinxPalette.GlassSurfaceElevated)
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, null, tint = MinxPalette.TextPrimary)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Search & category chips
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search 120+ skins…", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MinxPalette.TextSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MinxPalette.TextPrimary,
                unfocusedTextColor = MinxPalette.TextPrimary,
                focusedBorderColor = MinxPalette.AccentCyan,
                unfocusedBorderColor = MinxPalette.GlassBorderSubtle,
                focusedContainerColor = Color(0x55060B18),
                unfocusedContainerColor = Color(0x55060B18)
            )
        )

        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All (${allSkins.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MinxPalette.AccentCyan.copy(alpha = 0.25f),
                        selectedLabelColor = MinxPalette.TextPrimary
                    )
                )
            }
            items(SkinCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MinxPalette.AccentViolet.copy(alpha = 0.32f),
                        selectedLabelColor = MinxPalette.TextPrimary
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        // Skin gallery grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.id }) { skin ->
                val isSelected = previewSkin.id == skin.id
                val isApplied = activeAccount.activeSkinId == skin.id
                MinxGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.78f)
                        .clickable { previewSkin = skin },
                    shape = RoundedCornerShape(16.dp),
                    borderColor = when {
                        isSelected -> MinxPalette.AccentCyan
                        isApplied -> MinxPalette.AccentEmerald
                        else -> MinxPalette.GlassBorderSubtle
                    },
                    borderWidth = if (isSelected || isApplied) 1.6.dp else 1.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        MinecraftSkinPreview(
                            skin = skin,
                            showBack = false,
                            bobOffsetDp = 0f,
                            modifier = Modifier.size(56.dp)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                skin.name,
                                color = MinxPalette.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (isApplied) "ACTIVE" else skin.category.label,
                                color = if (isApplied) MinxPalette.AccentEmerald else MinxPalette.TextSecondary,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MinecraftSkinPreview(
    skin: MinxSkinItem,
    showBack: Boolean,
    bobOffsetDp: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 32f
        val cx = size.width / 2f
        val topY = u * 1.5f + bobOffsetDp

        val primary = Color(skin.primaryHex)
        val secondary = Color(skin.secondaryHex)
        val accent = Color(skin.accentHex)
        val skinTone = Color(skin.skinToneHex)
        val hair = Color(skin.hairHex)
        val eye = Color(skin.eyeHex)
        val armW = if (skin.slimModel) 3f * u else 4f * u

        // Head (8x8)
        drawRect(if (showBack) hair else skinTone, Offset(cx - 4f * u, topY), Size(8f * u, 8f * u))
        drawRect(hair, Offset(cx - 4f * u, topY), Size(8f * u, if (showBack) 7f * u else 2.5f * u))
        if (!showBack) {
            drawRect(Color.White, Offset(cx - 3f * u, topY + 4f * u), Size(2f * u, 1.2f * u))
            drawRect(Color.White, Offset(cx + 1f * u, topY + 4f * u), Size(2f * u, 1.2f * u))
            drawRect(eye, Offset(cx - 2f * u, topY + 4f * u), Size(1f * u, 1.2f * u))
            drawRect(eye, Offset(cx + 1f * u, topY + 4f * u), Size(1f * u, 1.2f * u))
            drawRect(Color(0xFFB06D58), Offset(cx - 1f * u, topY + 6.2f * u), Size(2f * u, 0.8f * u))
        }
        if (skin.style == SkinStyle.CYBER || skin.style == SkinStyle.NINJA || skin.style == SkinStyle.ARMOR) {
            drawRect(accent, Offset(cx - 4f * u, topY + 2f * u), Size(8f * u, 1.3f * u))
        }

        val bodyY = topY + 8f * u
        // Torso (8x12)
        drawRect(primary, Offset(cx - 4f * u, bodyY), Size(8f * u, 12f * u))
        if (!showBack) {
            when (skin.style) {
                SkinStyle.CYBER -> drawRect(accent, Offset(cx - 4f * u, bodyY + 3f * u), Size(8f * u, 2f * u))
                SkinStyle.ARMOR -> {
                    drawRect(secondary, Offset(cx - 4f * u, bodyY), Size(8f * u, 6f * u))
                    drawRect(accent, Offset(cx - 2f * u, bodyY + 2f * u), Size(4f * u, 2f * u))
                }
                SkinStyle.HOODIE -> {
                    drawRect(secondary, Offset(cx - 2f * u, bodyY), Size(4f * u, 2.5f * u))
                    drawRect(accent, Offset(cx - 1.5f * u, bodyY + 2.5f * u), Size(0.8f * u, 4.5f * u))
                    drawRect(accent, Offset(cx + 0.7f * u, bodyY + 2.5f * u), Size(0.8f * u, 4.5f * u))
                }
                else -> drawRect(accent, Offset(cx - 0.8f * u, bodyY), Size(1.6f * u, 12f * u))
            }
        } else {
            drawRect(accent, Offset(cx - 3f * u, bodyY + 2f * u), Size(6f * u, 2f * u))
        }

        // Arms
        drawRect(primary, Offset(cx - 4f * u - armW, bodyY), Size(armW, 9f * u))
        drawRect(skinTone, Offset(cx - 4f * u - armW, bodyY + 9f * u), Size(armW, 3f * u))
        drawRect(accent, Offset(cx - 4f * u - armW, bodyY + 7.5f * u), Size(armW, 1.5f * u))

        drawRect(primary, Offset(cx + 4f * u, bodyY), Size(armW, 9f * u))
        drawRect(skinTone, Offset(cx + 4f * u, bodyY + 9f * u), Size(armW, 3f * u))
        drawRect(accent, Offset(cx + 4f * u, bodyY + 7.5f * u), Size(armW, 1.5f * u))

        // Legs
        val legY = bodyY + 12f * u
        drawRect(secondary, Offset(cx - 4f * u, legY), Size(3.8f * u, 10f * u))
        drawRect(secondary, Offset(cx + 0.2f * u, legY), Size(3.8f * u, 10f * u))
        drawRect(Color(0xFF111827), Offset(cx - 4f * u, legY + 9.5f * u), Size(3.8f * u, 2f * u))
        drawRect(Color(0xFF111827), Offset(cx + 0.2f * u, legY + 9.5f * u), Size(3.8f * u, 2f * u))
        drawRect(accent, Offset(cx - 4f * u, legY + 9.2f * u), Size(3.8f * u, 0.8f * u))
        drawRect(accent, Offset(cx + 0.2f * u, legY + 9.2f * u), Size(3.8f * u, 0.8f * u))
    }
}
