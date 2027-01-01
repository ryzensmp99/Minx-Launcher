package git.artdeell.mojo.minx.managers

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import git.artdeell.mojo.minx.data.MinxSkinItem
import git.artdeell.mojo.minx.data.SkinCategory
import git.artdeell.mojo.minx.data.SkinStyle
import java.io.File
import java.io.FileOutputStream

/**
 * Built-in catalog of 120 curated skins (24 per category) rendered into real 64x64
 * Minecraft Java Edition PNG textures on demand to keep the APK ultra lightweight.
 */
object MinxSkinCatalog {

    private val skinTones = listOf(0xFFF3CFA6, 0xFFE8BE94, 0xFFD29B6B, 0xFFA66F46, 0xFF7B4B2A, 0xFFFFDFC4)
    private val hairColors = listOf(0xFF1E1B18, 0xFF4A3122, 0xFF8C5230, 0xFFD9A441, 0xFFE8EBF2, 0xFF7C3AED, 0xFFEC4899, 0xFF0EA5E9, 0xFFEF4444, 0xFF10B981)
    private val eyeColors = listOf(0xFF38E8FF, 0xFF22C55E, 0xFF8B5CF6, 0xFF2563EB, 0xFFEF4444, 0xFFF59E0B, 0xFF111827, 0xFFEC4899)

    private val gamingNames = listOf(
        "Cyber Striker", "Neon Pulse", "Glitch Runner", "Pixel Phantom", "Byte Knight",
        "Void Gamer", "Turbo Ace", "Laser Wolf", "Quantum Kid", "Matrix Rogue",
        "Prism Raider", "Circuit Fox", "Zero Latency", "Volt Sniper", "Overclock X",
        "Frame Hacker", "Alpha Node", "Synth Wave", "Vector Pro", "Core Legend",
        "Apex Glitch", "Cryo Gamer", "Hyper Drift", "Nova Streamer"
    )
    private val pvpNames = listOf(
        "Bedwars Sweaty", "Crystal God", "Combo King", "Netherite Pro", "Blade Dancer",
        "Crit Master", "Pearl Clutch", "Skywars Ace", "Ender Duelist", "Obsidian Guard",
        "Totem Hunter", "Shadow PvP", "Crimson Blade", "Frost Slayer", "Aegis Tank",
        "Viper Strike", "Rift Fighter", "Phantom Hit", "Gold Apple", "Sprint Reset",
        "Strafe Ghost", "Knockback X", "Wither Duel", "Minx Champion"
    )
    private val animeNames = listOf(
        "Kitsune Flame", "Shinobi Storm", "Sakura Blade", "Azure Ronin", "Starlight Mage",
        "Crimson Oni", "Midnight Senpai", "Cloud Ninja", "Solar Hero", "Moon Witch",
        "Dragon Slayer", "Emerald Spirit", "Thunder Kid", "Frost Alchemist", "Neo Tokyo",
        "Petal Rogue", "Shadow Hokage", "Sky Pilot", "Blaze Swordsman", "Silver Angel",
        "Eclipse Shinigami", "Jade Martial", "Violet Idol", "Kuro Striker"
    )
    private val aestheticNames = listOf(
        "Cloud Pastel", "Matcha Latte", "Lavender Dream", "Sunset Vibe", "Ocean Mist",
        "Berry Cream", "Cottage Core", "Starry Knit", "Peach Glow", "Mint Breeze",
        "Velvet Dusk", "Rose Quartz", "Golden Hour", "Sage Forest", "Honey Oat",
        "Lilac Hood", "Moonlight Soft", "Sky Cardigan", "Vanilla Frost", "Coral Wave",
        "Amber Tea", "Indigo Rain", "Buttercup", "Dreamer Co"
    )
    private val classicNames = listOf(
        "Miner Steve", "Forest Alex", "Iron Knight", "Stone Builder", "Emerald Trader",
        "Nether Scout", "Desert Nomad", "Tundra Explorer", "Redstone Tech", "Pirate Captain",
        "Royal Archer", "Cave Diver", "Viking Raid", "Clockwork Eng", "Farm Keeper",
        "Ocean Sailor", "Knight Errant", "Torch Bearer", "Diamond Miner", "Lumberjack",
        "Castle Guard", "Mesa Bandit", "Snow Ranger", "OG Craftsman"
    )

