package com.example.data

import androidx.compose.ui.graphics.Color

enum class ItemCategory(val label: String) {
    RESOURCE("Bahan"),
    SEED("Benih"),
    CROP("Panen"),
    WEAPON("Senjata"),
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

data class FoodBuffDef(
    val label: String,
    val atkBonusPercent: Int = 0,
    val speedBonusPercent: Int = 0,
    val defBonusPercent: Int = 0,
    val durationSec: Int = 180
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

        // Seeds (32 Unlimited Varieties — Minimal 1 Menit mulai Gandum, skala sesuai harga!)
        GameItemDef("wheat_seed", "Benih Gandum", ItemCategory.SEED, 4, 10, 0, 0, 0xFFE5C463, "Stok ∞ • Tumbuh 1 mnt (60 dtk)."),
        GameItemDef("carrot_seed", "Benih Wortel", ItemCategory.SEED, 8, 20, 0, 0, 0xFFF08B3E, "Stok ∞ • Tumbuh 1,5 mnt (95 dtk)."),
        GameItemDef("potato_seed", "Benih Kentang", ItemCategory.SEED, 7, 18, 0, 0, 0xFFC99D66, "Stok ∞ • Tumbuh 1,5 mnt (90 dtk)."),
        GameItemDef("cabbage_seed", "Benih Kubis", ItemCategory.SEED, 9, 24, 0, 0, 0xFF66BB6A, "Stok ∞ • Tumbuh 1,8 mnt (110 dtk)."),
        GameItemDef("tomato_seed", "Benih Tomat", ItemCategory.SEED, 10, 26, 0, 0, 0xFFE53935, "Stok ∞ • Tumbuh 2 mnt (120 dtk)."),
        GameItemDef("pumpkin_seed", "Benih Labu Emas", ItemCategory.SEED, 18, 45, 0, 0, 0xFFE8A52C, "Stok ∞ • Tumbuh 3,2 mnt (195 dtk)."),
        GameItemDef("corn_seed", "Benih Jagung", ItemCategory.SEED, 11, 28, 0, 0, 0xFFFDD835, "Stok ∞ • Tumbuh 2,2 mnt (130 dtk)."),
        GameItemDef("chili_seed", "Benih Cabai Merah", ItemCategory.SEED, 12, 30, 0, 0, 0xFFD84315, "Stok ∞ • Tumbuh 2,4 mnt (145 dtk)."),
        GameItemDef("eggplant_seed", "Benih Terong Ungu", ItemCategory.SEED, 13, 32, 0, 0, 0xFF8E24AA, "Stok ∞ • Tumbuh 2,5 mnt (150 dtk)."),
        GameItemDef("onion_seed", "Benih Bawang Merah", ItemCategory.SEED, 9, 22, 0, 0, 0xFFAB47BC, "Stok ∞ • Tumbuh 1,7 mnt (105 dtk)."),
        GameItemDef("garlic_seed", "Benih Bawang Putih", ItemCategory.SEED, 10, 25, 0, 0, 0xFFE0D7C6, "Stok ∞ • Tumbuh 1,9 mnt (115 dtk)."),
        GameItemDef("radish_seed", "Benih Lobak", ItemCategory.SEED, 8, 20, 0, 0, 0xFFEC407A, "Stok ∞ • Tumbuh 1,6 mnt (95 dtk)."),
        GameItemDef("lettuce_seed", "Benih Selada", ItemCategory.SEED, 7, 16, 0, 0, 0xFF81C784, "Stok ∞ • Tumbuh 1,3 mnt (80 dtk)."),
        GameItemDef("cucumber_seed", "Benih Timun", ItemCategory.SEED, 9, 22, 0, 0, 0xFF43A047, "Stok ∞ • Tumbuh 1,7 mnt (105 dtk)."),
        GameItemDef("broccoli_seed", "Benih Brokoli", ItemCategory.SEED, 14, 34, 0, 0, 0xFF2E7D32, "Stok ∞ • Tumbuh 2,7 mnt (160 dtk)."),
        GameItemDef("mushroom_seed", "Bibit Jamur Hutan", ItemCategory.SEED, 16, 40, 0, 0, 0xFFA1887F, "Stok ∞ • Tumbuh 3 mnt (180 dtk)."),
        GameItemDef("strawberry_seed", "Benih Stroberi", ItemCategory.SEED, 15, 38, 0, 0, 0xFFE91E63, "Stok ∞ • Tumbuh 2,9 mnt (175 dtk)."),
        GameItemDef("watermelon_seed", "Benih Semangka", ItemCategory.SEED, 22, 55, 0, 0, 0xFF388E3C, "Stok ∞ • Tumbuh 4 mnt (240 dtk)."),
        GameItemDef("melon_seed", "Benih Melon", ItemCategory.SEED, 20, 50, 0, 0, 0xFF9CCC65, "Stok ∞ • Tumbuh 3,7 mnt (220 dtk)."),
        GameItemDef("pineapple_seed", "Benih Nanas", ItemCategory.SEED, 24, 60, 0, 0, 0xFFFFB300, "Stok ∞ • Tumbuh 4,3 mnt (260 dtk)."),
        GameItemDef("apple_seed", "Bibit Apel Merah", ItemCategory.SEED, 18, 46, 0, 0, 0xFFD32F2F, "Stok ∞ • Tumbuh 3,3 mnt (200 dtk)."),
        GameItemDef("orange_seed", "Bibit Jeruk Manis", ItemCategory.SEED, 17, 44, 0, 0, 0xFFFB8C00, "Stok ∞ • Tumbuh 3,2 mnt (195 dtk)."),
        GameItemDef("grape_seed", "Bibit Anggur Ungu", ItemCategory.SEED, 26, 65, 0, 0, 0xFF7B1FA2, "Stok ∞ • Tumbuh 4,7 mnt (280 dtk)."),
        GameItemDef("cherry_seed", "Bibit Ceri", ItemCategory.SEED, 21, 52, 0, 0, 0xFFC2185B, "Stok ∞ • Tumbuh 3,8 mnt (230 dtk)."),
        GameItemDef("banana_seed", "Bibit Pisang Emas", ItemCategory.SEED, 16, 42, 0, 0, 0xFFFBC02D, "Stok ∞ • Tumbuh 3,1 mnt (185 dtk)."),
        GameItemDef("mango_seed", "Bibit Mangga Harum", ItemCategory.SEED, 22, 56, 0, 0, 0xFFFF7043, "Stok ∞ • Tumbuh 4,1 mnt (245 dtk)."),
        GameItemDef("peach_seed", "Bibit Persik", ItemCategory.SEED, 23, 58, 0, 0, 0xFFFF8A80, "Stok ∞ • Tumbuh 4,2 mnt (250 dtk)."),
        GameItemDef("pear_seed", "Bibit Pir Hijau", ItemCategory.SEED, 19, 48, 0, 0, 0xFFAED581, "Stok ∞ • Tumbuh 3,5 mnt (210 dtk)."),
        GameItemDef("blueberry_seed", "Bibit Bluberi", ItemCategory.SEED, 25, 62, 0, 0, 0xFF3949AB, "Stok ∞ • Tumbuh 4,5 mnt (270 dtk)."),
        GameItemDef("lemon_seed", "Bibit Lemon Segar", ItemCategory.SEED, 16, 40, 0, 0, 0xFFFFEE58, "Stok ∞ • Tumbuh 3 mnt (180 dtk)."),
        GameItemDef("coconut_seed", "Bibit Kelapa Tropis", ItemCategory.SEED, 28, 70, 0, 0, 0xFF8D6E63, "Stok ∞ • Tumbuh 5 mnt (300 dtk)."),
        GameItemDef("starfruit_seed", "Benih Buah Bintang Emas", ItemCategory.SEED, 65, 160, 0, 0, 0xFFFFD54F, "Stok ∞ • Buah legendaris (8 mnt / 480 dtk)."),

        // Crops (32 Matching Harvests)
        GameItemDef("wheat", "Gandum Emas", ItemCategory.CROP, 20, null, 12, 1, 0xFFE8C85A, "Dapat dijual atau dimasak menjadi Roti."),
        GameItemDef("carrot", "Wortel Segar", ItemCategory.CROP, 42, null, 20, 2, 0xFFF27D32, "Renyah dan memulihkan energi."),
        GameItemDef("potato", "Kentang Lembah", ItemCategory.CROP, 38, null, 18, 2, 0xFFC99D66, "Umbi bergizi hasil panen ladang."),
        GameItemDef("cabbage", "Kubis Hijau", ItemCategory.CROP, 48, null, 22, 2, 0xFF66BB6A, "Sayuran segar bernilai stabil."),
        GameItemDef("tomato", "Tomat Merah", ItemCategory.CROP, 54, null, 24, 3, 0xFFE53935, "Tomat ranum kesukaan warga desa."),
        GameItemDef("pumpkin", "Labu Emas", ItemCategory.CROP, 92, null, 35, 5, 0xFFF4A825, "Hasil panen premium bernilai besar."),
        GameItemDef("corn", "Jagung Manis", ItemCategory.CROP, 58, null, 25, 3, 0xFFFDD835, "Jagung keemasan manis dan renyah."),
        GameItemDef("chili", "Cabai Pedas", ItemCategory.CROP, 64, null, 20, 3, 0xFFD84315, "Rempah pedas mahal di Pasar Trade."),
        GameItemDef("eggplant", "Terong Ungu", ItemCategory.CROP, 68, null, 26, 3, 0xFF8E24AA, "Terong mengilap berkualitas tinggi."),
        GameItemDef("onion", "Bawang Merah", ItemCategory.CROP, 46, null, 16, 2, 0xFFAB47BC, "Bumbu dapur utama Lembah Agung."),
        GameItemDef("garlic", "Bawang Putih", ItemCategory.CROP, 52, null, 18, 2, 0xFFE0D7C6, "Aroma kuat penambah stamina."),
        GameItemDef("radish", "Lobak Merah", ItemCategory.CROP, 44, null, 18, 2, 0xFFEC407A, "Segar dan cepat dipanen."),
        GameItemDef("lettuce", "Selada Keriting", ItemCategory.CROP, 36, null, 16, 1, 0xFF81C784, "Daun salad renyah penambah energi."),
        GameItemDef("cucumber", "Timun Segar", ItemCategory.CROP, 46, null, 20, 2, 0xFF43A047, "Menyegarkan di siang hari."),
        GameItemDef("broccoli", "Brokoli Hijau", ItemCategory.CROP, 72, null, 28, 4, 0xFF2E7D32, "Sayuran padat nutrisi."),
        GameItemDef("mushroom", "Jamur Hutan", ItemCategory.CROP, 84, null, 32, 4, 0xFFA1887F, "Jamur lezat bernilai tinggi."),
        GameItemDef("strawberry", "Stroberi Manis", ItemCategory.CROP, 80, null, 30, 4, 0xFFE91E63, "Buah merah harum favorit bangsawan."),
        GameItemDef("watermelon", "Semangka Raksasa", ItemCategory.CROP, 118, null, 45, 6, 0xFF388E3C, "Buah besar menyegarkan dan mahal."),
        GameItemDef("melon", "Melon Madu", ItemCategory.CROP, 108, null, 42, 6, 0xFF9CCC65, "Manis lembut berharga tinggi."),
        GameItemDef("pineapple", "Nanas Emas", ItemCategory.CROP, 128, null, 48, 7, 0xFFFFB300, "Buah tropis eksotis bernilai tinggi."),
        GameItemDef("apple", "Apel Merah", ItemCategory.CROP, 96, null, 36, 5, 0xFFD32F2F, "Apel renyah pemulih energi."),
        GameItemDef("orange", "Jeruk Manis", ItemCategory.CROP, 92, null, 34, 5, 0xFFFB8C00, "Kaya vitamin pemulih stamina."),
        GameItemDef("grape", "Anggur Ungu", ItemCategory.CROP, 140, null, 50, 8, 0xFF7B1FA2, "Komoditas mewah kerajaan."),
        GameItemDef("cherry", "Ceri Delima", ItemCategory.CROP, 112, null, 38, 6, 0xFFC2185B, "Buah manis incaran pedagang."),
        GameItemDef("banana", "Pisang Emas", ItemCategory.CROP, 88, null, 36, 4, 0xFFFBC02D, "Sumber energi cepat saat bertualang."),
        GameItemDef("mango", "Mangga Harum", ItemCategory.CROP, 120, null, 44, 6, 0xFFFF7043, "Mangga manis kebanggaan nusantara."),
        GameItemDef("peach", "Persik Lembut", ItemCategory.CROP, 124, null, 46, 7, 0xFFFF8A80, "Buah lembut harum bernilai besar."),
        GameItemDef("pear", "Pir Hijau", ItemCategory.CROP, 102, null, 38, 5, 0xFFAED581, "Pir segar renyah."),
        GameItemDef("blueberry", "Bluberi Mistis", ItemCategory.CROP, 134, null, 48, 8, 0xFF3949AB, "Buah biru penambah daya fokus."),
        GameItemDef("lemon", "Lemon Segar", ItemCategory.CROP, 86, null, 30, 4, 0xFFFFEE58, "Asam segar untuk ramuan."),
        GameItemDef("coconut", "Kelapa Tropis", ItemCategory.CROP, 150, null, 55, 9, 0xFF8D6E63, "Air kelapa memulihkan stamina besar."),
        GameItemDef("starfruit", "Buah Bintang Emas", ItemCategory.CROP, 380, null, 100, 28, 0xFFFFD54F, "Buah legendaris berkilau! Memulihkan 100% Energi & bernilai sangat tinggi."),

        // Weapons / Swords (30 Unlimited Legendary & Elemental Swords!)
        GameItemDef("sword_01", "Pedang Kayu Latihan", ItemCategory.WEAPON, 18, 40, 0, 12, 0xFFB07846, "Stok ∞ • +12 Kekuasaan & Serangan."),
        GameItemDef("sword_02", "Belati Besi Tua", ItemCategory.WEAPON, 30, 70, 0, 18, 0xFF8E9AA3, "Stok ∞ • +18 Kekuasaan & Serangan."),
        GameItemDef("sword_03", "Pedang Tembaga", ItemCategory.WEAPON, 45, 110, 0, 26, 0xFFD97A42, "Stok ∞ • +26 Kekuasaan & Serangan."),
        GameItemDef("sword_04", "Pedang Perunggu", ItemCategory.WEAPON, 65, 160, 0, 36, 0xFFD49E48, "Stok ∞ • +36 Kekuasaan & Serangan."),
        GameItemDef("sword_05", "Pedang Baja Desa", ItemCategory.WEAPON, 90, 220, 0, 48, 0xFF9EB0BF, "Stok ∞ • +48 Kekuasaan & Serangan."),
        GameItemDef("sword_06", "Pedang Ksatria Perak", ItemCategory.WEAPON, 120, 300, 0, 62, 0xFFC8D6E5, "Stok ∞ • +62 Kekuasaan & Serangan."),
        GameItemDef("sword_07", "Golok Lengkung Angin", ItemCategory.WEAPON, 150, 380, 0, 78, 0xFFB8C9D9, "Stok ∞ • +78 Kekuasaan & Serangan."),
        GameItemDef("sword_08", "Pedang Safir Biru", ItemCategory.WEAPON, 190, 480, 0, 96, 0xFF4FC3F7, "Stok ∞ • +96 Kekuasaan & Serangan."),
        GameItemDef("sword_09", "Pedang Daun Rimba", ItemCategory.WEAPON, 230, 580, 0, 115, 0xFF66BB6A, "Stok ∞ • +115 Kekuasaan & Serangan."),
        GameItemDef("sword_10", "Pedang Bangsawan Emas", ItemCategory.WEAPON, 280, 700, 0, 138, 0xFFF2C14E, "Stok ∞ • +138 Kekuasaan & Serangan."),
        GameItemDef("sword_11", "Pedang Rune Zamrud", ItemCategory.WEAPON, 340, 850, 0, 165, 0xFF3CCB7F, "Stok ∞ • +165 Kekuasaan & Serangan."),
        GameItemDef("sword_12", "Pedang Kristal Aether", ItemCategory.WEAPON, 410, 1020, 0, 195, 0xFF40C4FF, "Stok ∞ • +195 Kekuasaan & Serangan."),
        GameItemDef("sword_13", "Pedang Magma Kawah", ItemCategory.WEAPON, 490, 1220, 0, 230, 0xFFFF5722, "Stok ∞ • +230 Kekuasaan & Serangan."),
        GameItemDef("sword_14", "Pedang Es Abadi", ItemCategory.WEAPON, 570, 1420, 0, 265, 0xFF80DEEA, "Stok ∞ • +265 Kekuasaan & Serangan."),
        GameItemDef("sword_15", "Pedang Halilintar", ItemCategory.WEAPON, 660, 1650, 0, 305, 0xFF448AFF, "Stok ∞ • +305 Kekuasaan & Serangan."),
        GameItemDef("sword_16", "Pedang Batu Golem", ItemCategory.WEAPON, 760, 1900, 0, 350, 0xFFB388FF, "Stok ∞ • +350 Kekuasaan & Serangan."),
        GameItemDef("sword_17", "Pedang Bayangan Kelam", ItemCategory.WEAPON, 860, 2150, 0, 400, 0xFF7C4DFF, "Stok ∞ • +400 Kekuasaan & Serangan."),
        GameItemDef("sword_18", "Bilah Racun Naga", ItemCategory.WEAPON, 960, 2400, 0, 455, 0xFF76FF03, "Stok ∞ • +455 Kekuasaan & Serangan."),
        GameItemDef("sword_19", "Pedang Bulan Sabit", ItemCategory.WEAPON, 1080, 2700, 0, 515, 0xFF90CAF9, "Stok ∞ • +515 Kekuasaan & Serangan."),
        GameItemDef("sword_20", "Pedang Rubi Darah", ItemCategory.WEAPON, 1200, 3000, 0, 580, 0xFFE53935, "Stok ∞ • +580 Kekuasaan & Serangan."),
        GameItemDef("sword_21", "Pedang Raja Emas", ItemCategory.WEAPON, 1360, 3400, 0, 660, 0xFFFFD54F, "Stok ∞ • +660 Kekuasaan & Serangan."),
        GameItemDef("sword_22", "Pedang Sayap Naga Api", ItemCategory.WEAPON, 1520, 3800, 0, 750, 0xFFFF6E40, "Stok ∞ • +750 Kekuasaan & Serangan."),
        GameItemDef("sword_23", "Pedang Cahaya Malaikat", ItemCategory.WEAPON, 1700, 4250, 0, 850, 0xFFFFF59D, "Stok ∞ • +850 Kekuasaan & Serangan."),
        GameItemDef("sword_24", "Pedang Prisma Pelangi", ItemCategory.WEAPON, 1880, 4700, 0, 960, 0xFF80D8FF, "Stok ∞ • +960 Kekuasaan & Serangan."),
        GameItemDef("sword_25", "Pedang Petir Surgawi", ItemCategory.WEAPON, 2080, 5200, 0, 1080, 0xFFFFD740, "Stok ∞ • +1080 Kekuasaan & Serangan."),
        GameItemDef("sword_26", "Pedang Gerhana Surya", ItemCategory.WEAPON, 2300, 5750, 0, 1220, 0xFFFFAB40, "Stok ∞ • +1220 Kekuasaan & Serangan."),
        GameItemDef("sword_27", "Pedang Galaksi Bintang", ItemCategory.WEAPON, 2550, 6400, 0, 1380, 0xFF7C4DFF, "Stok ∞ • +1380 Kekuasaan & Serangan."),
        GameItemDef("sword_28", "Pedang Phoenix Abadi", ItemCategory.WEAPON, 2850, 7100, 0, 1560, 0xFFFF5252, "Stok ∞ • +1560 Kekuasaan & Serangan."),
        GameItemDef("sword_29", "Pedang Penguasa Abyss", ItemCategory.WEAPON, 3200, 8000, 0, 1780, 0xFFE040FB, "Stok ∞ • +1780 Kekuasaan & Serangan."),
        GameItemDef("sword_30", "Pedang Agung Lembah", ItemCategory.WEAPON, 3800, 9500, 0, 2200, 0xFFFFF176, "Stok ∞ • Senjata Mitologi Tertinggi (+2200 Kekuasaan!)."),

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

        // Consumables / Crafted (All Unlimited in Magic/Supply Kiosk!)
        GameItemDef("bread", "Roti Hangat", ItemCategory.CONSUMABLE, 45, 55, 55, 1, 0xFFD99448, "Stok ∞ • Memulihkan +55 Energi & +35 HP."),
        GameItemDef("royal_feast", "Jamuan Raja", ItemCategory.CONSUMABLE, 160, 220, 100, 10, 0xFFE86C52, "Stok ∞ • Memulihkan 100% Energi & HP instan."),
        GameItemDef("health_potion", "Ramuan Kesehatan", ItemCategory.CONSUMABLE, 55, 75, 25, 3, 0xFFE85D5D, "Stok ∞ • Ramuan merah pemulih +95 HP."),
        GameItemDef("hero_elixir", "Eliksir Pahlawan", ItemCategory.CONSUMABLE, 140, 195, 60, 12, 0xFFA77BFF, "Stok ∞ • Memulihkan 100% HP & +60 Energi."),

        // Royal Kitchen Buff Dishes (Craftable from 32 Fruits & Veggies!)
        GameItemDef("pumpkin_soup", "Sup Labu Hangat", ItemCategory.CONSUMABLE, 185, null, 70, 8, 0xFFF4A825, "+70 En, +65 HP • Buff +15% ATK (3 mnt)."),
        GameItemDef("chili_skewer", "Sate Cabai Pedas", ItemCategory.CONSUMABLE, 195, null, 55, 9, 0xFFD84315, "+55 En, +55 HP • Buff +22% ATK (3 mnt)."),
        GameItemDef("watermelon_juice", "Jus Semangka Segar", ItemCategory.CONSUMABLE, 210, null, 65, 9, 0xFF388E3C, "+65 En, +50 HP • Buff +22% Speed (3 mnt)."),
        GameItemDef("salad_bowl", "Salad Sayur Segar", ItemCategory.CONSUMABLE, 175, null, 60, 7, 0xFF66BB6A, "+60 En, +55 HP • Buff +20% Speed (2,5 mnt)."),
        GameItemDef("strawberry_cake", "Kue Stroberi Istana", ItemCategory.CONSUMABLE, 240, null, 85, 12, 0xFFE91E63, "+85 En, +95 HP • Buff +18% ATK & +15% Speed (3 mnt)."),
        GameItemDef("mushroom_stew", "Semur Jamur Rimba", ItemCategory.CONSUMABLE, 255, null, 80, 13, 0xFFA1887F, "+80 En, +115 HP • Buff +25% Pertahanan (3 mnt)."),
        GameItemDef("tropical_smoothie", "Smoothie Tropis Emas", ItemCategory.CONSUMABLE, 360, null, 95, 16, 0xFFFFB300, "+95 En, +90 HP • Buff +20% ATK & +20% Speed (3,5 mnt)."),
        GameItemDef("grape_wine", "Sari Anggur Bangsawan", ItemCategory.CONSUMABLE, 390, null, 75, 18, 0xFF7B1FA2, "+75 En, +125 HP • Buff +25% ATK & +20% Pertahanan (3,5 mnt)."),
        GameItemDef("starfruit_elixir", "Eliksir Buah Bintang", ItemCategory.CONSUMABLE, 680, null, 100, 35, 0xFFFFD54F, "Full HP & En • ULTIMATE +35% ATK, +25% Speed, +30% DEF (5 mnt)!"),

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
        CropDef("wheat_seed", "wheat", "Gandum Emas", 60L, 2, 3, 14, 0xFFE8C85A),
        CropDef("carrot_seed", "carrot", "Wortel Segar", 95L, 2, 3, 22, 0xFFF27D32),
        CropDef("potato_seed", "potato", "Kentang Lembah", 90L, 2, 3, 20, 0xFFC99D66),
        CropDef("cabbage_seed", "cabbage", "Kubis Hijau", 110L, 2, 3, 24, 0xFF66BB6A),
        CropDef("tomato_seed", "tomato", "Tomat Merah", 120L, 2, 4, 28, 0xFFE53935),
        CropDef("pumpkin_seed", "pumpkin", "Labu Emas", 195L, 1, 2, 45, 0xFFF4A825),
        CropDef("corn_seed", "corn", "Jagung Manis", 130L, 2, 3, 30, 0xFFFDD835),
        CropDef("chili_seed", "chili", "Cabai Pedas", 145L, 2, 4, 34, 0xFFD84315),
        CropDef("eggplant_seed", "eggplant", "Terong Ungu", 150L, 2, 3, 36, 0xFF8E24AA),
        CropDef("onion_seed", "onion", "Bawang Merah", 105L, 2, 4, 22, 0xFFAB47BC),
        CropDef("garlic_seed", "garlic", "Bawang Putih", 115L, 2, 4, 26, 0xFFE0D7C6),
        CropDef("radish_seed", "radish", "Lobak Merah", 95L, 2, 3, 20, 0xFFEC407A),
        CropDef("lettuce_seed", "lettuce", "Selada Keriting", 80L, 2, 3, 18, 0xFF81C784),
        CropDef("cucumber_seed", "cucumber", "Timun Segar", 105L, 2, 3, 24, 0xFF43A047),
        CropDef("broccoli_seed", "broccoli", "Brokoli Hijau", 160L, 2, 3, 38, 0xFF2E7D32),
        CropDef("mushroom_seed", "mushroom", "Jamur Hutan", 180L, 2, 3, 44, 0xFFA1887F),
        CropDef("strawberry_seed", "strawberry", "Stroberi Manis", 175L, 2, 4, 42, 0xFFE91E63),
        CropDef("watermelon_seed", "watermelon", "Semangka Raksasa", 240L, 1, 2, 58, 0xFF388E3C),
        CropDef("melon_seed", "melon", "Melon Madu", 220L, 1, 2, 54, 0xFF9CCC65),
        CropDef("pineapple_seed", "pineapple", "Nanas Emas", 260L, 1, 2, 64, 0xFFFFB300),
        CropDef("apple_seed", "apple", "Apel Merah", 200L, 2, 3, 48, 0xFFD32F2F),
        CropDef("orange_seed", "orange", "Jeruk Manis", 195L, 2, 3, 46, 0xFFFB8C00),
        CropDef("grape_seed", "grape", "Anggur Ungu", 280L, 2, 3, 72, 0xFF7B1FA2),
        CropDef("cherry_seed", "cherry", "Ceri Delima", 230L, 2, 4, 56, 0xFFC2185B),
        CropDef("banana_seed", "banana", "Pisang Emas", 185L, 2, 3, 44, 0xFFFBC02D),
        CropDef("mango_seed", "mango", "Mangga Harum", 245L, 2, 3, 60, 0xFFFF7043),
        CropDef("peach_seed", "peach", "Persik Lembut", 250L, 2, 3, 62, 0xFFFF8A80),
        CropDef("pear_seed", "pear", "Pir Hijau", 210L, 2, 3, 50, 0xFFAED581),
        CropDef("blueberry_seed", "blueberry", "Bluberi Mistis", 270L, 2, 4, 68, 0xFF3949AB),
        CropDef("lemon_seed", "lemon", "Lemon Segar", 180L, 2, 3, 44, 0xFFFFEE58),
        CropDef("coconut_seed", "coconut", "Kelapa Tropis", 300L, 1, 2, 78, 0xFF8D6E63),
        CropDef("starfruit_seed", "starfruit", "Buah Bintang Emas", 480L, 1, 2, 160, 0xFFFFD54F)
    )

