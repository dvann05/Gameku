package com.example.ui.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.BossRaidSession
import com.example.data.FarmPlotState
import com.example.data.GameCatalog
import com.example.data.NpcDef
import com.example.data.PartyMemberInfo
import com.example.game.AnimalWorldPos
import com.example.game.GameWorldUiState
import com.example.game.NearbyTarget
import com.example.game.ResourceNode
import com.example.game.ResourceNodeKind
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WorldCanvas(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    modifier: Modifier = Modifier
) {
    val atlas = rememberGameSpriteAtlas()
    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFF7F2E4")
            textAlign = Paint.Align.CENTER
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(210, 12, 22, 16))
        }
    }
    val subPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFF2C14E")
            textAlign = Paint.Align.CENTER
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(3f, 0f, 1.5f, android.graphics.Color.argb(220, 10, 18, 12))
        }
    }
    val popupPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(5f, 0f, 2f, android.graphics.Color.argb(230, 8, 14, 10))
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val viewW = size.width
        val viewH = size.height
        val zoom = (minOf(viewW / 980f, viewH / 540f)).coerceIn(0.85f, 1.45f)

        val visibleW = viewW / zoom
        val visibleH = viewH / zoom
        val camX = (state.playerX - visibleW / 2f).coerceIn(0f, (WorldBounds.WIDTH - visibleW).coerceAtLeast(0f))
        val camY = (state.playerY - visibleH / 2f).coerceIn(0f, (WorldBounds.HEIGHT - visibleH).coerceAtLeast(0f))

        withTransform({
            scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
            translate(left = -camX, top = -camY)
        }) {
            val t = state.worldTime
            val nowMs = System.currentTimeMillis()

            // 1. Lush Valley Terrain Base & Expanded Frontier Biomes
            drawTerrainAndBiomes(t, atlas)
            drawExpandedFrontierBiomes(t, labelPaint, atlas)

            // 2. Cobblestone Village Paths & Courtyard
            drawVillageRoads(atlas)

            // 3. Turquoise Lake, Ripples & Wooden Fishing Pier
            drawLakeAndPier(t, atlas)

            // 4. Farm Terraces (8 Interactive Plots)
            drawFarmZone(state.save.farmPlots, t, atlas)

            // 5. Fenced Pasture & Wooden Barn
            drawPastureZone(atlas)

            // 6. Player House (6 Architectural Tiers) & Built Estate Structures
            drawPlayerHouse(state.save.houseLevel.toInt(), t, labelPaint, atlas)
            drawEstateStructures(state.save.structures, t, labelPaint, atlas)

            // 7. Village Square Landmarks (Trade Board & Sovereign Monument)
            drawVillageLandmarks(t, labelPaint, atlas)

            // 8. Resource Nodes (Forest Trees & Crystal Quarry Rocks)
            for (node in state.nodes) {
                if (!node.isDepleted) {
                    drawResourceNode(node, t, atlas)
                } else {
                    drawDepletedStump(node)
                }
            }

            // 9. Animated Livestock inside Pasture
            for (anim in state.animalPositions) {
                val animState = state.save.animals.firstOrNull { it.animalId == anim.animalId }
                val ready = animState != null && nowMs >= animState.readyAtMs
                drawLivestock(anim, ready, t, atlas)
            }

            // 10. Villager NPCs
            for (npc in GameCatalog.npcs) {
                drawVillagerNpc(npc, t, labelPaint, subPaint, atlas)
            }

            // 10b. Patrolling Frontier Monsters (Rimba Goblin, Reruntuhan Golem, Kawah Naga)
            for (mon in state.monsters) {
                drawWorldMonster(mon, t, labelPaint, atlas)
            }

            // 10c. Active Multiplayer Raid Boss inside Kawah Naga
            if (activeRaid != null) {
                drawRaidBossEntity(activeRaid, state.bossHitFlash, state.bossTelegraphProgress, t, labelPaint, atlas)
            }

            // 10d. Online Party Teammates
            for (mate in partyTeammates) {
                drawPartyTeammate(mate, t, labelPaint, atlas)
            }

            // 11. Active Target Highlight Ring
            state.nearbyTarget?.let { target ->
                drawTargetRing(target, t)
            }

            // 11b. Special Aether Skill Shockwave
            drawSpecialSkillWave(state.playerX, state.playerY, state.skillFlashTimer)

            // 12. Player Character + Tool/Weapon Swing Arc
            drawPlayerCharacter(state, labelPaint, atlas)

            // 12b. Waypoint Directional Guide Arrow
            state.waypoint?.let { wp ->
                drawWaypointGuideArrow(state.playerX, state.playerY, wp, t, labelPaint)
            }

            // 13. Ambient Sunbeams & Fireflies
            drawAmbientAtmosphere(t)

            // 14. Floating Reward Popups
            for (pop in state.popups) {
                val progress = (pop.ageSeconds / 1.45f).coerceIn(0f, 1f)
                val alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
                val rise = progress * 55f
                popupPaint.color = pop.colorHex.toInt()
                popupPaint.alpha = alpha
                drawContext.canvas.nativeCanvas.drawText(
                    pop.text,
                    pop.worldX,
                    pop.worldY - rise,
                    popupPaint
                )
            }
        }
    }
}

