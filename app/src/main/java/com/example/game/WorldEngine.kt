package com.example.game

import com.example.data.GameCatalog
import com.example.data.MonsterSpecies
import com.example.data.NpcDef
import kotlin.math.hypot

object WorldBounds {
    // Expanded 3600 x 2400 Open World Map!
    const val WIDTH = 3600f
    const val HEIGHT = 2400f

    // Player Home Center (Safe Valley North)
    const val HOUSE_X = 1020f
    const val HOUSE_Y = 345f

    // Expanded Grand Village Plaza Landmarks & Interactive Kiosks (Generously Spaced!)
    const val RANK_MONUMENT_X = 930f
    const val RANK_MONUMENT_Y = 825f

    const val QUEST_BOARD_X = 960f
    const val QUEST_BOARD_Y = 610f

    const val WEAPON_STALL_X = 1240f
    const val WEAPON_STALL_Y = 600f

    const val SEED_STALL_X = 1540f
    const val SEED_STALL_Y = 600f

    const val TRADE_BOARD_X = 1240f
    const val TRADE_BOARD_Y = 1055f

    const val MAGIC_STALL_X = 1520f
    const val MAGIC_STALL_Y = 1045f

    // Fishing Pier Tip
    const val PIER_X = 1715f
    const val PIER_Y = 985f

    // Pasture Fence Rectangle
    const val PASTURE_LEFT = 220f
    const val PASTURE_TOP = 930f
    const val PASTURE_RIGHT = 740f
    const val PASTURE_BOTTOM = 1230f

    // Lake Elliptical Area (approximate collision blocker except pier)
    const val LAKE_CENTER_X = 1850f
    const val LAKE_CENTER_Y = 1090f
    const val LAKE_RADIUS_X = 320f
    const val LAKE_RADIUS_Y = 240f

    // Dragon Crater Raid Boss Arena (South-East Volcanic Frontier)
    const val RAID_ARENA_X = 2860f
    const val RAID_ARENA_Y = 1820f
    const val RAID_ARENA_RADIUS = 380f
    const val RAID_ALTAR_X = 2580f
    const val RAID_ALTAR_Y = 1820f
}

enum class ResourceNodeKind {
    PINE_TREE,
    OAK_TREE,
    IRONWOOD_TREE,
    STONE_ROCK,
    IRON_VEIN,
    GOLD_VEIN,
    CRYSTAL_VEIN
}

data class ResourceNode(
    val id: String,
    val kind: ResourceNodeKind,
    val x: Float,
    val y: Float,
    val hp: Int,
    val maxHp: Int,
    val respawnAtMs: Long = 0L,
    val shakeTimer: Float = 0f
) {
    val isTree: Boolean
        get() = kind == ResourceNodeKind.PINE_TREE ||
            kind == ResourceNodeKind.OAK_TREE ||
            kind == ResourceNodeKind.IRONWOOD_TREE

    val isDepleted: Boolean
        get() = hp <= 0

    val label: String
        get() = when (kind) {
            ResourceNodeKind.PINE_TREE -> "Pohon Pinus"
            ResourceNodeKind.OAK_TREE -> "Pohon Ek"
            ResourceNodeKind.IRONWOOD_TREE -> "Pohon Jati Langka"
            ResourceNodeKind.STONE_ROCK -> "Batu Granit"
            ResourceNodeKind.IRON_VEIN -> "Urat Bijih Besi"
            ResourceNodeKind.GOLD_VEIN -> "Urat Bijih Emas"
            ResourceNodeKind.CRYSTAL_VEIN -> "Kristal Aether"
        }
}

data class WorldMonster(
    val id: String,
    val species: MonsterSpecies,
    val homeX: Float,
    val homeY: Float,
    val x: Float,
    val y: Float,
    val patrolTargetX: Float,
    val patrolTargetY: Float,
    val hp: Int,
    val maxHp: Int,
    val facingRight: Boolean = true,
    val respawnAtMs: Long = 0L,
    val hitFlashTimer: Float = 0f,
    val attackCooldown: Float = 0f,
    val windupTimer: Float = 0f
) {
    val isAlive: Boolean get() = hp > 0
}

data class WaypointTarget(
    val label: String,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long
)

data class FarmPlotCoord(
    val plotIndex: Int,
    val x: Float,
    val y: Float
)

