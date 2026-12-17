package com.example.data

import androidx.compose.ui.graphics.Color

enum class MonsterSpecies(
    val id: String,
    val displayName: String,
    val level: Int,
    val maxHp: Int,
    val attack: Int,
    val speed: Float,
    val aggroRange: Float,
    val goldMin: Int,
    val goldMax: Int,
    val xpReward: Long,
    val primaryDropId: String,
    val bonusDropId: String?,
    val bodyHex: Long,
    val accentHex: Long,
    val biomeLabel: String
) {
    FOREST_SLIME(
        id = "forest_slime",
        displayName = "Slime Rimba",
        level = 1,
        maxHp = 80,
        attack = 7,
        speed = 58f,
        aggroRange = 175f,
        goldMin = 14,
        goldMax = 24,
        xpReward = 22L,
        primaryDropId = "slime_gel",
        bonusDropId = null,
        bodyHex = 0xFF4BE08A,
        accentHex = 0xFFAEFFD0,
        biomeLabel = "Rimba Goblin"
    ),
    GOBLIN_RAIDER(
        id = "goblin_raider",
        displayName = "Goblin Penjarah",
        level = 3,
        maxHp = 145,
        attack = 12,
        speed = 82f,
        aggroRange = 215f,
        goldMin = 28,
        goldMax = 44,
        xpReward = 38L,
        primaryDropId = "goblin_fang",
        bonusDropId = "wood",
        bodyHex = 0xFF6B9E3E,
        accentHex = 0xFFE86A42,
        biomeLabel = "Rimba Goblin"
    ),
    SHADOW_WOLF(
        id = "shadow_wolf",
        displayName = "Serigala Bayangan",
        level = 5,
        maxHp = 220,
        attack = 17,
        speed = 112f,
        aggroRange = 250f,
        goldMin = 42,
        goldMax = 65,
        xpReward = 56L,
        primaryDropId = "shadow_pelt",
        bonusDropId = "hardwood",
        bodyHex = 0xFF3E4459,
        accentHex = 0xFFA77BFF,
        biomeLabel = "Rimba Goblin"
    ),
    ANCIENT_SKELETON(
        id = "ancient_skeleton",
        displayName = "Tengkorak Penjaga",
        level = 6,
        maxHp = 270,
        attack = 21,
        speed = 86f,
        aggroRange = 230f,
        goldMin = 52,
        goldMax = 78,
        xpReward = 70L,
        primaryDropId = "ancient_bone",
        bonusDropId = "iron_ore",
        bodyHex = 0xFFE5DFD0,
        accentHex = 0xFF5AD6E8,
        biomeLabel = "Reruntuhan Golem"
    ),
    STONE_GOLEM(
        id = "stone_golem",
        displayName = "Golem Batu Kuno",
        level = 8,
        maxHp = 400,
        attack = 28,
        speed = 56f,
        aggroRange = 220f,
        goldMin = 85,
        goldMax = 125,
        xpReward = 105L,
        primaryDropId = "golem_core",
        bonusDropId = "gold_ore",
        bodyHex = 0xFF7B8591,
        accentHex = 0xFFF2C14E,
        biomeLabel = "Reruntuhan Golem"
    ),
    FLAME_WYVERN(
        id = "flame_wyvern",
        displayName = "Wyvern Api",
        level = 10,
        maxHp = 540,
        attack = 34,
        speed = 104f,
        aggroRange = 260f,
        goldMin = 120,
        goldMax = 175,
        xpReward = 150L,
        primaryDropId = "dragon_scale",
        bonusDropId = "crystal",
        bodyHex = 0xFFC93B2B,
        accentHex = 0xFFFFB74D,
        biomeLabel = "Kawah Naga"
    );

    val bodyColor: Color get() = Color(bodyHex)
    val accentColor: Color get() = Color(accentHex)
}

data class RaidBossDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val tier: Int,
    val recommendedLevel: Int,
    val maxHp: Long,
    val attackDamage: Int,
    val rewardGold: Long,
    val rewardXp: Long,
    val rewardItems: Map<String, Int>,
    val primaryHex: Long,
    val glowHex: Long
)

data class MapLandmarkDef(
    val id: String,
    val name: String,
    val subtitle: String,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long,
    val category: String // "SAFE", "RESOURCE", "HUNT", "RAID"
)

object CombatCatalog {