private fun DrawScope.drawTerrainAndBiomes(t: Float, atlas: GameSpriteAtlas) {
    // Rich hand-painted sunlit meadow base (seamless tiled texture)
    drawRect(
        brush = atlas.grassBrush,
        topLeft = Offset.Zero,
        size = Size(WorldBounds.WIDTH, WorldBounds.HEIGHT)
    )

    // Forest floor biome shade (North-West)
    drawOval(
        color = Color(0xFF1A3D24).copy(alpha = 0.36f),
        topLeft = Offset(30f, 20f),
        size = Size(780f, 470f)
    )

    // Crystal quarry slate plateau (North-East)
    drawOval(
        color = Color(0xFF4A535E).copy(alpha = 0.78f),
        topLeft = Offset(1380f, 55f),
        size = Size(760f, 495f)
    )
    drawOval(
        color = Color(0xFF6B737E).copy(alpha = 0.42f),
        topLeft = Offset(1460f, 110f),
        size = Size(580f, 360f)
    )

    // Homestead warm sunlit highlight (Center-North)
    drawRoundRect(
        color = Color(0xFF9BE06A).copy(alpha = 0.14f),
        topLeft = Offset(775f, 145f),
        size = Size(510f, 405f),
        cornerRadius = CornerRadius(48f, 48f)
    )

    // Decorative wildflower tufts scattered deterministically
    val flowers = listOf(
        Offset(830f, 640f) to Color(0xFFF6D55C),
        Offset(860f, 665f) to Color(0xFFFF8A65),
        Offset(910f, 940f) to Color(0xFFF7F2E4),
        Offset(1140f, 975f) to Color(0xFFF6D55C),
        Offset(1460f, 700f) to Color(0xFF80DEEA),
        Offset(770f, 1080f) to Color(0xFFFF8A65),
        Offset(1320f, 1150f) to Color(0xFFF6D55C),
        Offset(660f, 420f) to Color(0xFFF7F2E4)
    )
    val sway = sin(t * 2.2f) * 2.5f
    for ((pos, col) in flowers) {
        drawCircle(Color(0xFF2D5B34), radius = 12f, center = pos)
        drawCircle(col, radius = 4.5f, center = Offset(pos.x - 5f + sway, pos.y - 4f))
        drawCircle(col, radius = 4f, center = Offset(pos.x + 5f + sway, pos.y + 2f))
    }

    // Perimeter valley stone border
    drawRect(
        color = Color(0xFF203827),
        topLeft = Offset(12f, 12f),
        size = Size(WorldBounds.WIDTH - 24f, WorldBounds.HEIGHT - 24f),
        style = Stroke(width = 24f)
    )
}