    private val gamingPalettes = listOf(
        Triple(0xFF0F172A, 0xFF1E293B, 0xFF38E8FF),
        Triple(0xFF1E1B4B, 0xFF312E81, 0xFF8B5CF6),
        Triple(0xFF064E3B, 0xFF065F46, 0xFF34D399),
        Triple(0xFF1F2937, 0xFF374151, 0xFFF43F5E),
        Triple(0xFF111827, 0xFF1D4ED8, 0xFF22D3EE),
        Triple(0xFF27272A, 0xFF3F3F46, 0xFFA3E635)
    )
    private val pvpPalettes = listOf(
        Triple(0xFF18181B, 0xFF7F1D1D, 0xFFEF4444),
        Triple(0xFF09090B, 0xFF4C1D95, 0xFFC084FC),
        Triple(0xFF172554, 0xFF1E3A8A, 0xFF60A5FA),
        Triple(0xFF052E16, 0xFF14532D, 0xFF4ADE80),
        Triple(0xFF1C1917, 0xFF78350F, 0xFFFBBF24),
        Triple(0xFF0F172A, 0xFF164E63, 0xFF22D3EE)
    )
    private val animePalettes = listOf(
        Triple(0xFF9D174D, 0xFF1F2937, 0xFFFBCFE8),
        Triple(0xFF1E3A8A, 0xFF0F172A, 0xFF38BDF8),
        Triple(0xFF7C2D12, 0xFF1C1917, 0xFFFB923C),
        Triple(0xFF4C1D95, 0xFF111827, 0xFFA78BFA),
        Triple(0xFF065F46, 0xFF1E293B, 0xFF6EE7B7),
        Triple(0xFF991B1B, 0xFF18181B, 0xFFFCA5A5)
    )
    private val aestheticPalettes = listOf(
        Triple(0xFFDDD6FE, 0xFFC4B5FD, 0xFFFFFFFF),
        Triple(0xFFBBF7D0, 0xFF86EFAC, 0xFFFEF3C7),
        Triple(0xFFFBCFE8, 0xFFF9A8D4, 0xFFFFFFFF),
        Triple(0xFFBAE6FD, 0xFF7DD3FC, 0xFFFDE68A),
        Triple(0xFFFED7AA, 0xFFFDBA74, 0xFFFFFBEB),
        Triple(0xFFE9D5FF, 0xFFFCE7F3, 0xFF93C5FD)
    )
    private val classicPalettes = listOf(
        Triple(0xFF0284C7, 0xFF3730A3, 0xFF38BDF8),
        Triple(0xFF16A34A, 0xFF78350F, 0xFFD9F99D),
        Triple(0xFF64748B, 0xFF334155, 0xFFE2E8F0),
        Triple(0xFF92400E, 0xFF451A03, 0xFFF59E0B),
        Triple(0xFF0F766E, 0xFF134E4A, 0xFF5EEAD4),
        Triple(0xFF3F6212, 0xFF365314, 0xFFBEF264)
    )