data class AnimalWorldPos(
    val animalId: String,
    val animalType: String,
    val name: String,
    val x: Float,
    val y: Float,
    val targetX: Float,
    val targetY: Float,
    val facingRight: Boolean = true
)

data class FloatingPopup(
    val id: Long,
    val text: String,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long,
    val ageSeconds: Float = 0f
)

data class FishingMinigameState(
    val active: Boolean = false,
    val waitRemainingSec: Float = 0f,
    val totalWaitSec: Float = 5f,
    val cursorPos: Float = 0.1f,
    val cursorDir: Float = 1f,
    val zoneStart: Float = 0.36f,
    val zoneWidth: Float = 0.28f,
    val speed: Float = 1.05f,
    val targetFishId: String = "tilapia"
) {
    val isWaitingForBite: Boolean get() = active && waitRemainingSec > 0f
}

sealed interface NearbyTarget {
    val label: String
    val actionVerb: String
    val worldX: Float
    val worldY: Float

    data class Monster(val monster: WorldMonster) : NearbyTarget {
        override val label = "${monster.species.displayName} Lv.${monster.species.level}"
        override val actionVerb = "Serang!"
        override val worldX = monster.x
        override val worldY = monster.y
    }

    data class RaidBoss(
        val raidId: String,
        val bossName: String,
        val currentHp: Long,
        val maxHp: Long,
        override val worldX: Float = WorldBounds.RAID_ARENA_X,
        override val worldY: Float = WorldBounds.RAID_ARENA_Y
    ) : NearbyTarget {
        override val label = "BOS RAID: $bossName"
        override val actionVerb = "SERANG!"
    }

    data class RaidAltar(
        override val worldX: Float = WorldBounds.RAID_ALTAR_X,
        override val worldY: Float = WorldBounds.RAID_ALTAR_Y
    ) : NearbyTarget {
        override val label = "Altar Raid Bos"
        override val actionVerb = "Raid Bos"
    }

    data class TreeNode(val node: ResourceNode) : NearbyTarget {
        override val label = node.label
        override val actionVerb = "Tebang"
        override val worldX = node.x
        override val worldY = node.y
    }

    data class MineNode(val node: ResourceNode) : NearbyTarget {
        override val label = node.label
        override val actionVerb = "Tambang"
        override val worldX = node.x
        override val worldY = node.y
    }

    data class FarmPlot(val plotIndex: Int, val stage: Int, val watered: Boolean, override val worldX: Float, override val worldY: Float) : NearbyTarget {
        override val label = when (stage) {
            0 -> "Lahan Kosong"
            3 -> "Panen Siap!"
            else -> if (watered) "Tumbuh Cepat" else "Tanaman"
        }
        override val actionVerb = when (stage) {
            0 -> "Tanam"
            3 -> "Panen"
            else -> if (watered) "Rawat" else "Siram"
        }
    }

    data class Animal(val animalId: String, val animalName: String, val ready: Boolean, override val worldX: Float, override val worldY: Float) : NearbyTarget {
        override val label = animalName
        override val actionVerb = if (ready) "Ambil Hasil" else "Elus Ternak"
    }

    data class FishingPier(override val worldX: Float = WorldBounds.PIER_X, override val worldY: Float = WorldBounds.PIER_Y) : NearbyTarget {
        override val label = "Dermaga Danau"
        override val actionVerb = "Pancing"
    }

    data class HousePortal(val currentLevel: Int, override val worldX: Float = WorldBounds.HOUSE_X, override val worldY: Float = WorldBounds.HOUSE_Y + 60f) : NearbyTarget {
        override val label = "Rumah Lv.$currentLevel"
        override val actionVerb = "Bangun"
    }

    data class Villager(val npc: NpcDef) : NearbyTarget {
        override val label = npc.name
        override val actionVerb = "Bicara"
        override val worldX = npc.worldX
        override val worldY = npc.worldY
    }

    data class TradeBoard(override val worldX: Float = WorldBounds.TRADE_BOARD_X, override val worldY: Float = WorldBounds.TRADE_BOARD_Y) : NearbyTarget {
        override val label = "Pasar Trade"
        override val actionVerb = "Trade"
    }

    data class WeaponStall(override val worldX: Float = WorldBounds.WEAPON_STALL_X, override val worldY: Float = WorldBounds.WEAPON_STALL_Y) : NearbyTarget {
        override val label = "Kios Senjata ∞"
        override val actionVerb = "Senjata"
    }