    val cropBySeedId: Map<String, CropDef> = crops.associateBy { it.seedId }

    val animals: List<AnimalDef> = listOf(
        AnimalDef("chicken", "Ayam Kampung", 120, "egg", 90L, 45, 18, 0xFFF7E5C8),
        AnimalDef("sheep", "Domba Lembah", 240, "wool", 150L, 95, 32, 0xFFE8EEF2),
        AnimalDef("cow", "Sapi Perah", 420, "milk", 210L, 160, 48, 0xFFD8B898),
        AnimalDef("golden_stag", "Rusa Emas", 880, "golden_horn", 360L, 380, 95, 0xFFF5C842)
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
        CraftRecipe("craft_pumpkin_soup", "pumpkin_soup", 1, mapOf("pumpkin" to 2, "milk" to 1), 36),
        CraftRecipe("craft_chili_skewer", "chili_skewer", 1, mapOf("chili" to 2, "onion" to 1, "egg" to 1), 38),
        CraftRecipe("craft_watermelon_juice", "watermelon_juice", 1, mapOf("watermelon" to 1, "lemon" to 1), 40),
        CraftRecipe("craft_salad_bowl", "salad_bowl", 1, mapOf("lettuce" to 2, "tomato" to 2, "cucumber" to 1), 34),
        CraftRecipe("craft_strawberry_cake", "strawberry_cake", 1, mapOf("strawberry" to 2, "wheat" to 2, "egg" to 1), 48),
        CraftRecipe("craft_mushroom_stew", "mushroom_stew", 1, mapOf("mushroom" to 2, "potato" to 2, "garlic" to 1), 50),
        CraftRecipe("craft_tropical_smoothie", "tropical_smoothie", 1, mapOf("mango" to 1, "pineapple" to 1, "coconut" to 1), 65),
        CraftRecipe("craft_grape_wine", "grape_wine", 1, mapOf("grape" to 2, "cherry" to 1), 70),
        CraftRecipe("craft_starfruit_elixir", "starfruit_elixir", 1, mapOf("starfruit" to 1, "blueberry" to 1, "crystal" to 1), 120),
        CraftRecipe("craft_hardwood", "hardwood", 1, mapOf("wood" to 5), 10)
    )

