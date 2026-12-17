package com.example.data

import androidx.compose.ui.graphics.Color

enum class ItemCategory(val label: String) {
    RESOURCE("Bahan"),
    SEED("Benih"),
    CROP("Panen"),
    LIVESTOCK("Ternak"),
    FISH("Ikan"),
    CONSUMABLE("Makanan")
}

data class GameItemDef(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val sellPrice: Int,
    val buyPrice: Int? = null,
    val energyRestore: Int = 0,
    val powerValue: Int = 1,
    val accentHex: Long,
    val description: String
) {
    val color: Color get() = Color(accentHex)
}

data class CropDef(
    val seedId: String,
    val harvestItemId: String,
    val name: String,
    val growthSeconds: Long,
    val yieldMin: Int,
    val yieldMax: Int,
    val xpReward: Int,
    val colorHex: Long
)

data class AnimalDef(
    val type: String,
    val name: String,
    val buyPrice: Int,
    val productItemId: String,
    val produceSeconds: Long,
    val powerBonus: Int,
    val xpReward: Int,
    val colorHex: Long
)

data class HouseTierDef(
    val level: Int,
    val name: String,
    val subtitle: String,
    val goldCost: Int,
    val resourceCosts: Map<String, Int>,
    val powerBonus: Int,
    val maxEnergyBonus: Int
)

data class StructureDef(
    val id: String,
    val name: String,
    val description: String,
    val goldCost: Int,
    val resourceCosts: Map<String, Int>,
    val powerBonus: Int,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long
)

data class CraftRecipe(
    val id: String,
    val outputItemId: String,
    val outputQty: Int,
    val ingredients: Map<String, Int>,
    val xpReward: Int
)

data class QuestDef(
    val id: String,
    val title: String,
    val description: String,
    val statKey: String,
    val target: Int,
    val goldReward: Int,
    val xpReward: Int,
    val powerBonus: Int,
    val itemReward: Pair<String, Int>? = null
)

data class NpcDef(
    val id: String,
    val name: String,
    val role: String,
    val worldX: Float,
    val worldY: Float,
    val cloakHex: Long,
    val greeting: String,
    val favoriteItemId: String,
    val tip: String
)

object GameCatalog {