private fun DrawScope.drawVillageRoads(atlas: GameSpriteAtlas) {
    val roadBorder = Color(0xFF8C6E45)

    // Main North-South avenue from House to Village Plaza
    drawRoundRect(roadBorder, Offset(972f, 420f), Size(96f, 460f), CornerRadius(30f, 30f))
    drawRoundRect(atlas.cobbleBrush, Offset(980f, 426f), Size(80f, 448f), CornerRadius(26f, 26f))

    // East-West road connecting Farm, Plaza, Trade Board, and Pier
    drawRoundRect(roadBorder, Offset(540f, 760f), Size(1060f, 88f), CornerRadius(32f, 32f))
    drawRoundRect(atlas.cobbleBrush, Offset(546f, 768f), Size(1048f, 72f), CornerRadius(26f, 26f))

    // Plaza cobblestone circle
    drawCircle(roadBorder, radius = 152f, center = Offset(1180f, 785f))
    drawCircle(atlas.cobbleBrush, radius = 142f, center = Offset(1180f, 785f))
    drawCircle(Color(0xFFE0C89A).copy(alpha = 0.55f), radius = 92f, center = Offset(1180f, 785f), style = Stroke(4f))

    // Trail to Forest & Quarry
    drawRoundRect(atlas.cobbleBrush, Offset(620f, 315f), Size(380f, 46f), CornerRadius(20f, 20f), alpha = 0.85f)
    drawRoundRect(atlas.cobbleBrush, Offset(1040f, 315f), Size(430f, 46f), CornerRadius(20f, 20f), alpha = 0.85f)
}