    val foodBuffById: Map<String, FoodBuffDef> = mapOf(
        "pumpkin_soup" to FoodBuffDef("+15% ATK", atkBonusPercent = 15, durationSec = 180),
        "chili_skewer" to FoodBuffDef("+22% ATK", atkBonusPercent = 22, durationSec = 180),
        "watermelon_juice" to FoodBuffDef("+22% Speed", speedBonusPercent = 22, durationSec = 180),
        "salad_bowl" to FoodBuffDef("+20% Speed", speedBonusPercent = 20, durationSec = 150),
        "strawberry_cake" to FoodBuffDef("+18% ATK • +15% Speed", atkBonusPercent = 18, speedBonusPercent = 15, durationSec = 180),
        "mushroom_stew" to FoodBuffDef("+25% DEF", defBonusPercent = 25, durationSec = 180),
        "tropical_smoothie" to FoodBuffDef("+20% ATK • +20% Speed", atkBonusPercent = 20, speedBonusPercent = 20, durationSec = 210),
        "grape_wine" to FoodBuffDef("+25% ATK • +20% DEF", atkBonusPercent = 25, defBonusPercent = 20, durationSec = 210),
        "starfruit_elixir" to FoodBuffDef("+35% ATK • +25% Spd • +30% DEF", atkBonusPercent = 35, speedBonusPercent = 25, defBonusPercent = 30, durationSec = 300)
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
        NpcDef("elder_arya", "Tetua Arya", "Tetua Desa", 1075f, 825f, 0xFF7B57B8, "Selamat datang di Lembah Agung! Alun-alun kini luas dengan Kios Senjata, Kios Benih, dan Kios Ramuan!", "pumpkin", "Tap Minimap untuk membuka Peta Besar, pasang penanda arah, atau teleport cepat!"),
        NpcDef("smith_raka", "Raka", "Pandai Besi", 1355f, 650f, 0xFFD96B43, "Cek Kios Senjata di sebelahku! Tersedia 30 Pedang Legendaris dengan stok unlimited!", "iron_ore", "Pilih pedang di Tas agar langsung muncul di tangan karaktermu dan menambah serangan!"),
        NpcDef("merchant_sari", "Sari", "Pedagang Pasar", 1425f, 665f, 0xFF3CCB7F, "32 jenis benih sayur & buah segar tersedia unlimited di Kios Benih sebelahku!", "wool", "Pilih benih di Tas agar karaktermu langsung membawanya dan tinggal tekan A di ladang!"),
        NpcDef("angler_laras", "Laras", "Master Nelayan", 1565f, 845f, 0xFF3BB8D8, "Danau sedang tenang hari ini. Cobalah memancing di ujung dermaga kayu!", "bread", "Saat bar ikan masuk zona hijau, tekan tombol A tepat waktu!"),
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

    // Steeper RPG XP curve so leveling up feels meaningful & rewarding!
    fun xpForNextLevel(level: Long): Long = 180L + (level * 120L) + (level * level * 45L)
}