    data class SeedStall(override val worldX: Float = WorldBounds.SEED_STALL_X, override val worldY: Float = WorldBounds.SEED_STALL_Y) : NearbyTarget {
        override val label = "Kios Benih ∞"
        override val actionVerb = "Benih"
    }

    data class MagicStall(override val worldX: Float = WorldBounds.MAGIC_STALL_X, override val worldY: Float = WorldBounds.MAGIC_STALL_Y) : NearbyTarget {
        override val label = "Kios Ramuan ∞"
        override val actionVerb = "Ramuan"
    }

    data class QuestBoard(override val worldX: Float = WorldBounds.QUEST_BOARD_X, override val worldY: Float = WorldBounds.QUEST_BOARD_Y) : NearbyTarget {
        override val label = "Papan Misi"
        override val actionVerb = "Misi"
    }

    data class RankMonument(override val worldX: Float = WorldBounds.RANK_MONUMENT_X, override val worldY: Float = WorldBounds.RANK_MONUMENT_Y) : NearbyTarget {
        override val label = "Tugu Penguasa"
        override val actionVerb = "Peringkat"
    }
}

object WorldLayout {
    val farmPlotCoords: List<FarmPlotCoord> = listOf(
        FarmPlotCoord(0, 310f, 560f),
        FarmPlotCoord(1, 415f, 560f),
        FarmPlotCoord(2, 520f, 560f),
        FarmPlotCoord(3, 625f, 560f),
        FarmPlotCoord(4, 310f, 680f),
        FarmPlotCoord(5, 415f, 680f),
        FarmPlotCoord(6, 520f, 680f),
        FarmPlotCoord(7, 625f, 680f)
    )

    fun createInitialNodes(): List<ResourceNode> = listOf(
        // Forest (North-West) — Higher HP scaled by tree tier (auto-chop supported!)
        ResourceNode("t1", ResourceNodeKind.PINE_TREE, 195f, 185f, 8, 8),
        ResourceNode("t2", ResourceNodeKind.PINE_TREE, 325f, 155f, 8, 8),
        ResourceNode("t3", ResourceNodeKind.OAK_TREE, 470f, 200f, 12, 12),
        ResourceNode("t4", ResourceNodeKind.PINE_TREE, 215f, 315f, 8, 8),
        ResourceNode("t5", ResourceNodeKind.OAK_TREE, 375f, 295f, 12, 12),
        ResourceNode("t6", ResourceNodeKind.IRONWOOD_TREE, 555f, 290f, 16, 16),
        ResourceNode("t7", ResourceNodeKind.PINE_TREE, 170f, 435f, 8, 8),
        ResourceNode("t8", ResourceNodeKind.IRONWOOD_TREE, 580f, 155f, 16, 16),
        ResourceNode("t9", ResourceNodeKind.OAK_TREE, 710f, 190f, 12, 12),

        // Crystal Quarry (North-East Valley) — Higher HP scaled by ore tier (auto-mine supported!)
        ResourceNode("m1", ResourceNodeKind.STONE_ROCK, 1485f, 205f, 8, 8),
        ResourceNode("m2", ResourceNodeKind.STONE_ROCK, 1630f, 175f, 8, 8),
        ResourceNode("m3", ResourceNodeKind.IRON_VEIN, 1795f, 210f, 12, 12),
        ResourceNode("m4", ResourceNodeKind.STONE_ROCK, 1530f, 345f, 8, 8),
        ResourceNode("m5", ResourceNodeKind.IRON_VEIN, 1690f, 325f, 12, 12),
        ResourceNode("m6", ResourceNodeKind.GOLD_VEIN, 1860f, 340f, 16, 16),
        ResourceNode("m7", ResourceNodeKind.GOLD_VEIN, 1980f, 230f, 16, 16),
        ResourceNode("m8", ResourceNodeKind.CRYSTAL_VEIN, 1975f, 405f, 22, 22),
        ResourceNode("m9", ResourceNodeKind.CRYSTAL_VEIN, 1780f, 475f, 22, 22),

        // Expanded Frontier Rich Nodes (Rimba Goblin & Reruntuhan Golem)
        ResourceNode("ft1", ResourceNodeKind.IRONWOOD_TREE, 2380f, 240f, 16, 16),
        ResourceNode("ft2", ResourceNodeKind.IRONWOOD_TREE, 3180f, 290f, 16, 16),
        ResourceNode("ft3", ResourceNodeKind.OAK_TREE, 3360f, 760f, 12, 12),
        ResourceNode("fm1", ResourceNodeKind.GOLD_VEIN, 360f, 1650f, 16, 16),
        ResourceNode("fm2", ResourceNodeKind.CRYSTAL_VEIN, 450f, 2140f, 22, 22),
        ResourceNode("fm3", ResourceNodeKind.GOLD_VEIN, 1520f, 2180f, 16, 16),
        ResourceNode("fm4", ResourceNodeKind.CRYSTAL_VEIN, 2260f, 2180f, 22, 22)
    )