    val raidBosses: List<RaidBossDef> = listOf(
        RaidBossDef(
            id = "golem_titan",
            name = "Titan Kristal Aether",
            subtitle = "Penjaga Gerbang Kuno • Tier I",
            tier = 1,
            recommendedLevel = 3,
            maxHp = 2600L,
            attackDamage = 24,
            rewardGold = 450L,
            rewardXp = 220L,
            rewardItems = mapOf("golem_core" to 3, "crystal" to 2, "health_potion" to 2),
            primaryHex = 0xFF6B85A8,
            glowHex = 0xFF64E3FF
        ),
        RaidBossDef(
            id = "ignis_dragon",
            name = "Raja Naga Ignis",
            subtitle = "Penguasa Kawah Magma • Tier II",
            tier = 2,
            recommendedLevel = 6,
            maxHp = 5500L,
            attackDamage = 36,
            rewardGold = 950L,
            rewardXp = 440L,
            rewardItems = mapOf("dragon_scale" to 4, "crystal" to 4, "boss_relic" to 1),
            primaryHex = 0xFFD83C2E,
            glowHex = 0xFFFFB74D
        ),
        RaidBossDef(
            id = "abyssal_kronos",
            name = "Maharaja Abyssal Kronos",
            subtitle = "Dewa Bayangan Legendaris • Tier III",
            tier = 3,
            recommendedLevel = 10,
            maxHp = 10000L,
            attackDamage = 48,
            rewardGold = 1850L,
            rewardXp = 850L,
            rewardItems = mapOf("dragon_scale" to 6, "crystal" to 6, "boss_relic" to 2, "royal_feast" to 2),
            primaryHex = 0xFF5D2D96,
            glowHex = 0xFFFF5CA8
        )
    )

    val raidBossById: Map<String, RaidBossDef> = raidBosses.associateBy { it.id }

    fun swordName(level: Int): String = when (level) {
        1 -> "Pedang Besi Perintis"
        2 -> "Pedang Baja Ksatria"
        3 -> "Pedang Kristal Aether"
        4 -> "Pedang Sisik Naga"
        else -> "Pedang Maharaja Agung"
    }

    fun basePlayerAttack(level: Long, swordLevel: Long, powerScore: Long): Int {
        val swordBonus = swordLevel.toInt() * 14
        val levelBonus = level.toInt() * 4
        val prestigeBonus = (powerScore / 600L).toInt().coerceAtMost(28)
        return 16 + swordBonus + levelBonus + prestigeBonus
    }

    fun maxPlayerHp(level: Long, swordLevel: Long): Int {
        return 100 + level.toInt() * 16 + (swordLevel.toInt() - 1) * 18
    }

    val landmarks: List<MapLandmarkDef> = listOf(
        MapLandmarkDef("house", "Kawasan Rumahmu", "Upgrade rumah & bangunan", 1020f, 445f, 0xFFF2C14E, "SAFE"),
        MapLandmarkDef("plaza", "Alun-Alun Desa", "NPC, Pasar Trade & Tugu", 1180f, 785f, 0xFF3CCB7F, "SAFE"),
        MapLandmarkDef("farm", "Lahan Pertanian", "8 petak kebun & benih", 470f, 620f, 0xFF8FD95B, "RESOURCE"),
        MapLandmarkDef("pasture", "Padang Peternakan", "Kandang ayam, domba & rusa", 480f, 1080f, 0xFFE8A45C, "RESOURCE"),
        MapLandmarkDef("forest", "Hutan Rimba", "Tebang Pinus, Ek & Jati", 400f, 260f, 0xFF2D8A52, "RESOURCE"),
        MapLandmarkDef("quarry", "Tambang Kristal", "Tambang Besi, Emas & Kristal", 1740f, 300f, 0xFF9EB4C8, "RESOURCE"),
        MapLandmarkDef("lake", "Danau & Dermaga", "Spot memancing ikan langka", 1630f, 985f, 0xFF3BB8D8, "RESOURCE"),
        MapLandmarkDef("goblin_wilds", "Rimba Goblin", "Hunt Slime, Goblin & Serigala (Lv.1-5)", 2680f, 560f, 0xFF47C983, "HUNT"),
        MapLandmarkDef("golem_ruins", "Reruntuhan Golem", "Hunt Tengkorak & Golem Batu (Lv.6-8)", 920f, 1860f, 0xFFD99848, "HUNT"),
        MapLandmarkDef("dragon_crater", "Kawah Naga (Raid Bos)", "Arena Bos Raid & Wyvern Api (Lv.10+)", 2650f, 1820f, 0xFFE85D5D, "RAID")
    )
}