    val items: List<GameItemDef> = listOf(
        // Resources (Chopping & Mining)
        GameItemDef("wood", "Kayu Pinus", ItemCategory.RESOURCE, 6, null, 0, 1, 0xFFB07846, "Bahan utama membangun rumah & kandang."),
        GameItemDef("hardwood", "Kayu Jati", ItemCategory.RESOURCE, 18, null, 0, 3, 0xFF7D4B28, "Kayu langka untuk vila dan benteng."),
        GameItemDef("stone", "Batu Granit", ItemCategory.RESOURCE, 8, null, 0, 1, 0xFF8E9AA3, "Pondasi kuat untuk rumah batu."),
        GameItemDef("iron_ore", "Bijih Besi", ItemCategory.RESOURCE, 22, null, 0, 4, 0xFF7FA6C9, "Untuk upgrade alat & bangunan kokoh."),
        GameItemDef("gold_ore", "Bijih Emas", ItemCategory.RESOURCE, 48, null, 0, 8, 0xFFF2C14E, "Logam mulia dari tebing tambang."),
        GameItemDef("crystal", "Kristal Aether", ItemCategory.RESOURCE, 95, null, 0, 16, 0xFFA77BFF, "Permata magis untuk Istana Agung."),

        // Seeds
        GameItemDef("wheat_seed", "Benih Gandum", ItemCategory.SEED, 4, 10, 0, 0, 0xFFE5C463, "Tumbuh cepat (15 dtk)."),
        GameItemDef("carrot_seed", "Benih Wortel", ItemCategory.SEED, 8, 22, 0, 0, 0xFFF08B3E, "Panen bernilai tinggi (25 dtk)."),
        GameItemDef("pumpkin_seed", "Benih Labu Emas", ItemCategory.SEED, 18, 45, 0, 0, 0xFFE8A52C, "Tanaman favorit bangsawan (40 dtk)."),

        // Crops
        GameItemDef("wheat", "Gandum Emas", ItemCategory.CROP, 20, null, 12, 1, 0xFFE8C85A, "Dapat dijual atau dimasak menjadi Roti."),
        GameItemDef("carrot", "Wortel Segar", ItemCategory.CROP, 42, null, 20, 2, 0xFFF27D32, "Renyah dan memulihkan energi."),
        GameItemDef("pumpkin", "Labu Emas", ItemCategory.CROP, 92, null, 35, 5, 0xFFF4A825, "Hasil panen premium bernilai besar."),

        // Livestock Products
        GameItemDef("egg", "Telur Kampung", ItemCategory.LIVESTOCK, 26, null, 18, 2, 0xFFF7EED2, "Dihasilkan ayam ternak."),
        GameItemDef("wool", "Wol Lembut", ItemCategory.LIVESTOCK, 48, null, 0, 4, 0xFFE6ECF2, "Komoditas populer di pasar pemain."),
        GameItemDef("milk", "Susu Murni", ItemCategory.LIVESTOCK, 64, null, 30, 5, 0xFFD9F1FA, "Minuman bergizi pemulih stamina."),
        GameItemDef("golden_horn", "Tanduk Emas", ItemCategory.LIVESTOCK, 150, null, 0, 18, 0xFFF7C948, "Relik langka dari Rusa Emas."),

        // Fish
        GameItemDef("tilapia", "Ikan Nila", ItemCategory.FISH, 28, null, 22, 2, 0xFF4FB3D9, "Ikan segar dari Danau Lembah."),
        GameItemDef("golden_koi", "Koi Emas", ItemCategory.FISH, 65, null, 35, 6, 0xFFF49C36, "Ikan keberuntungan bernilai tinggi."),
        GameItemDef("spark_eel", "Belut Kilat", ItemCategory.FISH, 95, null, 45, 9, 0xFF69D4F5, "Ikan eksotis pemulih energi besar."),
        GameItemDef("aether_carp", "Karper Aether", ItemCategory.FISH, 180, null, 60, 20, 0xFFB888FF, "Ikan legendaris yang sangat dicari."),

        // Consumables / Crafted
        GameItemDef("bread", "Roti Hangat", ItemCategory.CONSUMABLE, 45, 55, 55, 1, 0xFFD99448, "Memulihkan +55 Energi & +35 HP saat dimakan."),
        GameItemDef("royal_feast", "Jamuan Raja", ItemCategory.CONSUMABLE, 160, null, 100, 10, 0xFFE86C52, "Memulihkan 100% Energi & HP secara instan."),
        GameItemDef("health_potion", "Ramuan Kesehatan", ItemCategory.CONSUMABLE, 55, 75, 25, 3, 0xFFE85D5D, "Ramuan merah pemulih +90 HP saat berburu monster."),
        GameItemDef("hero_elixir", "Eliksir Pahlawan", ItemCategory.CONSUMABLE, 140, null, 60, 12, 0xFFA77BFF, "Memulihkan 100% HP & +60 Energi saat Raid Bos."),

        // Monster & Raid Boss Loot
        GameItemDef("slime_gel", "Gel Slime", ItemCategory.RESOURCE, 24, null, 0, 3, 0xFF4BE08A, "Tetesan kenyal Slime Rimba untuk bahan ramuan."),
        GameItemDef("goblin_fang", "Taring Goblin", ItemCategory.RESOURCE, 42, null, 0, 5, 0xFFE86A42, "Trofi buruan dari Goblin Penjarah."),
        GameItemDef("shadow_pelt", "Bulu Serigala Bayangan", ItemCategory.RESOURCE, 70, null, 0, 9, 0xFF7B6CE6, "Bulu mistis bernilai tinggi di Pasar Trade."),
        GameItemDef("ancient_bone", "Tulang Kuno", ItemCategory.RESOURCE, 82, null, 0, 11, 0xFFE5DFD0, "Peninggalan Reruntuhan Golem Kuno."),
        GameItemDef("golem_core", "Inti Golem", ItemCategory.RESOURCE, 135, null, 0, 18, 0xFFF2C14E, "Inti energi kuno dari Golem Batu & Titan."),
        GameItemDef("dragon_scale", "Sisik Naga Api", ItemCategory.RESOURCE, 210, null, 0, 28, 0xFFE85D5D, "Sisik legendaris dari Wyvern & Raja Naga Ignis."),
        GameItemDef("boss_relic", "Relik Raid Agung", ItemCategory.RESOURCE, 420, null, 0, 65, 0xFFFF5CA8, "Relik kebanggaan penakluk Bos Raid Kawah Naga!")
    )

    val itemById: Map<String, GameItemDef> = items.associateBy { it.id }

    val crops: List<CropDef> = listOf(
        CropDef("wheat_seed", "wheat", "Gandum Emas", 15L, 2, 3, 12, 0xFFE8C85A),
        CropDef("carrot_seed", "carrot", "Wortel Segar", 25L, 2, 3, 20, 0xFFF27D32),
        CropDef("pumpkin_seed", "pumpkin", "Labu Emas", 40L, 1, 2, 38, 0xFFF4A825)
    )

    val cropBySeedId: Map<String, CropDef> = crops.associateBy { it.seedId }