private fun DrawScope.drawLakeAndPier(t: Float, atlas: GameSpriteAtlas) {
    // Sandy shore rim
    drawOval(
        color = Color(0xFFD9C08B),
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X - 24f,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y - 24f
        ),
        size = Size((WorldBounds.LAKE_RADIUS_X + 24f) * 2f, (WorldBounds.LAKE_RADIUS_Y + 24f) * 2f)
    )
    // Hand-painted turquoise lake water texture
    drawOval(
        brush = atlas.waterBrush,
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y
        ),
        size = Size(WorldBounds.LAKE_RADIUS_X * 2f, WorldBounds.LAKE_RADIUS_Y * 2f)
    )

    // Animated water ripples & fish shadow
    val r1 = 22f + ((t * 20f) % 36f)
    val a1 = (1f - ((t * 20f) % 36f) / 36f) * 0.55f
    drawCircle(
        color = Color.White.copy(alpha = a1),
        radius = r1,
        center = Offset(1855f, 1020f),
        style = Stroke(3f)
    )
    val fishX = 1860f + cos(t * 0.9f) * 75f
    val fishY = 1120f + sin(t * 1.4f) * 40f
    drawOval(Color(0xFF104960).copy(alpha = 0.55f), Offset(fishX - 16f, fishY - 7f), Size(32f, 14f))

    // Wooden Fishing Pier extending onto the water
    drawRoundRect(
        color = Color(0xFF5D3A1F),
        topLeft = Offset(1555f, 950f),
        size = Size(205f, 74f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    for (i in 0..8) {
        val plankX = 1562f + i * 22f
        drawRect(Color(0xFF8C5A32), Offset(plankX, 956f), Size(18f, 62f))
    }
    // Pier posts
    val posts = listOf(Offset(1568f, 954f), Offset(1568f, 1018f), Offset(1748f, 954f), Offset(1748f, 1018f))
    for (p in posts) {
        drawCircle(Color(0xFF472A14), 8f, p)
        drawCircle(Color(0xFFB37A48), 5f, p)
    }
}

private fun DrawScope.drawFarmZone(plots: List<FarmPlotState>, t: Float, atlas: GameSpriteAtlas) {
    // Timber border surrounding the 8 plots
    drawRoundRect(
        color = Color(0xFF704A28),
        topLeft = Offset(240f, 495f),
        size = Size(455f, 255f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 8f)
    )

    for (coord in WorldLayout.farmPlotCoords) {
        val plot = plots.firstOrNull { it.plotIndex == coord.plotIndex }
        val soilColor = if (plot?.watered == true) Color(0xFF4E311E) else Color(0xFF7B5032)
        drawRoundRect(
            color = Color(0xFF4A2E1A),
            topLeft = Offset(coord.x - 42f, coord.y - 38f),
            size = Size(84f, 76f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = soilColor,
            topLeft = Offset(coord.x - 37f, coord.y - 33f),
            size = Size(74f, 66f),
            cornerRadius = CornerRadius(9f, 9f)
        )
        for (row in -1..1) {
            drawLine(
                color = Color(0xFF3A2313).copy(alpha = 0.45f),
                start = Offset(coord.x - 28f, coord.y + row * 16f),
                end = Offset(coord.x + 28f, coord.y + row * 16f),
                strokeWidth = 3f
            )
        }

        if (plot != null && plot.stage > 0) {
            val sway = sin(t * 3f + coord.plotIndex) * 2.5f
            val cropSprite = when (plot.cropId) {
                "carrot_seed" -> atlas.cropCarrot
                "pumpkin_seed" -> atlas.cropPumpkin
                else -> atlas.cropWheat
            }
            when (plot.stage) {
                1 -> {
                    for (dx in listOf(-16f, 0f, 16f)) {
                        drawCircle(Color(0xFF5AD47A), 6f, Offset(coord.x + dx, coord.y))
                    }
                }
                2 -> {
                    drawSprite(cropSprite, coord.x + sway * 0.5f, coord.y + 18f, targetHeight = 42f, alpha = 0.88f)
                }
                3 -> {
                    drawSprite(cropSprite, coord.x + sway, coord.y + 22f, targetHeight = 64f)
                    val pulse = 0.55f + 0.45f * sin(t * 5f + coord.plotIndex)
                    drawCircle(Color(0xFFFFF3B0).copy(alpha = pulse), 5.5f, Offset(coord.x + 22f, coord.y - 26f))
                }
            }
        }
    }
}

private fun DrawScope.drawPastureZone(atlas: GameSpriteAtlas) {
    // Lush clover pasture highlight
    drawRoundRect(
        color = Color(0xFF8BD86A).copy(alpha = 0.16f),
        topLeft = Offset(WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_TOP),
        size = Size(WorldBounds.PASTURE_RIGHT - WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_BOTTOM - WorldBounds.PASTURE_TOP),
        cornerRadius = CornerRadius(24f, 24f)
    )
    // Wooden fence perimeter
    drawRoundRect(
        color = Color(0xFF7D4E24),
        topLeft = Offset(WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_TOP),
        size = Size(WorldBounds.PASTURE_RIGHT - WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_BOTTOM - WorldBounds.PASTURE_TOP),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 10f)
    )
    // HD Hand-Painted Red Barn on left edge of pasture
    val bx = 310f
    val by = 1042f
    drawOval(Color(0xFF132617).copy(alpha = 0.42f), Offset(bx - 64f, by - 22f), Size(128f, 36f))
    drawSprite(atlas.farmBarn, cx = bx, bottomY = by, targetHeight = 132f)
}

private fun DrawScope.drawPlayerHouse(level: Int, t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    val cx = WorldBounds.HOUSE_X
    val cy = WorldBounds.HOUSE_Y

    val (sprite, height) = when (level) {
        1 -> atlas.houseTent to 135f
        2 -> atlas.houseCottage to 165f
        3 -> atlas.houseCottage to 185f
        4 -> atlas.houseVilla to 215f
        5 -> atlas.houseVilla to 235f
        else -> atlas.housePalace to 275f
    }

    val footprintW = height * 0.95f
    drawOval(
        color = Color(0xFF102616).copy(alpha = 0.44f),
        topLeft = Offset(cx - footprintW / 2f, cy + 28f),
        size = Size(footprintW, 54f)
    )
    drawSprite(sprite, cx = cx, bottomY = cy + 64f, targetHeight = height)

    if (level >= 6) {
        val glow = 0.45f + 0.45f * sin(t * 3.5f)
        drawCircle(Color(0xFFFFF1A8).copy(alpha = glow), 18f, Offset(cx, cy - height * 0.72f))
    }

    val tierName = GameCatalog.houseTiers.firstOrNull { it.level == level }?.name ?: "Rumah Lv.$level"
    drawContext.canvas.nativeCanvas.drawText("$tierName (Lv.$level)", cx, cy + 92f, labelPaint)
}

private fun DrawScope.drawEstateStructures(builtIds: List<String>, t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    for (struct in GameCatalog.structures) {
        if (!builtIds.contains(struct.id)) continue
        val x = struct.worldX
        val y = struct.worldY
        drawOval(Color(0xFF14291A).copy(alpha = 0.42f), Offset(x - 44f, y + 14f), Size(88f, 28f))
        val sprite = when (struct.id) {
            "windmill" -> atlas.structWindmill
            "forge" -> atlas.structForge
            "watchtower" -> atlas.structWatchtower
            else -> atlas.structMonument
        }
        drawSprite(sprite, cx = x, bottomY = y + 32f, targetHeight = 126f)
        if (struct.id == "monument") {
            drawCircle(Color(0xFFE0C8FF).copy(alpha = 0.30f + 0.25f * sin(t * 4f)), 32f, Offset(x, y - 34f))
        }
        drawContext.canvas.nativeCanvas.drawText(struct.name, x, y + 54f, labelPaint)
    }
}

private fun DrawScope.drawVillageLandmarks(t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    // Player Trade Plaza Stall
    val tx = WorldBounds.TRADE_BOARD_X
    val ty = WorldBounds.TRADE_BOARD_Y
    drawOval(Color(0xFF223526).copy(alpha = 0.4f), Offset(tx - 46f, ty + 20f), Size(92f, 26f))
    drawRoundRect(Color(0xFF7D4B28), Offset(tx - 42f, ty - 8f), Size(84f, 40f), CornerRadius(6f, 6f))
    for (i in 0..4) {
        val c = if (i % 2 == 0) Color(0xFFE05D44) else Color(0xFFF7F2E4)
        drawRect(c, Offset(tx - 46f + i * 18.4f, ty - 34f), Size(18.4f, 26f))
    }
    drawContext.canvas.nativeCanvas.drawText("Pasar Trade", tx, ty + 56f, labelPaint)

    // Sovereign Leaderboard Monument (HD Obelisk)
    val rx = WorldBounds.RANK_MONUMENT_X
    val ry = WorldBounds.RANK_MONUMENT_Y
    drawOval(Color(0xFF182A1E).copy(alpha = 0.44f), Offset(rx - 38f, ry + 14f), Size(76f, 24f))
    drawSprite(atlas.structMonument, cx = rx, bottomY = ry + 32f, targetHeight = 112f)
    val pulse = 0.25f + 0.2f * sin(t * 3f)
    drawCircle(Color(0xFFF2C14E).copy(alpha = pulse), 26f, Offset(rx, ry - 32f))
    drawContext.canvas.nativeCanvas.drawText("Tugu Penguasa", rx, ry + 54f, labelPaint)
}

private fun DrawScope.drawResourceNode(node: ResourceNode, t: Float, atlas: GameSpriteAtlas) {
    val shake = if (node.shakeTimer > 0f) sin(node.shakeTimer * 55f) * 6f else 0f
    val x = node.x + shake
    val y = node.y

    if (node.isTree) {
        val sway = sin(t * 1.8f + node.x * 0.01f) * 2.5f
        drawOval(Color(0xFF112617).copy(alpha = 0.44f), Offset(x - 36f, y + 12f), Size(72f, 26f))
        val (treeSprite, tint) = when (node.kind) {
            ResourceNodeKind.PINE_TREE -> atlas.treePine to null
            ResourceNodeKind.OAK_TREE -> atlas.treeOak to null
            else -> atlas.treeOak to Color(0xFFD98A32).copy(alpha = 0.24f)
        }
        drawSprite(treeSprite, cx = x + sway, bottomY = y + 28f, targetHeight = 118f, tintOverlay = tint)
    } else {
        drawOval(Color(0xFF141B22).copy(alpha = 0.46f), Offset(x - 34f, y + 12f), Size(68f, 24f))
        val (rockSprite, tint) = when (node.kind) {
            ResourceNodeKind.CRYSTAL_VEIN -> atlas.rockCrystal to null
            ResourceNodeKind.GOLD_VEIN -> atlas.rockOre to Color(0xFFF2C14E).copy(alpha = 0.26f)
            else -> atlas.rockOre to null
        }
        drawSprite(rockSprite, cx = x, bottomY = y + 24f, targetHeight = 76f, tintOverlay = tint)
        if (node.kind == ResourceNodeKind.CRYSTAL_VEIN || node.kind == ResourceNodeKind.GOLD_VEIN) {
            val shimmer = 0.35f + 0.55f * sin(t * 4.5f + node.x)
            drawCircle(Color.White.copy(alpha = shimmer), 4f, Offset(x + 12f, y - 22f))
        }
    }

    // Mini HP bar when partially damaged
    if (node.hp < node.maxHp) {
        val ratio = node.hp.toFloat() / node.maxHp.toFloat()
        drawRoundRect(Color(0xFF121F18), Offset(x - 24f, y - 72f), Size(48f, 8f), CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF3CCB7F), Offset(x - 23f, y - 71f), Size(46f * ratio, 6f), CornerRadius(3f, 3f))
    }
}