    fun createInitialMonsters(): List<WorldMonster> {
        fun spawn(id: String, sp: MonsterSpecies, x: Float, y: Float) = WorldMonster(
            id = id,
            species = sp,
            homeX = x,
            homeY = y,
            x = x,
            y = y,
            patrolTargetX = x,
            patrolTargetY = y,
            hp = sp.maxHp,
            maxHp = sp.maxHp
        )
        return listOf(
            // Rimba Goblin (East Frontier — Lv.1 to Lv.5)
            spawn("mon_slime_1", MonsterSpecies.FOREST_SLIME, 2440f, 460f),
            spawn("mon_slime_2", MonsterSpecies.FOREST_SLIME, 2560f, 760f),
            spawn("mon_slime_3", MonsterSpecies.FOREST_SLIME, 2740f, 340f),
            spawn("mon_goblin_1", MonsterSpecies.GOBLIN_RAIDER, 2860f, 620f),
            spawn("mon_goblin_2", MonsterSpecies.GOBLIN_RAIDER, 3040f, 460f),
            spawn("mon_goblin_3", MonsterSpecies.GOBLIN_RAIDER, 2920f, 890f),
            spawn("mon_wolf_1", MonsterSpecies.SHADOW_WOLF, 3260f, 560f),
            spawn("mon_wolf_2", MonsterSpecies.SHADOW_WOLF, 3310f, 920f),

            // Reruntuhan Golem (South-West Frontier — Lv.6 to Lv.8)
            spawn("mon_skel_1", MonsterSpecies.ANCIENT_SKELETON, 640f, 1680f),
            spawn("mon_skel_2", MonsterSpecies.ANCIENT_SKELETON, 1080f, 1620f),
            spawn("mon_skel_3", MonsterSpecies.ANCIENT_SKELETON, 1380f, 1840f),
            spawn("mon_golem_1", MonsterSpecies.STONE_GOLEM, 760f, 2060f),
            spawn("mon_golem_2", MonsterSpecies.STONE_GOLEM, 1210f, 2090f),

            // Kawah Naga Outskirts (South-East Volcanic Frontier — Lv.10)
            spawn("mon_wyvern_1", MonsterSpecies.FLAME_WYVERN, 2320f, 1520f),
            spawn("mon_wyvern_2", MonsterSpecies.FLAME_WYVERN, 3260f, 1480f),
            spawn("mon_wyvern_3", MonsterSpecies.FLAME_WYVERN, 3240f, 2140f)
        )
    }

    fun zoneNameFor(x: Float, y: Float): String = when {
        x >= 2180f && y < 1200f -> "Rimba Goblin (Hunt)"
        x < 1900f && y >= 1380f -> "Reruntuhan Golem (Hunt)"
        x >= 1900f && y >= 1200f -> "Kawah Naga (Raid Bos)"
        x < 760f && y < 480f -> "Hutan Rimba"
        x >= 1400f && y < 560f -> "Tambang Kristal"
        x < 760f && y in 480f..840f -> "Lahan Pertanian"
        x < 820f && y > 840f -> "Padang Peternakan"
        x > 1470f && y > 820f -> "Danau & Dermaga"
        x in 760f..1400f && y < 560f -> "Kawasan Rumahmu"
        else -> "Alun-Alun Desa"
    }

    fun isCombatZone(x: Float, y: Float): Boolean {
        return (x >= 2180f && y < 1200f) || y >= 1380f || (x >= 1900f && y >= 1200f)
    }

    fun isBlockedByLake(x: Float, y: Float): Boolean {
        // Allow walking cleanly onto the wooden pier
        if (x in 1560f..1755f && y in 945f..1025f) return false
        val dx = (x - WorldBounds.LAKE_CENTER_X) / WorldBounds.LAKE_RADIUS_X
        val dy = (y - WorldBounds.LAKE_CENTER_Y) / WorldBounds.LAKE_RADIUS_Y
        return (dx * dx + dy * dy) < 0.88f
    }

