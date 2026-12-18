package com.example.ui.game

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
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

    // Hero & NPCs (with real 4-frame Walk & 4-frame Chop/Slash animations!)
    val hero: ImageBitmap = load(R.drawable.spr_hero_idle)
    val heroWalkFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_walk_0),
        load(R.drawable.spr_hero_walk_1),
        load(R.drawable.spr_hero_walk_2),
        load(R.drawable.spr_hero_walk_3)
    )
    val heroActFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_act_0),
        load(R.drawable.spr_hero_act_1),
        load(R.drawable.spr_hero_act_2),
        load(R.drawable.spr_hero_act_3)
    )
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

fun DrawScope.drawGroundedShadow(
    cx: Float,
    footY: Float,
    width: Float,
    height: Float,
    alpha: Float = 0.42f
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF0A170E).copy(alpha = alpha),
                Color(0xFF0A170E).copy(alpha = alpha * 0.45f),
                Color.Transparent
            ),
            center = Offset(cx, footY),
            radius = (width * 0.55f).coerceAtLeast(10f)
        ),
        topLeft = Offset(cx - width / 2f, footY - height / 2f),
        size = Size(width, height)
    )
}

fun DrawScope.drawBuildingFoundation(
    cx: Float,
    footY: Float,
    width: Float,
    height: Float
) {
    // Soft earthy grass-to-soil courtyard pad so 3/4 buildings sit firmly planted on the ground
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF6E573B).copy(alpha = 0.52f),
                Color(0xFF5A4831).copy(alpha = 0.28f),
                Color.Transparent
            ),
            center = Offset(cx, footY),
            radius = (width * 0.56f).coerceAtLeast(16f)
        ),
        topLeft = Offset(cx - width * 0.56f, footY - height * 0.55f),
        size = Size(width * 1.12f, height * 1.10f)
    )
    // Tight dark contact ambient occlusion shadow tucked directly under the building base
    drawGroundedShadow(cx, footY, width * 0.88f, height * 0.78f, alpha = 0.46f)
}

fun DrawScope.drawSprite(
    bitmap: ImageBitmap,
    cx: Float,
    bottomY: Float,
    targetHeight: Float,
    flipX: Boolean = false,
    alpha: Float = 1f,
    hitFlash: Boolean = false,
    tintOverlay: Color? = null,
    rotationDegrees: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f
) {
    val aspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
    val drawH = targetHeight.roundToInt().coerceAtLeast(1)
    val drawW = (targetHeight * aspect).roundToInt().coerceAtLeast(1)
    val colorFilter = when {
        hitFlash -> ColorFilter.tint(Color.White.copy(alpha = 0.78f), BlendMode.SrcAtop)
        tintOverlay != null -> ColorFilter.tint(tintOverlay, BlendMode.SrcAtop)
        else -> null
    }

    val effectiveScaleX = if (flipX) -scaleX else scaleX
    val needsTransform = flipX || rotationDegrees != 0f || scaleX != 1f || scaleY != 1f

    if (needsTransform) {
        withTransform({
            rotate(degrees = rotationDegrees, pivot = Offset(cx, bottomY))
            scale(scaleX = effectiveScaleX, scaleY = scaleY, pivot = Offset(cx, bottomY))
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
