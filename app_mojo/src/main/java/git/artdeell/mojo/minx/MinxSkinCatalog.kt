package git.artdeell.mojo.minx

/**
 * Curated gallery of 120 built-in Minecraft skins (24 per category):
 * Gaming, PvP, Anime, Aesthetic, and Classic.
 */
object MinxSkinCatalog {

    val allSkins: List<MinxSkinPreset> by lazy {
        buildCategory(
            category = SkinCategory.GAMING,
            prefix = "gaming",
            names = gamingNames,
            skinTones = listOf("#F1C27D", "#E0AC69", "#FFDBAC", "#C68642", "#D8D8E6", "#222634"),
            hairPalette = listOf("#0F172A", "#38BDF8", "#A855F7", "#F43F5E", "#22C55E", "#E2E8F0"),
            topPalette = listOf("#111827", "#1E293B", "#0B1120", "#172554", "#3B0764", "#064E3B"),
            accentPalette = listOf("#38BDF8", "#22D3EE", "#A855F7", "#10B981", "#F97316", "#EC4899"),
            pantsPalette = listOf("#0F172A", "#1E293B", "#334155", "#1F2937"),
            eyePalette = listOf("#38BDF8", "#A855F7", "#22C55E", "#F43F5E"),
            tags = listOf("gamer", "neon", "cyber")
        ) + buildCategory(
            category = SkinCategory.PVP,
            prefix = "pvp",
            names = pvpNames,
            skinTones = listOf("#F1C27D", "#E0AC69", "#1F2937", "#111827", "#E5E7EB", "#C68642"),
            hairPalette = listOf("#09090B", "#EF4444", "#FFFFFF", "#3B82F6", "#F59E0B", "#7C3AED"),
            topPalette = listOf("#18181B", "#27272A", "#450A0A", "#172554", "#312E81", "#064E3B"),
            accentPalette = listOf("#EF4444", "#F59E0B", "#FFFFFF", "#3B82F6", "#8B5CF6", "#14B8A6"),
            pantsPalette = listOf("#09090B", "#18181B", "#3F3F46", "#1E293B"),
            eyePalette = listOf("#EF4444", "#FFFFFF", "#38BDF8", "#FBBF24"),
            tags = listOf("pvp", "bedwars", "tryhard")
        ) + buildCategory(
            category = SkinCategory.ANIME,
            prefix = "anime",
            names = animeNames,
            skinTones = listOf("#FFDFC4", "#FDE4CF", "#F8D5B8", "#EBC4A6"),
            hairPalette = listOf("#F472B6", "#60A5FA", "#FBBF24", "#E2E8F0", "#C084FC", "#EF4444"),
            topPalette = listOf("#1E1B4B", "#F8FAFC", "#881337", "#0F172A", "#312E81", "#134E4A"),
            accentPalette = listOf("#F472B6", "#38BDF8", "#FB7185", "#FACC15", "#C084FC", "#2DD4BF"),
            pantsPalette = listOf("#0F172A", "#1E293B", "#334155", "#4C1D95"),
            eyePalette = listOf("#A855F7", "#EC4899", "#38BDF8", "#F43F5E"),
            tags = listOf("anime", "kawaii", "cosplay")
        ) + buildCategory(
            category = SkinCategory.AESTHETIC,
            prefix = "aesthetic",
            names = aestheticNames,
            skinTones = listOf("#F6D7C3", "#E8BEAC", "#D1A388", "#FDE8D7"),
            hairPalette = listOf("#78350F", "#D6D3D1", "#92400E", "#F5D0FE", "#A7F3D0", "#BAE6FD"),
            topPalette = listOf("#F5F5F4", "#FEF3C7", "#DBEAFE", "#FCE7F3", "#DCFCE7", "#EDE9FE"),
            accentPalette = listOf("#A78BFA", "#34D399", "#F472B6", "#60A5FA", "#FBBF24", "#FB923C"),
            pantsPalette = listOf("#57534E", "#475569", "#78716C", "#64748B"),
            eyePalette = listOf("#34D399", "#818CF8", "#F472B6", "#0EA5E9"),
            tags = listOf("pastel", "cozy", "aesthetic")
        ) + buildCategory(
            category = SkinCategory.CLASSIC,
            prefix = "classic",
            names = classicNames,
            skinTones = listOf("#C68642", "#F1C27D", "#E0AC69", "#8D5524"),
            hairPalette = listOf("#4B2E1E", "#9A3412", "#1C1917", "#D97706", "#57534E", "#3F2305"),
            topPalette = listOf("#0284C7", "#16A34A", "#DC2626", "#7C2D12", "#334155", "#0D9488"),
            accentPalette = listOf("#38BDF8", "#FACC15", "#E5E7EB", "#4ADE80", "#FB923C", "#94A3B8"),
            pantsPalette = listOf("#3730A3", "#1E3A8A", "#44403C", "#3F3F46"),
            eyePalette = listOf("#1E3A8A", "#15803D", "#4B2E1E", "#0F172A"),
            tags = listOf("classic", "vanilla", "retro")
        )
    }

