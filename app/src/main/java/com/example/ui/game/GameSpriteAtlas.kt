package com.example.ui.game

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import kotlin.math.roundToInt

class GameSpriteAtlas(private val resources: Resources) {
    private fun load(id: Int): ImageBitmap =
        BitmapFactory.decodeResource(resources, id).asImageBitmap()

    // Seamless Terrain Textures
    val texGrass: ImageBitmap = load(R.drawable.tex_grass_meadow)
    val texCobble: ImageBitmap = load(R.drawable.tex_cobblestone_path)
    val texWater: ImageBitmap = load(R.drawable.tex_water_lake)
    val texVolcanic: ImageBitmap = load(R.drawable.tex_volcanic_ruin)

    val grassBrush: ShaderBrush = ShaderBrush(ImageShader(texGrass, TileMode.Repeated, TileMode.Repeated))
    val cobbleBrush: ShaderBrush = ShaderBrush(ImageShader(texCobble, TileMode.Repeated, TileMode.Repeated))
    val waterBrush: ShaderBrush = ShaderBrush(ImageShader(texWater, TileMode.Repeated, TileMode.Repeated))
    val volcanicBrush: ShaderBrush = ShaderBrush(ImageShader(texVolcanic, TileMode.Repeated, TileMode.Repeated))

    // Nature & Resource Nodes
    val treePine: ImageBitmap = load(R.drawable.spr_tree_pine)
    val treeOak: ImageBitmap = load(R.drawable.spr_tree_oak)
    val rockOre: ImageBitmap = load(R.drawable.spr_rock_ore)
    val rockCrystal: ImageBitmap = load(R.drawable.spr_rock_crystal)

    // Player Houses (Tiers 1-6)
    val houseTent: ImageBitmap = load(R.drawable.spr_house_tent)
    val houseCottage: ImageBitmap = load(R.drawable.spr_house_cottage)
    val houseVilla: ImageBitmap = load(R.drawable.spr_house_villa)
    val housePalace: ImageBitmap = load(R.drawable.spr_house_palace)

    // Estate Structures
    val structWindmill: ImageBitmap = load(R.drawable.spr_struct_windmill)
    val structForge: ImageBitmap = load(R.drawable.spr_struct_forge)
    val structWatchtower: ImageBitmap = load(R.drawable.spr_struct_watchtower)
    val structMonument: ImageBitmap = load(R.drawable.spr_struct_monument)

    // Livestock
    val animalChicken: ImageBitmap = load(R.drawable.spr_animal_chicken)
    val animalSheep: ImageBitmap = load(R.drawable.spr_animal_sheep)
    val animalCow: ImageBitmap = load(R.drawable.spr_animal_cow)
    val animalStag: ImageBitmap = load(R.drawable.spr_animal_stag)

    // Crops & Barn
    val cropWheat: ImageBitmap = load(R.drawable.spr_crop_wheat)
    val cropCarrot: ImageBitmap = load(R.drawable.spr_crop_carrot)
    val cropPumpkin: ImageBitmap = load(R.drawable.spr_crop_pumpkin)
    val farmBarn: ImageBitmap = load(R.drawable.spr_farm_barn)

    // Hero & NPCs
    val hero: ImageBitmap = load(R.drawable.spr_hero)
    val npcElder: ImageBitmap = load(R.drawable.spr_npc_elder)
    val npcSmith: ImageBitmap = load(R.drawable.spr_npc_smith)
    val npcMerchant: ImageBitmap = load(R.drawable.spr_npc_merchant)

    // Monsters & Raid Bosses
    val monSlime: ImageBitmap = load(R.drawable.spr_mon_slime)
    val monGoblin: ImageBitmap = load(R.drawable.spr_mon_goblin)
    val monWolf: ImageBitmap = load(R.drawable.spr_mon_wolf)
    val monSkeleton: ImageBitmap = load(R.drawable.spr_mon_skeleton)
    val monGolem: ImageBitmap = load(R.drawable.spr_mon_golem)
    val monWyvern: ImageBitmap = load(R.drawable.spr_mon_wyvern)
    val bossTitan: ImageBitmap = load(R.drawable.spr_boss_titan)
    val bossDragon: ImageBitmap = load(R.drawable.spr_boss_dragon)
}

@Composable
fun rememberGameSpriteAtlas(): GameSpriteAtlas {
    val context = LocalContext.current
    return remember(context) { GameSpriteAtlas(context.resources) }
}

fun DrawScope.drawSprite(
    bitmap: ImageBitmap,
    cx: Float,
    bottomY: Float,
    targetHeight: Float,
    flipX: Boolean = false,
    alpha: Float = 1f,
    hitFlash: Boolean = false,
    tintOverlay: Color? = null
) {
    val aspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
    val drawH = targetHeight.roundToInt().coerceAtLeast(1)
    val drawW = (targetHeight * aspect).roundToInt().coerceAtLeast(1)
    val colorFilter = when {
        hitFlash -> ColorFilter.tint(Color.White.copy(alpha = 0.78f), BlendMode.SrcAtop)
        tintOverlay != null -> ColorFilter.tint(tintOverlay, BlendMode.SrcAtop)
        else -> null
    }

    if (flipX) {
        withTransform({
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(cx, bottomY))
        }) {
            drawImage(
                image = bitmap,
                dstOffset = IntOffset((cx - drawW / 2f).roundToInt(), (bottomY - drawH).roundToInt()),
                dstSize = IntSize(drawW, drawH),
                alpha = alpha,
                colorFilter = colorFilter,
                filterQuality = FilterQuality.Medium
            )
        }
    } else {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset((cx - drawW / 2f).roundToInt(), (bottomY - drawH).roundToInt()),
            dstSize = IntSize(drawW, drawH),
            alpha = alpha,
            colorFilter = colorFilter,
            filterQuality = FilterQuality.Medium
        )
    }
}