    val animals: List<AnimalDef> = listOf(
        AnimalDef("chicken", "Ayam Kampung", 85, "egg", 22L, 45, 12, 0xFFF7E5C8),
        AnimalDef("sheep", "Domba Lembah", 180, "wool", 32L, 95, 20, 0xFFE8EEF2),
        AnimalDef("cow", "Sapi Perah", 320, "milk", 42L, 160, 30, 0xFFD8B898),
        AnimalDef("golden_stag", "Rusa Emas", 680, "golden_horn", 60L, 380, 55, 0xFFF5C842)
    )

    val animalByType: Map<String, AnimalDef> = animals.associateBy { it.type }

    val houseTiers: List<HouseTierDef> = listOf(
        HouseTierDef(1, "Tenda Perintis", "Tempat berteduh awal di Lembah Agung", 0, emptyMap(), 100, 0),
        HouseTierDef(2, "Pondok Kayu", "Rumah kayu hangat dengan atap sirap", 120, mapOf("wood" to 14, "stone" to 6), 320, 0),
        HouseTierDef(3, "Rumah Batu Hangat", "Kokoh dengan perapian & teras luas", 320, mapOf("wood" to 22, "stone" to 18, "iron_ore" to 6), 720, 0),
        HouseTierDef(4, "Vila Bangsawan", "Vila dua lantai berlapis kayu jati", 680, mapOf("hardwood" to 14, "stone" to 26, "iron_ore" to 14, "gold_ore" to 5), 1450, 0),
        HouseTierDef(5, "Benteng Adipati", "Menara batu megah simbol kekuasaan", 1350, mapOf("hardwood" to 24, "stone" to 40, "iron_ore" to 24, "gold_ore" to 12, "crystal" to 4), 2800, 0),
        HouseTierDef(6, "Istana Agung", "Takhta tertinggi Penguasa Lembah Agung", 2600, mapOf("hardwood" to 36, "stone" to 55, "gold_ore" to 22, "crystal" to 12), 5500, 0)
    )

    val structures: List<StructureDef> = listOf(
        StructureDef("windmill", "Kincir Angin", "Mempercepat tumbuh panen +25% & +260 Kekuasaan", 220, mapOf("wood" to 16, "stone" to 10), 260, 745f, 380f, 0xFFE8C85A),
        StructureDef("forge", "Tungku Pandai Besi", "Bonus hasil tambang +1 & +420 Kekuasaan", 380, mapOf("stone" to 22, "iron_ore" to 10), 420, 1290f, 385f, 0xFFE07A52),
        StructureDef("watchtower", "Menara Pengawas", "Simbol wibawa wilayah & +680 Kekuasaan", 620, mapOf("hardwood" to 14, "stone" to 24, "iron_ore" to 10), 680, 1020f, 200f, 0xFF7FA6C9),
        StructureDef("monument", "Tugu Penguasa", "Monumen kristal abadi +1400 Kekuasaan", 1200, mapOf("stone" to 30, "gold_ore" to 12, "crystal" to 6), 1400, 1020f, 515f, 0xFFA77BFF)
    )

    val craftRecipes: List<CraftRecipe> = listOf(
        CraftRecipe("craft_bread", "bread", 2, mapOf("wheat" to 2), 14),
        CraftRecipe("craft_potion", "health_potion", 2, mapOf("slime_gel" to 2, "carrot" to 1), 22),
        CraftRecipe("craft_elixir", "hero_elixir", 1, mapOf("golem_core" to 1, "milk" to 1, "slime_gel" to 2), 45),
        CraftRecipe("craft_feast", "royal_feast", 1, mapOf("pumpkin" to 1, "milk" to 1, "tilapia" to 1), 35),
        CraftRecipe("craft_hardwood", "hardwood", 1, mapOf("wood" to 5), 10)
    )