    fun findById(id: String): MinxSkinPreset {
        return allSkins.firstOrNull { it.id == id } ?: allSkins.first()
    }

    fun filter(category: SkinCategory, query: String): List<MinxSkinPreset> {
        val q = query.trim().lowercase()
        return allSkins.filter { skin ->
            val matchesCat = category == SkinCategory.ALL || skin.category == category
            val matchesQuery = q.isEmpty() ||
                skin.name.lowercase().contains(q) ||
                skin.tags.any { it.contains(q) }
            matchesCat && matchesQuery
        }
    }

    private fun buildCategory(
        category: SkinCategory,
        prefix: String,
        names: List<String>,
        skinTones: List<String>,
        hairPalette: List<String>,
        topPalette: List<String>,
        accentPalette: List<String>,
        pantsPalette: List<String>,
        eyePalette: List<String>,
        tags: List<String>
    ): List<MinxSkinPreset> {
        return names.mapIndexed { index, name ->
            val num = (index + 1).toString().padStart(2, '0')
            MinxSkinPreset(
                id = "${prefix}_$num",
                name = name,
                category = category,
                isSlim = (category == SkinCategory.AESTHETIC || index % 3 == 1),
                skinHex = skinTones[index % skinTones.size],
                hairHex = hairPalette[(index * 2) % hairPalette.size],
                eyeHex = eyePalette[index % eyePalette.size],
                topHex = topPalette[(index + 1) % topPalette.size],
                accentHex = accentPalette[(index * 3) % accentPalette.size],
                pantsHex = pantsPalette[index % pantsPalette.size],
                shoesHex = if (index % 2 == 0) "#111827" else "#F8FAFC",
                tags = tags + name.lowercase().split(" ")
            )
        }
    }

    private val gamingNames = listOf(
        "Cyber Minx", "Neon Pulse", "Pixel Drift", "Vortex Gamer",
        "Glitch Knight", "Byte Runner", "Hyper Nova", "Volt Pro",
        "Console Ghost", "Arc Striker", "RGB Phantom", "Stream Hero",
        "Zero Latency", "FPS Monarch", "Shader Wizard", "Core Hacker",
        "Quantum Rex", "Turbo Glitch", "Laser Droid", "Plasma Core",
        "Echo Circuit", "Chipset Ace", "Optic Viper", "Matrix Scout"
    )

    private val pvpNames = listOf(
        "Crimson Sweat", "Bedwars Ghost", "Combo King", "Void Reaper",
        "Shadow Clutch", "Diamond Rage", "Obsidian Edge", "Bridge Rush",
        "Crit Master", "Nether Blade", "Ender Duelist", "Frost Strafe",
        "Ruby Tryhard", "Warden Hunter", "Pearl Flick", "Titanium Axe",
        "Midnight PvP", "Toxic Emerald", "Phantom W-Tap", "Apex Glider",
        "Onyx Striker", "Inferno Cape", "Storm Rod", "Ranked Legend"
    )

    private val animeNames = listOf(
        "Sakura Blade", "Azure Shinobi", "Crimson Ronin", "Starlight Mage",
        "Eclipse Ninja", "Neko Cyber", "Lotus Spirit", "Thunder Senpai",
        "Silver Kitsune", "Moonlight Witch", "Tokyo Drift", "Blaze Slayer",
        "Frost Mikazuki", "Violet Samurai", "Cloud Wanderer", "Amber Alchemist",
        "Shadow Hokage", "Peach Idol", "Crystal Shrine", "Jade Archer",
        "Midnight Oni", "Solar Valkyrie", "Petal Ronin", "Astral Kunoichi"
    )

    private val aestheticNames = listOf(
        "Matcha Cloud", "Vanilla Dream", "Lavender Mist", "Honey Bear",
        "Cottage Sage", "Soft Peach", "Ocean Linen", "Retro Polaroid",
        "Buttercup Day", "Berry Latte", "Dreamy Periwinkle", "Mint Sorbet",
        "Mocha Sweater", "Cloud Nine", "Rose Quartz", "Golden Hour",
        "Cozy Cardigan", "Lilac Rain", "Sunlit Daisy", "Pearl Horizon",
        "Sky Pastel", "Almond Knit", "Tulip Garden", "Velvet Dusk"
    )

    private val classicNames = listOf(
        "Minx Steve", "Minx Alex", "Iron Miner", "Diamond Explorer",
        "Redstone Engi", "Emerald Trader", "Forest Ranger", "Desert Nomad",
        "Arctic Scout", "Castle Guard", "Royal Blacksmith", "Lumberjack Jack",
        "Village Baker", "Sea Captain", "Nether Pilot", "Cave Spelunker",
        "Plains Farmer", "Mountain Hiker", "Tower Alchemist", "Oak Archer",
        "Cobble Builder", "Gold Prospector", "Taiga Tracker", "End Voyager"
    )
}