    val builtInSkins: List<MinxSkinItem> by lazy {
        buildList(120) {
            addAll(buildCategory(SkinCategory.GAMING, gamingNames, gamingPalettes, listOf(SkinStyle.CYBER, SkinStyle.HOODIE, SkinStyle.JACKET)))
            addAll(buildCategory(SkinCategory.PVP, pvpNames, pvpPalettes, listOf(SkinStyle.ARMOR, SkinStyle.NINJA, SkinStyle.CAPE_HERO)))
            addAll(buildCategory(SkinCategory.ANIME, animeNames, animePalettes, listOf(SkinStyle.JACKET, SkinStyle.NINJA, SkinStyle.HOODIE)))
            addAll(buildCategory(SkinCategory.AESTHETIC, aestheticNames, aestheticPalettes, listOf(SkinStyle.PASTEL, SkinStyle.HOODIE, SkinStyle.JACKET)))
            addAll(buildCategory(SkinCategory.CLASSIC, classicNames, classicPalettes, listOf(SkinStyle.CLASSIC, SkinStyle.ARMOR, SkinStyle.JACKET)))
        }
    }

    private fun buildCategory(
        category: SkinCategory,
        names: List<String>,
        palettes: List<Triple<Long, Long, Long>>,
        styles: List<SkinStyle>
    ): List<MinxSkinItem> {
        val prefix = category.name.lowercase()
        return names.mapIndexed { idx, name ->
            val pal = palettes[idx % palettes.size]
            MinxSkinItem(
                id = "${prefix}_${(idx + 1).toString().padStart(2, '0')}",
                name = name,
                category = category,
                author = "Minx Studio",
                primaryHex = pal.first,
                secondaryHex = pal.second,
                accentHex = pal.third,
                skinToneHex = skinTones[idx % skinTones.size],
                hairHex = hairColors[(idx * 3 + category.ordinal) % hairColors.size],
                eyeHex = eyeColors[(idx + category.ordinal * 2) % eyeColors.size],
                style = styles[idx % styles.size],
                slimModel = (category == SkinCategory.AESTHETIC && idx % 2 == 0) || (category == SkinCategory.ANIME && idx % 3 == 0)
            )
        }
    }

    fun findById(id: String, customSkins: List<MinxSkinItem> = emptyList()): MinxSkinItem {
        return customSkins.firstOrNull { it.id == id }
            ?: builtInSkins.firstOrNull { it.id == id }
            ?: builtInSkins.first()
    }