    private fun hitBox(x: Float, y: Float, cx: Float, minY: Float, halfW: Float, maxY: Float): Boolean =
        x >= cx - halfW && x <= cx + halfW && y >= minY && y <= maxY

    private fun hitCircle(x: Float, y: Float, cx: Float, cy: Float, r: Float): Boolean {
        val dx = x - cx
        val dy = y - cy
        return (dx * dx + dy * dy) < (r * r)
    }

    /**
     * Zero-allocation solid collision check for Lake, Buildings, Kiosks, Landmarks,
     * Built Estate Structures, and Non-Depleted Trees/Rocks.
     * Colliders are tightly fitted to grounded bases so Y-depth sorting behind roofs/canopies
     * still feels natural and all interaction targets remain easily reachable!
     */
    fun isBlockedByWorld(
        x: Float,
        y: Float,
        nodes: List<ResourceNode>,
        builtStructures: List<String>
    ): Boolean {
        if (isBlockedByLake(x, y)) return true

        // 1. Player House & Pasture Barn / Trough
        if (hitBox(x, y, WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y - 12f, 62f, WorldBounds.HOUSE_Y + 52f)) return true
        if (hitBox(x, y, 310f, 982f, 56f, 1038f)) return true
        if (hitBox(x, y, 495f, 952f, 34f, 982f)) return true

        // 2. Expanded Village Plaza Kiosks & Landmarks
        if (hitBox(x, y, WorldBounds.WEAPON_STALL_X, WorldBounds.WEAPON_STALL_Y - 22f, 54f, WorldBounds.WEAPON_STALL_Y + 32f)) return true
        if (hitBox(x, y, WorldBounds.SEED_STALL_X, WorldBounds.SEED_STALL_Y - 22f, 54f, WorldBounds.SEED_STALL_Y + 32f)) return true
        if (hitBox(x, y, WorldBounds.MAGIC_STALL_X, WorldBounds.MAGIC_STALL_Y - 22f, 54f, WorldBounds.MAGIC_STALL_Y + 32f)) return true
        if (hitBox(x, y, WorldBounds.TRADE_BOARD_X, WorldBounds.TRADE_BOARD_Y - 22f, 54f, WorldBounds.TRADE_BOARD_Y + 32f)) return true
        if (hitBox(x, y, WorldBounds.QUEST_BOARD_X, WorldBounds.QUEST_BOARD_Y - 10f, 38f, WorldBounds.QUEST_BOARD_Y + 26f)) return true
        if (hitBox(x, y, WorldBounds.RANK_MONUMENT_X, WorldBounds.RANK_MONUMENT_Y - 16f, 38f, WorldBounds.RANK_MONUMENT_Y + 28f)) return true
        if (hitCircle(x, y, 1240f, 822f, 36f)) return true // Village Stone Well
        if (hitBox(x, y, 975f, 1038f, 54f, 1078f)) return true // Caravan Wagon
        if (hitBox(x, y, 1375f, 1054f, 34f, 1086f)) return true // Produce Crates

        // 3. Crystal Quarry Mine Entrance & Crate + Raid Candi Altar
        if (hitBox(x, y, 1760f, 122f, 64f, 182f)) return true
        if (hitBox(x, y, 1655f, 200f, 26f, 228f)) return true
        if (hitBox(x, y, WorldBounds.RAID_ALTAR_X, WorldBounds.RAID_ALTAR_Y - 22f, 52f, WorldBounds.RAID_ALTAR_Y + 26f)) return true

        // 4. Built Estate Structures (only solid once built!)
        if (builtStructures.isNotEmpty()) {
            for (i in GameCatalog.structures.indices) {
                val st = GameCatalog.structures[i]
                if (builtStructures.contains(st.id)) {
                    if (hitBox(x, y, st.worldX, st.worldY - 14f, 44f, st.worldY + 30f)) return true
                }
            }
        }

        // 5. Non-depleted Resource Nodes (Trees & Ore Rocks — walkable once chopped/mined!)
        for (i in nodes.indices) {
            val n = nodes[i]
            if (n.isDepleted) continue
            val r = if (n.isTree) 25f else 28f
            if (hitCircle(x, y, n.x, n.y + 8f, r)) return true
        }

        return false
    }

    fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float = hypot(x2 - x1, y2 - y1)
}
