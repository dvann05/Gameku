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

object EstateBounds {
    const val WIDTH = 2200f
    const val HEIGHT = 1600f
    const val HOUSE_X = 1100f
    const val HOUSE_Y = 390f
    const val NPC_X = 1290f
    const val NPC_Y = 510f
    const val EXIT_GATE_X = 1100f
    const val EXIT_GATE_Y = 1485f
    const val SPAWN_X = 1100f
    const val SPAWN_Y = 1350f
    const val PEN_HALF_W = 200f
    const val PEN_HALF_H = 135f
    const val PLOT_HALF_SIZE = 40f
    const val FARM_GRID_SIZE = 80f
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

enum class AnimalFacing { UP, DOWN, LEFT, RIGHT }

data class AnimalWorldPos(
    val animalId: String,
    val animalType: String,
    val name: String,
    val x: Float,
    val y: Float,
    val targetX: Float,
    val targetY: Float,
    val facingRight: Boolean = true,
    val facingDir: AnimalFacing = AnimalFacing.RIGHT,
    val isMoving: Boolean = false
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

    data class EstateGate(val unlocked: Boolean, override val worldX: Float = WorldBounds.HOUSE_X, override val worldY: Float = WorldBounds.HOUSE_Y + 60f) : NearbyTarget {
        override val label = if (unlocked) "Gerbang Wilayahku" else "Beli Wilayahku (Lv.10)"
        override val actionVerb = if (unlocked) "Masuk" else "Beli"
    }

    data class EstateExitGate(override val worldX: Float = EstateBounds.EXIT_GATE_X, override val worldY: Float = EstateBounds.EXIT_GATE_Y) : NearbyTarget {
        override val label = "Keluar ke Lembah Agung"
        override val actionVerb = "Keluar"
    }

    data class EstateHouse(val currentLevel: Int, override val worldX: Float = EstateBounds.HOUSE_X, override val worldY: Float = EstateBounds.HOUSE_Y + 60f) : NearbyTarget {
        override val label = "Rumah Lv.$currentLevel"
        override val actionVerb = "Upgrade"
    }

    data class EstateSteward(val npc: NpcDef = GameCatalog.estateNpc) : NearbyTarget {
        override val label = npc.name
        override val actionVerb = "Toko Wilayah"
        override val worldX = npc.worldX
        override val worldY = npc.worldY
    }

    data class PlaceEstateItem(
        val itemId: String,
        val canPlace: Boolean,
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        override val label = when {
            !canPlace -> "Area Terhalang!"
            itemId == "pasture_pen_item" -> "Taruh Kandang"
            else -> "Taruh Tanah"
        }
        override val actionVerb = if (itemId == "pasture_pen_item") "Taruh Kandang" else "Taruh Tanah"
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
        // 1. Hutan Rimba (North-West — tersebar alami)
        ResourceNode("t1", ResourceNodeKind.PINE_TREE, 165f, 165f, 8, 8),
        ResourceNode("t2", ResourceNodeKind.PINE_TREE, 340f, 145f, 8, 8),
        ResourceNode("t3", ResourceNodeKind.OAK_TREE, 520f, 175f, 12, 12),
        ResourceNode("t4", ResourceNodeKind.PINE_TREE, 195f, 325f, 8, 8),
        ResourceNode("t5", ResourceNodeKind.OAK_TREE, 410f, 295f, 12, 12),
        ResourceNode("t6", ResourceNodeKind.IRONWOOD_TREE, 610f, 265f, 16, 16),
        ResourceNode("t7", ResourceNodeKind.PINE_TREE, 145f, 460f, 8, 8),
        ResourceNode("t8", ResourceNodeKind.IRONWOOD_TREE, 695f, 155f, 16, 16),
        ResourceNode("t9", ResourceNodeKind.OAK_TREE, 765f, 250f, 12, 12),
        // 2. Pinggiran Barat & Selatan Ladang/Peternakan
        ResourceNode("t10", ResourceNodeKind.PINE_TREE, 130f, 640f, 8, 8),
        ResourceNode("t11", ResourceNodeKind.OAK_TREE, 140f, 845f, 12, 12),
        ResourceNode("t12", ResourceNodeKind.PINE_TREE, 145f, 1080f, 8, 8),
        ResourceNode("t13", ResourceNodeKind.OAK_TREE, 180f, 1345f, 12, 12),
        ResourceNode("t14", ResourceNodeKind.PINE_TREE, 465f, 1365f, 8, 8),
        ResourceNode("t15", ResourceNodeKind.OAK_TREE, 865f, 1310f, 12, 12),
        ResourceNode("t16", ResourceNodeKind.PINE_TREE, 1185f, 1295f, 8, 8),
        ResourceNode("t17", ResourceNodeKind.OAK_TREE, 1445f, 1315f, 12, 12),
        // 3. Perbukitan Utara & Sekitar Danau
        ResourceNode("t18", ResourceNodeKind.PINE_TREE, 865f, 150f, 8, 8),
        ResourceNode("t19", ResourceNodeKind.OAK_TREE, 1245f, 155f, 12, 12),
        ResourceNode("t20", ResourceNodeKind.PINE_TREE, 1365f, 440f, 8, 8),
        ResourceNode("t21", ResourceNodeKind.OAK_TREE, 1685f, 645f, 12, 12),
        ResourceNode("t22", ResourceNodeKind.PINE_TREE, 1985f, 675f, 8, 8),
        ResourceNode("t23", ResourceNodeKind.OAK_TREE, 2195f, 945f, 12, 12),
        // 4. Rimba Goblin (Timur — tersebar luas di zona buruan)
        ResourceNode("ft1", ResourceNodeKind.IRONWOOD_TREE, 2340f, 220f, 16, 16),
        ResourceNode("ft2", ResourceNodeKind.OAK_TREE, 2610f, 195f, 12, 12),
        ResourceNode("ft3", ResourceNodeKind.PINE_TREE, 2940f, 240f, 8, 8),
        ResourceNode("ft4", ResourceNodeKind.IRONWOOD_TREE, 3260f, 250f, 16, 16),
        ResourceNode("ft5", ResourceNodeKind.OAK_TREE, 2320f, 640f, 12, 12),
        ResourceNode("ft6", ResourceNodeKind.PINE_TREE, 2720f, 540f, 8, 8),
        ResourceNode("ft7", ResourceNodeKind.IRONWOOD_TREE, 3140f, 695f, 16, 16),
        ResourceNode("ft8", ResourceNodeKind.OAK_TREE, 3410f, 780f, 12, 12),
        ResourceNode("ft9", ResourceNodeKind.IRONWOOD_TREE, 2650f, 1060f, 16, 16),
        ResourceNode("ft10", ResourceNodeKind.OAK_TREE, 3160f, 1110f, 12, 12),
        // 5. Selatan (Reruntuhan Golem & Pinggir Kawah Naga)
        ResourceNode("ft11", ResourceNodeKind.OAK_TREE, 290f, 1850f, 12, 12),
        ResourceNode("ft12", ResourceNodeKind.IRONWOOD_TREE, 940f, 1880f, 16, 16),
        ResourceNode("ft13", ResourceNodeKind.OAK_TREE, 1660f, 1680f, 12, 12),
        ResourceNode("ft14", ResourceNodeKind.IRONWOOD_TREE, 2140f, 1980f, 16, 16),

        // === BATU & URAT TAMBANG (Tersebar luas di Utara, Timur, Selatan & Kawah) ===
        // 1. Tebing Kristal (North-East)
        ResourceNode("m1", ResourceNodeKind.STONE_ROCK, 1465f, 195f, 8, 8),
        ResourceNode("m2", ResourceNodeKind.STONE_ROCK, 1615f, 165f, 8, 8),
        ResourceNode("m3", ResourceNodeKind.IRON_VEIN, 1920f, 180f, 12, 12),
        ResourceNode("m4", ResourceNodeKind.STONE_ROCK, 1525f, 345f, 8, 8),
        ResourceNode("m5", ResourceNodeKind.IRON_VEIN, 1715f, 330f, 12, 12),
        ResourceNode("m6", ResourceNodeKind.GOLD_VEIN, 1945f, 320f, 16, 16),
        ResourceNode("m7", ResourceNodeKind.GOLD_VEIN, 2120f, 225f, 16, 16),
        ResourceNode("m8", ResourceNodeKind.CRYSTAL_VEIN, 2065f, 435f, 22, 22),
        ResourceNode("m9", ResourceNodeKind.CRYSTAL_VEIN, 1795f, 485f, 22, 22),
        // 2. Batu Tersebar di Pinggiran Barat & Utara Hutan
        ResourceNode("m10", ResourceNodeKind.STONE_ROCK, 280f, 430f, 8, 8),
        ResourceNode("m11", ResourceNodeKind.IRON_VEIN, 515f, 385f, 12, 12),
        ResourceNode("m12", ResourceNodeKind.STONE_ROCK, 140f, 1220f, 8, 8),
        ResourceNode("m13", ResourceNodeKind.IRON_VEIN, 690f, 1340f, 12, 12),
        ResourceNode("m14", ResourceNodeKind.STONE_ROCK, 1310f, 1245f, 8, 8),
        ResourceNode("m15", ResourceNodeKind.IRON_VEIN, 1640f, 1365f, 12, 12),
        // 3. Rimba Goblin (Timur — batu, besi, emas tersebar)
        ResourceNode("fm1", ResourceNodeKind.STONE_ROCK, 2265f, 415f, 8, 8),
        ResourceNode("fm2", ResourceNodeKind.IRON_VEIN, 2540f, 365f, 12, 12),
        ResourceNode("fm3", ResourceNodeKind.GOLD_VEIN, 2890f, 380f, 16, 16),
        ResourceNode("fm4", ResourceNodeKind.IRON_VEIN, 3370f, 440f, 12, 12),
        ResourceNode("fm5", ResourceNodeKind.GOLD_VEIN, 2460f, 945f, 16, 16),
        ResourceNode("fm6", ResourceNodeKind.CRYSTAL_VEIN, 3420f, 1060f, 22, 22),
        // 4. Reruntuhan Golem (South-West — kaya besi, emas, kristal)
        ResourceNode("fm7", ResourceNodeKind.STONE_ROCK, 240f, 1580f, 8, 8),
        ResourceNode("fm8", ResourceNodeKind.GOLD_VEIN, 410f, 1670f, 16, 16),
        ResourceNode("fm9", ResourceNodeKind.IRON_VEIN, 860f, 1560f, 12, 12),
        ResourceNode("fm10", ResourceNodeKind.CRYSTAL_VEIN, 450f, 2140f, 22, 22),
        ResourceNode("fm11", ResourceNodeKind.GOLD_VEIN, 1020f, 2190f, 16, 16),
        ResourceNode("fm12", ResourceNodeKind.GOLD_VEIN, 1520f, 2160f, 16, 16),
        ResourceNode("fm13", ResourceNodeKind.CRYSTAL_VEIN, 1790f, 1940f, 22, 22),
        // 5. Kawah Naga Outskirts (South-East — urat emas & kristal langka)
        ResourceNode("fm14", ResourceNodeKind.CRYSTAL_VEIN, 2260f, 2180f, 22, 22),
        ResourceNode("fm15", ResourceNodeKind.GOLD_VEIN, 2420f, 1410f, 16, 16),
        ResourceNode("fm16", ResourceNodeKind.CRYSTAL_VEIN, 3390f, 1650f, 22, 22),
        ResourceNode("fm17", ResourceNodeKind.GOLD_VEIN, 3360f, 2220f, 16, 16)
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
        x < 820f && y in 480f..1350f -> "Padang Barat"
        x > 1470f && y > 820f -> "Danau & Dermaga"
        x in 760f..1400f && y < 560f -> "Gerbang Wilayahku"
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

        // 1. Estate Gate Building (Main World Entrance to Wilayahku)
        if (hitBox(x, y, WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y - 12f, 62f, WorldBounds.HOUSE_Y + 52f)) return true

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

    fun isBlockedInEstate(
        x: Float,
        y: Float,
        pens: List<com.example.data.PlacedPasturePen> = emptyList()
    ): Boolean {
        // Player House solid base inside Wilayahku
        if (hitBox(x, y, EstateBounds.HOUSE_X, EstateBounds.HOUSE_Y - 20f, 92f, EstateBounds.HOUSE_Y + 54f)) return true

        // Solid Chicken Coops & Wooden Fences for each placed Pasture Pen (Gate at bottom-center stays open; animals stay passable)
        for (pen in pens) {
            val left = pen.x - EstateBounds.PEN_HALF_W
            val right = pen.x + EstateBounds.PEN_HALF_W
            val top = pen.y - EstateBounds.PEN_HALF_H
            val bottom = pen.y + EstateBounds.PEN_HALF_H

            // Chicken Coop building solid footprint
            val bx = pen.x - 105f
            val by = pen.y - 24f
            if (hitBox(x, y, bx, by - 62f, 64f, by + 6f)) return true

            // Back fence (top edge)
            if (hitBox(x, y, pen.x, top - 8f, EstateBounds.PEN_HALF_W + 4f, top + 16f)) return true
            // Left fence
            if (hitBox(x, y, left + 8f, top, 14f, bottom)) return true
            // Right fence
            if (hitBox(x, y, right - 8f, top, 14f, bottom)) return true
            // Front fence (left & right of the open center gate: pen.x - 42..pen.x + 42)
            val gateHalfW = 42f
            val sideW = (EstateBounds.PEN_HALF_W - gateHalfW) / 2f
            if (hitBox(x, y, left + sideW, bottom - 10f, sideW + 2f, bottom + 12f)) return true
            if (hitBox(x, y, right - sideW, bottom - 10f, sideW + 2f, bottom + 12f)) return true
        }
        return false
    }

    fun canPlaceFarmPlot(
        tx: Float,
        ty: Float,
        plots: List<com.example.data.FarmPlotState>,
        pens: List<com.example.data.PlacedPasturePen>
    ): Boolean {
        if (tx < 120f || tx > EstateBounds.WIDTH - 120f || ty < 140f || ty > EstateBounds.HEIGHT - 190f) return false
        // Keep clear of House courtyard, Steward NPC, and Exit Gate
        if (tx in 910f..1290f && ty in 210f..565f) return false
        if (distance(tx, ty, EstateBounds.NPC_X, EstateBounds.NPC_Y) < 90f) return false
        if (distance(tx, ty, EstateBounds.EXIT_GATE_X, EstateBounds.EXIT_GATE_Y) < 130f) return false
        // Prevent overlap with existing farm plots
        for (p in plots) {
            if (kotlin.math.abs(tx - p.x) < 72f && kotlin.math.abs(ty - p.y) < 72f) return false
        }
        // Prevent overlap with existing pasture pens
        for (pen in pens) {
            if (kotlin.math.abs(tx - pen.x) < EstateBounds.PEN_HALF_W + 46f &&
                kotlin.math.abs(ty - pen.y) < EstateBounds.PEN_HALF_H + 46f
            ) return false
        }
        return true
    }

    fun canPlacePasturePen(
        tx: Float,
        ty: Float,
        plots: List<com.example.data.FarmPlotState>,
        pens: List<com.example.data.PlacedPasturePen>
    ): Boolean {
        if (tx < 235f || tx > EstateBounds.WIDTH - 235f || ty < 210f || ty > EstateBounds.HEIGHT - 250f) return false
        // Keep clear of House courtyard, Steward NPC, and Exit Gate
        if (tx in 820f..1380f && ty in 160f..615f) return false
        if (distance(tx, ty, EstateBounds.NPC_X, EstateBounds.NPC_Y) < 165f) return false
        if (distance(tx, ty, EstateBounds.EXIT_GATE_X, EstateBounds.EXIT_GATE_Y) < 190f) return false
        // Prevent overlap with existing farm plots
        for (p in plots) {
            if (kotlin.math.abs(tx - p.x) < EstateBounds.PEN_HALF_W + 46f &&
                kotlin.math.abs(ty - p.y) < EstateBounds.PEN_HALF_H + 46f
            ) return false
        }
        // Prevent overlap with existing pasture pens
        for (pen in pens) {
            if (kotlin.math.abs(tx - pen.x) < EstateBounds.PEN_HALF_W * 2f + 20f &&
                kotlin.math.abs(ty - pen.y) < EstateBounds.PEN_HALF_H * 2f + 20f
            ) return false
        }
        return true
    }

    fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float = hypot(x2 - x1, y2 - y1)
}