    /**
     * Generates a valid 64x64 Minecraft Java Edition skin PNG bitmap.
     */
    fun generateSkinBitmap(skin: MinxSkinItem): Bitmap {
        if (skin.isCustom && !skin.customFilePath.isNullOrBlank()) {
            val f = File(skin.customFilePath)
            if (f.exists()) {
                BitmapFactory.decodeFile(f.absolutePath)?.let { return it }
            }
        }

        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val p = Paint().apply { isAntiAlias = false }

        fun rect(x: Int, y: Int, w: Int, h: Int, color: Long) {
            p.color = color.toInt()
            canvas.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), p)
        }

        // Head base (8x8x8) - Front face at (8,8)-(16,16), Hair/Back/Sides/Top
        rect(8, 0, 8, 8, skin.hairHex)         // Top
        rect(16, 0, 8, 8, skin.skinToneHex)    // Bottom
        rect(0, 8, 8, 8, skin.hairHex)         // Right
        rect(8, 8, 8, 8, skin.skinToneHex)     // Front
        rect(16, 8, 8, 8, skin.hairHex)        // Left
        rect(24, 8, 8, 8, skin.hairHex)        // Back
        // Bangs & eyes
        rect(8, 8, 8, 3, skin.hairHex)
        rect(9, 12, 2, 1, 0xFFFFFFFF)
        rect(13, 12, 2, 1, 0xFFFFFFFF)
        rect(10, 12, 1, 1, skin.eyeHex)
        rect(13, 12, 1, 1, skin.eyeHex)
        rect(11, 14, 2, 1, 0xFFB06D58)

        // Accent headband/visor for cyber/ninja/armor
        if (skin.style == SkinStyle.CYBER || skin.style == SkinStyle.NINJA || skin.style == SkinStyle.ARMOR) {
            rect(40, 10, 8, 2, skin.accentHex)
        }

        // Torso (8x12x4) - Front at (20,20)
        rect(16, 16, 24, 4, skin.primaryHex)
        rect(16, 20, 24, 12, skin.primaryHex)
        // Outfit accent stripe/hoodie/armor plate
        when (skin.style) {
            SkinStyle.HOODIE -> {
                rect(22, 20, 4, 3, skin.secondaryHex)
                rect(22, 23, 1, 5, skin.accentHex)
                rect(25, 23, 1, 5, skin.accentHex)
            }
            SkinStyle.CYBER -> {
                rect(20, 23, 8, 2, skin.accentHex)
                rect(23, 25, 2, 5, skin.secondaryHex)
            }
            SkinStyle.ARMOR -> {
                rect(20, 20, 8, 6, skin.secondaryHex)
                rect(22, 22, 4, 2, skin.accentHex)
            }
            SkinStyle.NINJA -> {
                rect(20, 20, 8, 12, skin.primaryHex)
                rect(21, 20, 6, 12, skin.secondaryHex)
                rect(20, 28, 8, 2, skin.accentHex)
            }
            SkinStyle.CAPE_HERO -> {
                rect(23, 21, 2, 4, skin.accentHex)
                rect(20, 28, 8, 2, skin.secondaryHex)
            }
            else -> {
                rect(23, 20, 2, 12, skin.accentHex)
            }
        }

        // Right Leg (4x12x4) at (0,16)
        rect(0, 16, 16, 16, skin.secondaryHex)
        rect(0, 29, 16, 3, 0xFF111827)
        rect(4, 29, 4, 1, skin.accentHex)

        // Left Leg (4x12x4) at (16,48)
        rect(16, 48, 16, 16, skin.secondaryHex)
        rect(16, 61, 16, 3, 0xFF111827)
        rect(20, 61, 4, 1, skin.accentHex)

        val armW = if (skin.slimModel) 3 else 4
        // Right Arm
        rect(40, 16, armW * 4, 12, skin.primaryHex)
        rect(40, 26, armW * 4, 2, skin.accentHex)
        rect(40, 28, armW * 4, 4, skin.skinToneHex)

        // Left Arm
        rect(32, 48, armW * 4, 12, skin.primaryHex)
        rect(32, 58, armW * 4, 2, skin.accentHex)
        rect(32, 60, armW * 4, 4, skin.skinToneHex)

        return bmp
    }

    fun saveActiveSkinPng(context: Context, skin: MinxSkinItem, gameDir: File): File? {
        return runCatching {
            val skinsDir = File(gameDir, "skins").apply { mkdirs() }
            val outFile = File(skinsDir, "active_skin.png")
            val bmp = generateSkinBitmap(skin)
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            if (!skin.isCustom) bmp.recycle()
            outFile
        }.getOrNull()
    }

    fun importCustomSkinPng(context: Context, uri: Uri, gameDir: File): Result<MinxSkinItem> {
        return runCatching {
            val skinsDir = File(gameDir, "skins").apply { mkdirs() }
            val id = "custom_${System.currentTimeMillis()}"
            val dest = File(skinsDir, "$id.png")
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not read PNG file")
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: error("Selected file is not a valid PNG image")
            if (decoded.width != 64 || (decoded.height != 64 && decoded.height != 32)) {
                decoded.recycle()
                error("Skin PNG must be 64x64 or 64x32 (got ${decoded.width}x${decoded.height})")
            }
            dest.writeBytes(bytes)
            decoded.recycle()
            MinxSkinItem(
                id = id,
                name = "Custom Skin",
                category = SkinCategory.CLASSIC,
                author = "Device",
                primaryHex = 0xFF38E8FF,
                secondaryHex = 0xFF1E293B,
                accentHex = 0xFF8B5CF6,
                skinToneHex = 0xFFE8BE94,
                hairHex = 0xFF1E1B18,
                eyeHex = 0xFF38E8FF,
                style = SkinStyle.CLASSIC,
                isCustom = true,
                customFilePath = dest.absolutePath
            )
        }
    }
}