    val quests: List<QuestDef> = listOf(
        QuestDef("q_chop_1", "Penebang Pertama", "Tebang pohon sebanyak 5 kali di Hutan Rimba.", "trees_chopped", 5, 80, 40, 40, "wheat_seed" to 3),
        QuestDef("q_mine_1", "Gali Tambang", "Tambang batu atau bijih sebanyak 5 kali di Tebing Kristal.", "ores_mined", 5, 100, 50, 50, "wood" to 6),
        QuestDef("q_hunt_1", "Pemburu Rimba", "Kalahkan 5 monster di Rimba Goblin atau Reruntuhan Golem.", "monsters_slain", 5, 180, 95, 120, "health_potion" to 3),
        QuestDef("q_farm_1", "Panen Perdana", "Panen hasil pertanian sebanyak 3 kali di Lahan Barat.", "crops_harvested", 3, 110, 55, 60, "carrot_seed" to 3),
        QuestDef("q_animal_1", "Peternak Ramah", "Kumpulkan hasil ternak sebanyak 3 kali di Padang Ternak.", "animals_collected", 3, 120, 60, 70, "bread" to 2),
        QuestDef("q_fish_1", "Pemancing Danau", "Tangkap 3 ikan dari Dermaga Danau Kristal.", "fish_caught", 3, 140, 70, 80, "pumpkin_seed" to 2),
        QuestDef("q_social_1", "Warga Bersahabat", "Sapa warga desa atau kirim pesan sosial sebanyak 3 kali.", "npc_chats", 3, 95, 45, 60, "bread" to 2),
        QuestDef("q_house_2", "Bangun Pondok Kayu", "Tingkatkan rumahmu ke Level 2 (Pondok Kayu).", "house_level", 2, 220, 120, 150, "iron_ore" to 4),
        QuestDef("q_trade_1", "Pedagang Lintas Desa", "Jual atau beli barang di Pasar Trade Pemain 1 kali.", "trades_done", 1, 200, 100, 140, "gold_ore" to 2),
        QuestDef("q_hunt_2", "Pembasmi Monster", "Kalahkan 20 monster buas di seluruh perbatasan.", "monsters_slain", 20, 460, 240, 320, "hero_elixir" to 2),
        QuestDef("q_raid_1", "Penakluk Bos Raid", "Ikut kalahkan dan klaim hadiah 1 Bos Raid di Kawah Naga!", "bosses_raided", 1, 650, 380, 520, "crystal" to 4),
        QuestDef("q_chop_2", "Master Rimba", "Tebang pohon sebanyak 20 kali.", "trees_chopped", 20, 260, 130, 180, "hardwood" to 6),
        QuestDef("q_mine_2", "Penakluk Kristal", "Tambang mineral sebanyak 20 kali.", "ores_mined", 20, 320, 160, 220, "crystal" to 2),
        QuestDef("q_house_4", "Vila Bangsawan", "Bangun rumah megah hingga Level 4.", "house_level", 4, 650, 350, 500, "crystal" to 4),
        QuestDef("q_house_6", "Penguasa Istana Agung", "Selesaikan pembangunan Istana Agung Level 6!", "house_level", 6, 1500, 900, 1200, null)
    )

    val npcs: List<NpcDef> = listOf(
        NpcDef("elder_arya", "Tetua Arya", "Tetua Desa", 1165f, 675f, 0xFF7B57B8, "Selamat datang di Lembah Agung! Gunakan Minimap di kanan atas untuk menjelajah desa, berburu monster, hingga Raid Bos!", "pumpkin", "Tap Minimap untuk membuka Peta Besar, pasang penanda arah, atau teleport cepat!"),
        NpcDef("smith_raka", "Raka", "Pandai Besi", 1360f, 640f, 0xFFD96B43, "Butuh pedang lebih tajam untuk menantang Raja Naga Ignis? Upgrade pedang dan alatmu di menu Bangun!", "iron_ore", "Pedang level tinggi meningkatkan serangan dasar & Jurus Aether secara drastis!"),
        NpcDef("merchant_sari", "Sari", "Pedagang Pasar", 1245f, 815f, 0xFF3CCB7F, "Benih segar, ternak unggul, dan Ramuan Kesehatan tersedia di lapakku!", "wool", "Jual sisik naga atau inti golem di Pasar Trade Pemain untuk meraup ribuan Emas!"),
        NpcDef("angler_laras", "Laras", "Master Nelayan", 1565f, 905f, 0xFF3BB8D8, "Danau sedang tenang hari ini. Cobalah memancing di ujung dermaga kayu!", "bread", "Saat bar ikan masuk zona hijau, tekan tombol A tepat waktu!"),
        NpcDef("commander_bima", "Komandan Bima", "Kapten Perbatasan", 2130f, 765f, 0xFFD84339, "Di timur terbentang Rimba Goblin, di selatan ada Reruntuhan Golem, dan jauh di tenggara ada Kawah Naga tempat Bos Raid!", "golem_core", "Bentuk Party bersama pemain lain agar serangan & hadiah berburu meningkat hingga +45%!")
    )

    fun toolUpgradeCost(currentLevel: Int): Pair<Int, Map<String, Int>>? {
        return when (currentLevel) {
            1 -> 90 to mapOf("wood" to 8, "stone" to 6)
            2 -> 210 to mapOf("wood" to 12, "iron_ore" to 6)
            3 -> 450 to mapOf("hardwood" to 8, "iron_ore" to 10, "gold_ore" to 4)
            4 -> 900 to mapOf("hardwood" to 14, "gold_ore" to 10, "crystal" to 4)
            else -> null
        }
    }

    fun sovereignTitle(powerScore: Long): String = when {
        powerScore >= 7500 -> "Maharaja Lembah Agung"
        powerScore >= 4500 -> "Penguasa Agung"
        powerScore >= 2400 -> "Adipati Utama"
        powerScore >= 1200 -> "Tuan Tanah"
        powerScore >= 500 -> "Pembangun Andal"
        else -> "Perintis Lembah"
    }

    fun xpForNextLevel(level: Long): Long = 60L + (level * 45L)
}