private fun DrawScope.drawDepletedStump(node: ResourceNode) {
    if (node.isTree) {
        drawOval(Color(0xFF5D3A1F), Offset(node.x - 14f, node.y + 8f), Size(28f, 16f))
        drawOval(Color(0xFFC49463), Offset(node.x - 10f, node.y + 10f), Size(20f, 10f))
    } else {
        drawOval(Color(0xFF4B525A).copy(alpha = 0.65f), Offset(node.x - 16f, node.y + 8f), Size(32f, 14f))
    }
}

private fun DrawScope.drawLivestock(anim: AnimalWorldPos, ready: Boolean, t: Float, atlas: GameSpriteAtlas) {
    val hop = kotlin.math.abs(sin(t * 5f + anim.x * 0.05f)) * 4f
    val x = anim.x
    val y = anim.y - hop

    drawOval(Color(0xFF142B19).copy(alpha = 0.38f), Offset(anim.x - 20f, anim.y + 10f), Size(40f, 14f))

    val (sprite, h) = when (anim.animalType) {
        "chicken" -> atlas.animalChicken to 44f
        "sheep" -> atlas.animalSheep to 54f
        "cow" -> atlas.animalCow to 62f
        else -> atlas.animalStag to 72f
    }
    drawSprite(sprite, cx = x, bottomY = y + 20f, targetHeight = h, flipX = !anim.facingRight)

    if (ready) {
        val bob = sin(t * 6f) * 3f
        drawCircle(Color(0xFFF2C14E), 9f, Offset(x, y - h + 12f + bob))
        drawCircle(Color(0xFF121F18), 4f, Offset(x, y - h + 12f + bob))
    }
}

