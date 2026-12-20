package com.example.ui.panels

import androidx.annotation.DrawableRes
import com.example.R

@DrawableRes
fun itemIconRes(itemId: String): Int? = when (itemId) {
    // Core Resources & Consumables (12 Synced Wood Icons + Ores + Consumables)
    "wood" -> R.drawable.ico_wood_pine
    "hardwood" -> R.drawable.ico_wood_swamp
    "wood_oak" -> R.drawable.ico_wood_oak
    "wood_apple" -> R.drawable.ico_wood_apple
    "wood_sakura" -> R.drawable.ico_wood_sakura
    "wood_maple" -> R.drawable.ico_wood_maple
    "wood_snow" -> R.drawable.ico_wood_snow
    "wood_ice" -> R.drawable.ico_wood_ice
    "wood_palm" -> R.drawable.ico_wood_palm
    "wood_dead" -> R.drawable.ico_wood_dead
    "wood_mushroom" -> R.drawable.ico_wood_mushroom
    "wood_ember" -> R.drawable.ico_wood_ember
    "stone", "iron_ore" -> R.drawable.ico_iron_ore
    "gold_ore" -> R.drawable.ico_gold_ore
    "crystal" -> R.drawable.ico_crystal
    "egg", "milk" -> R.drawable.ico_milk_egg
    "tilapia", "spark_eel" -> R.drawable.ico_tilapia
    "golden_koi", "aether_carp" -> R.drawable.ico_golden_koi
    "bread" -> R.drawable.ico_bread
    "royal_feast" -> R.drawable.ico_royal_feast
    "health_potion" -> R.drawable.ico_health_potion
    "hero_elixir" -> R.drawable.ico_hero_elixir
    "pumpkin_soup" -> R.drawable.ico_crop_pumpkin
    "chili_skewer" -> R.drawable.ico_crop_chili
    "watermelon_juice" -> R.drawable.ico_crop_watermelon
    "salad_bowl" -> R.drawable.ico_crop_lettuce
    "strawberry_cake" -> R.drawable.ico_crop_strawberry
    "mushroom_stew" -> R.drawable.ico_crop_mushroom
    "tropical_smoothie" -> R.drawable.ico_crop_pineapple
    "grape_wine" -> R.drawable.ico_crop_grape
    "starfruit_elixir" -> R.drawable.ico_crop_starfruit
    // Placeable Estate Items
    "farm_plot_item" -> R.drawable.spr_soil_dry
    "pasture_pen_item" -> R.drawable.spr_chicken_coop
    "struct_windmill" -> R.drawable.spr_bldg_windmill_f0
    "struct_forge" -> R.drawable.spr_bldg_forge_f0
    "struct_watchtower" -> R.drawable.spr_bldg_watchtower_f0
    "struct_monument" -> R.drawable.spr_struct_monument

    // Monster & Raid Boss Drop Icons
    "slime_gel" -> R.drawable.ico_drop_slime_gel
    "goblin_fang" -> R.drawable.ico_drop_goblin_fang
    "shadow_pelt" -> R.drawable.ico_drop_shadow_pelt
    "ancient_bone" -> R.drawable.ico_drop_ancient_bone
    "golem_core" -> R.drawable.ico_drop_golem_core
    "dragon_scale" -> R.drawable.ico_drop_dragon_scale
    "boss_relic" -> R.drawable.ico_drop_boss_relic

    // Signature Monster Loot
    "loot_slime_glob" -> R.drawable.ico_loot_slime_glob
    "loot_venom_vial" -> R.drawable.ico_loot_venom_vial
    "loot_spore_cap" -> R.drawable.ico_loot_spore_cap
    "loot_fairy_dust" -> R.drawable.ico_loot_fairy_dust
    "loot_thief_dagger" -> R.drawable.ico_loot_thief_dagger
    "loot_coin_pouch" -> R.drawable.ico_loot_coin_pouch
    "loot_bat_wing" -> R.drawable.ico_loot_bat_wing
    "loot_phantom_fang" -> R.drawable.ico_loot_phantom_fang
    "loot_spiked_club" -> R.drawable.ico_loot_spiked_club
    "loot_patched_hide" -> R.drawable.ico_loot_patched_hide
    "loot_hornet_stinger" -> R.drawable.ico_loot_hornet_stinger
    "loot_honey_drop" -> R.drawable.ico_loot_honey_drop
    "loot_frog_spear" -> R.drawable.ico_loot_frog_spear
    "loot_toxic_emerald" -> R.drawable.ico_loot_toxic_emerald
    "loot_boar_tusk" -> R.drawable.ico_loot_boar_tusk
    "loot_moss_rune" -> R.drawable.ico_loot_moss_rune
    "loot_wolf_pelt" -> R.drawable.ico_loot_wolf_pelt
    "loot_shadow_claw" -> R.drawable.ico_loot_shadow_claw
    "loot_cobra_fang" -> R.drawable.ico_loot_cobra_fang
    "loot_cracked_bone" -> R.drawable.ico_loot_cracked_bone
    "loot_skull_helm" -> R.drawable.ico_loot_skull_helm
    "loot_spider_silk" -> R.drawable.ico_loot_spider_silk
    "loot_tide_orb" -> R.drawable.ico_loot_tide_orb
    "loot_spirit_flame" -> R.drawable.ico_loot_spirit_flame
    "loot_golem_heart" -> R.drawable.ico_loot_golem_heart
    "loot_rusted_shield" -> R.drawable.ico_loot_rusted_shield
    "loot_treant_heartwood" -> R.drawable.ico_loot_treant_heartwood
    "loot_wyvern_wing" -> R.drawable.ico_loot_wyvern_wing
    "loot_wyvern_scale" -> R.drawable.ico_loot_wyvern_scale
    "loot_orc_war_totem" -> R.drawable.ico_loot_orc_war_totem
    "loot_fang_necklace" -> R.drawable.ico_loot_fang_necklace
    "loot_scorpion_tail" -> R.drawable.ico_loot_scorpion_tail
    "loot_scorpion_pincer" -> R.drawable.ico_loot_scorpion_pincer
    "loot_cursed_scarab" -> R.drawable.ico_loot_cursed_scarab
    "loot_tomb_key" -> R.drawable.ico_loot_tomb_key
    "loot_griffin_feather" -> R.drawable.ico_loot_griffin_feather
    "loot_arcane_tablet" -> R.drawable.ico_loot_arcane_tablet
    "loot_minotaur_horn" -> R.drawable.ico_loot_minotaur_horn
    "loot_yeti_horn" -> R.drawable.ico_loot_yeti_horn
    "loot_frost_crystal" -> R.drawable.ico_loot_frost_crystal
    "loot_amethyst_cluster" -> R.drawable.ico_loot_amethyst_cluster
    "loot_polar_plate" -> R.drawable.ico_loot_polar_plate
    "loot_void_orb" -> R.drawable.ico_loot_void_orb
    "loot_dusk_orb" -> R.drawable.ico_loot_dusk_orb
    "loot_dark_ingot" -> R.drawable.ico_loot_dark_ingot
    "loot_demon_horn" -> R.drawable.ico_loot_demon_horn
    "loot_ember_heart" -> R.drawable.ico_loot_ember_heart
    "loot_magma_claw" -> R.drawable.ico_loot_magma_claw

    // 32 Seeds
    "wheat_seed" -> R.drawable.ico_seed_wheat
    "carrot_seed" -> R.drawable.ico_seed_carrot
    "potato_seed" -> R.drawable.ico_seed_potato
    "cabbage_seed" -> R.drawable.ico_seed_cabbage
    "tomato_seed" -> R.drawable.ico_seed_tomato
    "pumpkin_seed" -> R.drawable.ico_seed_pumpkin
    "corn_seed" -> R.drawable.ico_seed_corn
    "chili_seed" -> R.drawable.ico_seed_chili
    "eggplant_seed" -> R.drawable.ico_seed_eggplant
    "onion_seed" -> R.drawable.ico_seed_onion
    "garlic_seed" -> R.drawable.ico_seed_garlic
    "radish_seed" -> R.drawable.ico_seed_radish
    "lettuce_seed" -> R.drawable.ico_seed_lettuce
    "cucumber_seed" -> R.drawable.ico_seed_cucumber
    "broccoli_seed" -> R.drawable.ico_seed_broccoli
    "mushroom_seed" -> R.drawable.ico_seed_mushroom
    "strawberry_seed" -> R.drawable.ico_seed_strawberry
    "watermelon_seed" -> R.drawable.ico_seed_watermelon
    "melon_seed" -> R.drawable.ico_seed_melon
    "pineapple_seed" -> R.drawable.ico_seed_pineapple
    "apple_seed" -> R.drawable.ico_seed_apple
    "orange_seed" -> R.drawable.ico_seed_orange
    "grape_seed" -> R.drawable.ico_seed_grape
    "cherry_seed" -> R.drawable.ico_seed_cherry
    "banana_seed" -> R.drawable.ico_seed_banana
    "mango_seed" -> R.drawable.ico_seed_mango
    "peach_seed" -> R.drawable.ico_seed_peach
    "pear_seed" -> R.drawable.ico_seed_pear
    "blueberry_seed" -> R.drawable.ico_seed_blueberry
    "lemon_seed" -> R.drawable.ico_seed_lemon
    "coconut_seed" -> R.drawable.ico_seed_coconut
    "starfruit_seed" -> R.drawable.ico_seed_starfruit

    // 32 Harvest Crops
    "wheat" -> R.drawable.ico_crop_wheat
    "carrot" -> R.drawable.ico_crop_carrot
    "potato" -> R.drawable.ico_crop_potato
    "cabbage" -> R.drawable.ico_crop_cabbage
    "tomato" -> R.drawable.ico_crop_tomato
    "pumpkin" -> R.drawable.ico_crop_pumpkin
    "corn" -> R.drawable.ico_crop_corn
    "chili" -> R.drawable.ico_crop_chili
    "eggplant" -> R.drawable.ico_crop_eggplant
    "onion" -> R.drawable.ico_crop_onion
    "garlic" -> R.drawable.ico_crop_garlic
    "radish" -> R.drawable.ico_crop_radish
    "lettuce" -> R.drawable.ico_crop_lettuce
    "cucumber" -> R.drawable.ico_crop_cucumber
    "broccoli" -> R.drawable.ico_crop_broccoli
    "mushroom" -> R.drawable.ico_crop_mushroom
    "strawberry" -> R.drawable.ico_crop_strawberry
    "watermelon" -> R.drawable.ico_crop_watermelon
    "melon" -> R.drawable.ico_crop_melon
    "pineapple" -> R.drawable.ico_crop_pineapple
    "apple" -> R.drawable.ico_crop_apple
    "orange" -> R.drawable.ico_crop_orange
    "grape" -> R.drawable.ico_crop_grape
    "cherry" -> R.drawable.ico_crop_cherry
    "banana" -> R.drawable.ico_crop_banana
    "mango" -> R.drawable.ico_crop_mango
    "peach" -> R.drawable.ico_crop_peach
    "pear" -> R.drawable.ico_crop_pear
    "blueberry" -> R.drawable.ico_crop_blueberry
    "lemon" -> R.drawable.ico_crop_lemon
    "coconut" -> R.drawable.ico_crop_coconut
    "starfruit" -> R.drawable.ico_crop_starfruit

    // 30 Swords
    "sword_01" -> R.drawable.ico_sword_01
    "sword_02" -> R.drawable.ico_sword_02
    "sword_03" -> R.drawable.ico_sword_03
    "sword_04" -> R.drawable.ico_sword_04
    "sword_05" -> R.drawable.ico_sword_05
    "sword_06" -> R.drawable.ico_sword_06
    "sword_07" -> R.drawable.ico_sword_07
    "sword_08" -> R.drawable.ico_sword_08
    "sword_09" -> R.drawable.ico_sword_09
    "sword_10" -> R.drawable.ico_sword_10
    "sword_11" -> R.drawable.ico_sword_11
    "sword_12" -> R.drawable.ico_sword_12
    "sword_13" -> R.drawable.ico_sword_13
    "sword_14" -> R.drawable.ico_sword_14
    "sword_15" -> R.drawable.ico_sword_15
    "sword_16" -> R.drawable.ico_sword_16
    "sword_17" -> R.drawable.ico_sword_17
    "sword_18" -> R.drawable.ico_sword_18
    "sword_19" -> R.drawable.ico_sword_19
    "sword_20" -> R.drawable.ico_sword_20
    "sword_21" -> R.drawable.ico_sword_21
    "sword_22" -> R.drawable.ico_sword_22
    "sword_23" -> R.drawable.ico_sword_23
    "sword_24" -> R.drawable.ico_sword_24
    "sword_25" -> R.drawable.ico_sword_25
    "sword_26" -> R.drawable.ico_sword_26
    "sword_27" -> R.drawable.ico_sword_27
    "sword_28" -> R.drawable.ico_sword_28
    "sword_29" -> R.drawable.ico_sword_29
    "sword_30" -> R.drawable.ico_sword_30
    else -> null
}