private fun DrawScope.drawVillagerNpc(npc: NpcDef, t: Float, labelPaint: Paint, subPaint: Paint, atlas: GameSpriteAtlas) {
    val bob = sin(t * 2.6f + npc.worldX * 0.02f) * 2.2f
    val x = npc.worldX
    val y = npc.worldY + bob

    drawOval(Color(0xFF132619).copy(alpha = 0.44f), Offset(x - 22f, npc.worldY + 12f), Size(44f, 16f))
    val (sprite, tint) = when (npc.id) {
        "elder_arya" -> atlas.npcElder to null
        "smith_raka" -> atlas.npcSmith to null
        "merchant_sari" -> atlas.npcMerchant to null
        "angler_laras" -> atlas.npcMerchant to Color(0xFF3BB8D8).copy(alpha = 0.18f)
        else -> atlas.npcSmith to Color(0xFFD84339).copy(alpha = 0.16f)
    }
    drawSprite(sprite, cx = x, bottomY = y + 24f, targetHeight = 82f, tintOverlay = tint)

    drawContext.canvas.nativeCanvas.drawText(npc.name, x, npc.worldY + 46f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText(npc.role, x, npc.worldY - 62f, subPaint)
}

private fun DrawScope.drawTargetRing(target: NearbyTarget, t: Float) {
    val pulse = 1f + 0.14f * sin(t * 6f)
    val isHostile = target is NearbyTarget.Monster || target is NearbyTarget.RaidBoss
    val ringRadius = if (target is NearbyTarget.RaidBoss) 96f else 42f
    val outerColor = if (isHostile) Color(0xFFFF5252) else Color(0xFFF2C14E)
    val fillColor = if (isHostile) Color(0xFFFF5252) else Color(0xFF3CCB7F)
    drawCircle(
        color = outerColor.copy(alpha = 0.85f),
        radius = ringRadius * pulse,
        center = Offset(target.worldX, target.worldY + 6f),
        style = Stroke(width = 4.5f)
    )
    drawCircle(
        color = fillColor.copy(alpha = 0.22f),
        radius = (ringRadius - 6f) * pulse,
        center = Offset(target.worldX, target.worldY + 6f)
    )
}

private fun DrawScope.drawPlayerCharacter(state: GameWorldUiState, labelPaint: Paint, atlas: GameSpriteAtlas) {
    val cx = state.playerX
    val cy = state.playerY
    val bob = if (state.moving) kotlin.math.abs(sin(state.walkPhase)) * 5f else sin(state.worldTime * 3f) * 1.6f

    // Ground shadow
    drawOval(Color(0xFF0E2014).copy(alpha = 0.48f), Offset(cx - 24f, cy + 12f), Size(48f, 16f))

    // Cosmetic Aura Ring underneath hero
    when (state.save.appearance.auraId) {
        "aura_leaf" -> drawOval(Color(0xFF3CCB7F).copy(alpha = 0.30f), Offset(cx - 34f, cy + 4f), Size(68f, 24f))
        "aura_gold" -> drawOval(Color(0xFFF2C14E).copy(alpha = 0.45f), Offset(cx - 36f, cy + 3f), Size(72f, 26f), style = Stroke(3.5f))
        "aura_aether" -> drawOval(Color(0xFFA77BFF).copy(alpha = 0.50f), Offset(cx - 38f, cy + 2f), Size(76f, 28f), style = Stroke(3.5f))
    }

    // HD Hand-Painted Hero Sprite
    drawSprite(
        bitmap = atlas.hero,
        cx = cx,
        bottomY = cy + 24f - bob,
        targetHeight = 86f,
        flipX = state.facingX < -0.15f,
        hitFlash = state.playerHitFlash > 0f
    )

    // Golden Sword Swing Slash Arc
    if (state.swingTimer > 0f) {
        val dir = if (state.facingX < -0.15f) -1f else 1f
        val slashAlpha = (state.swingTimer / 0.26f).coerceIn(0f, 1f)
        drawArc(
            color = Color(0xFFFFE588).copy(alpha = slashAlpha * 0.9f),
            startAngle = if (dir > 0f) -65f else 115f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(cx - 52f + dir * 16f, cy - 58f),
            size = Size(104f, 92f),
            style = Stroke(width = 8f * slashAlpha + 2f, cap = StrokeCap.Round)
        )
    }

    drawContext.canvas.nativeCanvas.drawText(state.save.displayName, cx, cy + 46f, labelPaint)
}

private fun DrawScope.drawAmbientAtmosphere(t: Float) {
    // Gentle warm fireflies / sunlit pollen drifting across valley
    for (i in 0..11) {
        val fx = ((i * 217f + t * (14f + (i % 3) * 5f)) % WorldBounds.WIDTH)
        val fy = 160f + (i * 113f % 1080f) + sin(t * 2f + i) * 18f
        val alpha = 0.25f + 0.35f * sin(t * 3.2f + i * 1.3f)
        drawCircle(Color(0xFFFFF5B8).copy(alpha = alpha), 4.5f, Offset(fx, fy))
    }
}
