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
            drawTerrainAndBiomes(t)
            drawExpandedFrontierBiomes(t, labelPaint)

            // 2. Cobblestone Village Paths & Courtyard
            drawVillageRoads()

            // 3. Turquoise Lake, Ripples & Wooden Fishing Pier
            drawLakeAndPier(t)

            // 4. Farm Terraces (8 Interactive Plots)
            drawFarmZone(state.save.farmPlots, t)

            // 5. Fenced Pasture & Wooden Barn
            drawPastureZone()

            // 6. Player House (6 Architectural Tiers) & Built Estate Structures
            drawPlayerHouse(state.save.houseLevel.toInt(), t, labelPaint)
            drawEstateStructures(state.save.structures, t, labelPaint)

            // 7. Village Square Landmarks (Trade Board & Sovereign Monument)
            drawVillageLandmarks(t, labelPaint)

            // 8. Resource Nodes (Forest Trees & Crystal Quarry Rocks)
            for (node in state.nodes) {
                if (!node.isDepleted) {
                    drawResourceNode(node, t)
                } else {
                    drawDepletedStump(node)
                }
            }

            // 9. Animated Livestock inside Pasture
            for (anim in state.animalPositions) {
                val animState = state.save.animals.firstOrNull { it.animalId == anim.animalId }
                val ready = animState != null && nowMs >= animState.readyAtMs
                drawLivestock(anim, ready, t)
            }

            // 10. Villager NPCs
            for (npc in GameCatalog.npcs) {
                drawVillagerNpc(npc, t, labelPaint, subPaint)
            }

            // 10b. Patrolling Frontier Monsters (Rimba Goblin, Reruntuhan Golem, Kawah Naga)
            for (mon in state.monsters) {
                drawWorldMonster(mon, t, labelPaint)
            }

            // 10c. Active Multiplayer Raid Boss inside Kawah Naga
            if (activeRaid != null) {
                drawRaidBossEntity(activeRaid, state.bossHitFlash, state.bossTelegraphProgress, t, labelPaint)
            }

            // 10d. Online Party Teammates
            for (mate in partyTeammates) {
                drawPartyTeammate(mate, t, labelPaint)
            }

            // 11. Active Target Highlight Ring
            state.nearbyTarget?.let { target ->
                drawTargetRing(target, t)
            }

            // 11b. Special Aether Skill Shockwave
            drawSpecialSkillWave(state.playerX, state.playerY, state.skillFlashTimer)

            // 12. Player Character + Tool/Weapon Swing Arc
            drawPlayerCharacter(state, labelPaint)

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

private fun DrawScope.drawTerrainAndBiomes(t: Float) {
    // Rich sunlit meadow base
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF457D46), Color(0xFF538E4C), Color(0xFF3E7242))
        ),
        topLeft = Offset.Zero,
        size = Size(WorldBounds.WIDTH, WorldBounds.HEIGHT)
    )

    // Forest floor biome (North-West)
    drawOval(
        color = Color(0xFF2E5C38).copy(alpha = 0.72f),
        topLeft = Offset(30f, 20f),
        size = Size(780f, 470f)
    )

    // Crystal quarry slate plateau (North-East)
    drawOval(
        color = Color(0xFF565E68).copy(alpha = 0.85f),
        topLeft = Offset(1380f, 55f),
        size = Size(760f, 495f)
    )
    drawOval(
        color = Color(0xFF6B737E).copy(alpha = 0.5f),
        topLeft = Offset(1460f, 110f),
        size = Size(580f, 360f)
    )

    // Homestead golden lawn terrace (Center-North)
    drawRoundRect(
        color = Color(0xFF639D52),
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

private fun DrawScope.drawVillageRoads() {
    val roadColor = Color(0xFFC5A879)
    val roadBorder = Color(0xFF9C7E52)

    // Main North-South avenue from House to Village Plaza
    drawRoundRect(roadBorder, Offset(972f, 420f), Size(96f, 460f), CornerRadius(30f, 30f))
    drawRoundRect(roadColor, Offset(980f, 426f), Size(80f, 448f), CornerRadius(26f, 26f))

    // East-West road connecting Farm, Plaza, Trade Board, and Pier
    drawRoundRect(roadBorder, Offset(540f, 760f), Size(1060f, 88f), CornerRadius(32f, 32f))
    drawRoundRect(roadColor, Offset(546f, 768f), Size(1048f, 72f), CornerRadius(26f, 26f))

    // Plaza cobblestone circle
    drawCircle(roadBorder, radius = 152f, center = Offset(1180f, 785f))
    drawCircle(Color(0xFFD2B88C), radius = 142f, center = Offset(1180f, 785f))
    drawCircle(Color(0xFFB59668), radius = 92f, center = Offset(1180f, 785f), style = Stroke(4f))

    // Trail to Forest & Quarry
    drawRoundRect(roadColor.copy(alpha = 0.72f), Offset(620f, 315f), Size(380f, 46f), CornerRadius(20f, 20f))
    drawRoundRect(roadColor.copy(alpha = 0.72f), Offset(1040f, 315f), Size(430f, 46f), CornerRadius(20f, 20f))
}

private fun DrawScope.drawLakeAndPier(t: Float) {
    // Sandy shore rim
    drawOval(
        color = Color(0xFFD9C08B),
        topLeft = Offset(
            WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X - 24f,
            WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y - 24f
        ),
        size = Size((WorldBounds.LAKE_RADIUS_X + 24f) * 2f, (WorldBounds.LAKE_RADIUS_Y + 24f) * 2f)
    )
    // Turquoise deep water
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF42C5E2), Color(0xFF228EB0), Color(0xFF176685)),
            center = Offset(WorldBounds.LAKE_CENTER_X - 40f, WorldBounds.LAKE_CENTER_Y - 30f),
            radius = WorldBounds.LAKE_RADIUS_X
        ),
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

private fun DrawScope.drawFarmZone(plots: List<FarmPlotState>, t: Float) {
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
        // Furrow lines
        for (row in -1..1) {
            drawLine(
                color = Color(0xFF3A2313).copy(alpha = 0.45f),
                start = Offset(coord.x - 28f, coord.y + row * 16f),
                end = Offset(coord.x + 28f, coord.y + row * 16f),
                strokeWidth = 3f
            )
        }

        if (plot != null && plot.stage > 0) {
            val cropDef = GameCatalog.cropBySeedId[plot.cropId]
            val cropColor = Color(cropDef?.colorHex ?: 0xFFE8C85A)
            val sway = sin(t * 3f + coord.plotIndex) * 2.5f
            when (plot.stage) {
                1 -> {
                    for (dx in listOf(-16f, 0f, 16f)) {
                        drawCircle(Color(0xFF5AD47A), 6f, Offset(coord.x + dx, coord.y))
                    }
                }
                2 -> {
                    for (dx in listOf(-18f, 0f, 18f)) {
                        drawLine(Color(0xFF3DA658), Offset(coord.x + dx, coord.y + 10f), Offset(coord.x + dx + sway, coord.y - 12f), 5f, StrokeCap.Round)
                        drawCircle(Color(0xFF57D473), 9f, Offset(coord.x + dx + sway, coord.y - 12f))
                    }
                }
                3 -> {
                    // Ripe lush glowing crop
                    for (dx in listOf(-18f, 0f, 18f)) {
                        drawLine(Color(0xFF3DA658), Offset(coord.x + dx, coord.y + 14f), Offset(coord.x + dx + sway, coord.y - 14f), 6f, StrokeCap.Round)
                        drawCircle(cropColor, 11.5f, Offset(coord.x + dx + sway, coord.y - 14f))
                    }
                    // Ready sparkle
                    val pulse = 0.55f + 0.45f * sin(t * 5f + coord.plotIndex)
                    drawCircle(Color(0xFFFFF3B0).copy(alpha = pulse), 5f, Offset(coord.x + 22f, coord.y - 24f))
                }
            }
        }
    }
}

private fun DrawScope.drawPastureZone() {
    // Lush clover pasture
    drawRoundRect(
        color = Color(0xFF5CA14E),
        topLeft = Offset(WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_TOP),
        size = Size(WorldBounds.PASTURE_RIGHT - WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_BOTTOM - WorldBounds.PASTURE_TOP),
        cornerRadius = CornerRadius(24f, 24f)
    )
    // Wooden fence perimeter
    drawRoundRect(
        color = Color(0xFF8B5A2B),
        topLeft = Offset(WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_TOP),
        size = Size(WorldBounds.PASTURE_RIGHT - WorldBounds.PASTURE_LEFT, WorldBounds.PASTURE_BOTTOM - WorldBounds.PASTURE_TOP),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 10f)
    )
    // Cozy Red Barn on left edge of pasture
    val bx = 260f
    val by = 965f
    drawRoundRect(Color(0xFF213624).copy(alpha = 0.45f), Offset(bx - 6f, by + 48f), Size(112f, 34f), CornerRadius(14f, 14f))
    drawRoundRect(Color(0xFFB84336), Offset(bx, by), Size(100f, 66f), CornerRadius(8f, 8f))
    val roof = Path().apply {
        moveTo(bx - 12f, by + 8f)
        lineTo(bx + 50f, by - 34f)
        lineTo(bx + 112f, by + 8f)
        close()
    }
    drawPath(roof, Color(0xFF6B2822))
    drawRect(Color(0xFFF2E6D0), Offset(bx + 36f, by + 26f), Size(28f, 40f))
    drawLine(Color(0xFF6B2822), Offset(bx + 36f, by + 26f), Offset(bx + 64f, by + 66f), 3f)
    drawLine(Color(0xFF6B2822), Offset(bx + 64f, by + 26f), Offset(bx + 36f, by + 66f), 3f)
}

private fun DrawScope.drawPlayerHouse(level: Int, t: Float, labelPaint: Paint) {
    val cx = WorldBounds.HOUSE_X
    val cy = WorldBounds.HOUSE_Y

    // Ground shadow
    val footprintW = 130f + level * 22f
    drawOval(
        color = Color(0xFF1A3320).copy(alpha = 0.42f),
        topLeft = Offset(cx - footprintW / 2f, cy + 28f),
        size = Size(footprintW, 56f)
    )

    when (level) {
        1 -> {
            // Pioneer Tent
            val tent = Path().apply {
                moveTo(cx - 58f, cy + 44f)
                lineTo(cx, cy - 38f)
                lineTo(cx + 58f, cy + 44f)
                close()
            }
            drawPath(tent, Color(0xFFE6D4A7))
            val door = Path().apply {
                moveTo(cx - 16f, cy + 44f)
                lineTo(cx, cy + 4f)
                lineTo(cx + 16f, cy + 44f)
                close()
            }
            drawPath(door, Color(0xFF423020))
        }
        2 -> {
            // Timber Cabin
            drawRoundRect(Color(0xFF9C6639), Offset(cx - 66f, cy - 12f), Size(132f, 68f), CornerRadius(8f, 8f))
            val roof = Path().apply {
                moveTo(cx - 80f, cy - 6f)
                lineTo(cx, cy - 64f)
                lineTo(cx + 80f, cy - 6f)
                close()
            }
            drawPath(roof, Color(0xFFB85A34))
            drawRect(Color(0xFF523018), Offset(cx - 16f, cy + 16f), Size(32f, 40f))
            drawRect(Color(0xFFFFE082), Offset(cx + 26f, cy + 6f), Size(22f, 20f))
        }
        3 -> {
            // Stone Hearth Cottage
            drawRoundRect(Color(0xFF8B959E), Offset(cx - 78f, cy - 18f), Size(156f, 76f), CornerRadius(8f, 8f))
            drawRect(Color(0xFF636B73), Offset(cx + 42f, cy - 76f), Size(22f, 42f)) // Chimney
            val smokeY = cy - 86f - ((t * 22f) % 34f)
            drawCircle(Color.White.copy(alpha = 0.45f), 11f, Offset(cx + 53f + sin(t * 2f) * 5f, smokeY))
            val roof = Path().apply {
                moveTo(cx - 92f, cy - 12f)
                lineTo(cx, cy - 78f)
                lineTo(cx + 92f, cy - 12f)
                close()
            }
            drawPath(roof, Color(0xFFD16036))
            drawRect(Color(0xFF5A371E), Offset(cx - 18f, cy + 16f), Size(36f, 42f))
            drawRect(Color(0xFFFFE082), Offset(cx - 58f, cy + 4f), Size(24f, 22f))
            drawRect(Color(0xFFFFE082), Offset(cx + 34f, cy + 4f), Size(24f, 22f))
        }
        4 -> {
            // Noble Villa
            drawRoundRect(Color(0xFFF0E4C8), Offset(cx - 94f, cy - 32f), Size(188f, 92f), CornerRadius(10f, 10f))
            drawRect(Color(0xFF7D4B28), Offset(cx - 94f, cy + 8f), Size(188f, 8f))
            val roof = Path().apply {
                moveTo(cx - 108f, cy - 26f)
                lineTo(cx, cy - 94f)
                lineTo(cx + 108f, cy - 26f)
                close()
            }
            drawPath(roof, Color(0xFF287354))
            drawRoundRect(Color(0xFF6B3E20), Offset(cx - 20f, cy + 16f), Size(40f, 44f), CornerRadius(6f, 6f))
            for (wx in listOf(-68f, -38f, 38f, 68f)) {
                drawRect(Color(0xFFFFE082), Offset(cx + wx - 10f, cy - 18f), Size(20f, 20f))
            }
        }
        5 -> {
            // Duke's Keep
            drawRoundRect(Color(0xFF7C8691), Offset(cx - 105f, cy - 42f), Size(210f, 102f), CornerRadius(8f, 8f))
            // Side Towers
            drawRect(Color(0xFF65707C), Offset(cx - 122f, cy - 72f), Size(42f, 132f))
            drawRect(Color(0xFF65707C), Offset(cx + 80f, cy - 72f), Size(42f, 132f))
            // Banners
            drawRect(Color(0xFF2E9C66), Offset(cx - 110f, cy - 50f), Size(18f, 42f))
            drawRect(Color(0xFF2E9C66), Offset(cx + 92f, cy - 50f), Size(18f, 42f))
            // Arched gate
            drawRoundRect(Color(0xFF472C19), Offset(cx - 24f, cy + 8f), Size(48f, 52f), CornerRadius(22f, 22f))
            drawCircle(Color(0xFFF2C14E), 10f, Offset(cx, cy - 20f))
        }
        else -> {
            // Level 6: Grand Sovereign Palace
            drawRoundRect(Color(0xFFF5ECD8), Offset(cx - 118f, cy - 46f), Size(236f, 108f), CornerRadius(10f, 10f))
            drawRect(Color(0xFFE5D7B8), Offset(cx - 138f, cy - 82f), Size(46f, 144f))
            drawRect(Color(0xFFE5D7B8), Offset(cx + 92f, cy - 82f), Size(46f, 144f))
            // Golden Spires
            val centerSpire = Path().apply {
                moveTo(cx - 56f, cy - 46f)
                lineTo(cx, cy - 128f)
                lineTo(cx + 56f, cy - 46f)
                close()
            }
            drawPath(centerSpire, Color(0xFFF2C14E))
            val leftSpire = Path().apply {
                moveTo(cx - 144f, cy - 82f)
                lineTo(cx - 115f, cy - 122f)
                lineTo(cx - 86f, cy - 82f)
                close()
            }
            drawPath(leftSpire, Color(0xFF2D8C61))
            val rightSpire = Path().apply {
                moveTo(cx + 86f, cy - 82f)
                lineTo(cx + 115f, cy - 122f)
                lineTo(cx + 144f, cy - 82f)
                close()
            }
            drawPath(rightSpire, Color(0xFF2D8C61))
            drawRoundRect(Color(0xFF5D3418), Offset(cx - 26f, cy + 8f), Size(52f, 54f), CornerRadius(24f, 24f))
            val glow = 0.5f + 0.5f * sin(t * 3.5f)
            drawCircle(Color(0xFFFFF1A8).copy(alpha = glow), 16f, Offset(cx, cy - 128f))
        }
    }

    val tierName = GameCatalog.houseTiers.firstOrNull { it.level == level }?.name ?: "Rumah Lv.$level"
    drawContext.canvas.nativeCanvas.drawText("$tierName (Lv.$level)", cx, cy + 88f, labelPaint)
}

private fun DrawScope.drawEstateStructures(builtIds: List<String>, t: Float, labelPaint: Paint) {
    for (struct in GameCatalog.structures) {
        if (!builtIds.contains(struct.id)) continue
        val x = struct.worldX
        val y = struct.worldY
        drawOval(Color(0xFF1A3020).copy(alpha = 0.4f), Offset(x - 36f, y + 18f), Size(72f, 26f))
        when (struct.id) {
            "windmill" -> {
                drawRoundRect(Color(0xFFD9C398), Offset(x - 22f, y - 36f), Size(44f, 66f), CornerRadius(8f, 8f))
                val angle = t * 1.6f
                for (i in 0..3) {
                    val a = angle + i * (PI.toFloat() / 2f)
                    drawLine(
                        color = Color(0xFFF7F2E4),
                        start = Offset(x, y - 22f),
                        end = Offset(x + cos(a) * 38f, y - 22f + sin(a) * 38f),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(Color(0xFF7D4B28), 7f, Offset(x, y - 22f))
            }
            "forge" -> {
                drawRoundRect(Color(0xFF5E656E), Offset(x - 30f, y - 22f), Size(60f, 48f), CornerRadius(8f, 8f))
                val flameR = 11f + sin(t * 9f) * 2.5f
                drawCircle(Color(0xFFFF7043), flameR, Offset(x, y + 4f))
                drawCircle(Color(0xFFFFD54F), flameR * 0.55f, Offset(x, y + 6f))
            }
            "watchtower" -> {
                drawRect(Color(0xFF7D8A96), Offset(x - 20f, y - 54f), Size(40f, 82f))
                drawRect(Color(0xFF54616D), Offset(x - 28f, y - 64f), Size(56f, 18f))
                drawRect(Color(0xFFF2C14E), Offset(x + 12f, y - 82f), Size(18f, 12f))
            }
            "monument" -> {
                drawRoundRect(Color(0xFF8A949E), Offset(x - 28f, y + 4f), Size(56f, 22f), CornerRadius(6f, 6f))
                val crystal = Path().apply {
                    moveTo(x, y - 54f)
                    lineTo(x + 20f, y - 10f)
                    lineTo(x, y + 10f)
                    lineTo(x - 20f, y - 10f)
                    close()
                }
                drawPath(crystal, Color(0xFFA77BFF))
                drawCircle(Color(0xFFE0C8FF).copy(alpha = 0.45f + 0.35f * sin(t * 4f)), 24f, Offset(x, y - 20f))
            }
        }
        drawContext.canvas.nativeCanvas.drawText(struct.name, x, y + 46f, labelPaint)
    }
}

private fun DrawScope.drawVillageLandmarks(t: Float, labelPaint: Paint) {
    // Player Trade Plaza Stall
    val tx = WorldBounds.TRADE_BOARD_X
    val ty = WorldBounds.TRADE_BOARD_Y
    drawOval(Color(0xFF223526).copy(alpha = 0.4f), Offset(tx - 46f, ty + 20f), Size(92f, 26f))
    drawRoundRect(Color(0xFF7D4B28), Offset(tx - 42f, ty - 8f), Size(84f, 40f), CornerRadius(6f, 6f))
    // Striped market awning
    for (i in 0..4) {
        val c = if (i % 2 == 0) Color(0xFFE05D44) else Color(0xFFF7F2E4)
        drawRect(c, Offset(tx - 46f + i * 18.4f, ty - 34f), Size(18.4f, 26f))
    }
    drawContext.canvas.nativeCanvas.drawText("Pasar Trade", tx, ty + 56f, labelPaint)

    // Sovereign Leaderboard Monument
    val rx = WorldBounds.RANK_MONUMENT_X
    val ry = WorldBounds.RANK_MONUMENT_Y
    drawCircle(Color(0xFF7C858E), 32f, Offset(rx, ry + 8f))
    drawCircle(Color(0xFFA6B0BA), 24f, Offset(rx, ry + 4f))
    val pulse = 1f + 0.12f * sin(t * 3f)
    drawCircle(Color(0xFFF2C14E), 15f * pulse, Offset(rx, ry - 16f))
    drawContext.canvas.nativeCanvas.drawText("Tugu Penguasa", rx, ry + 54f, labelPaint)
}

private fun DrawScope.drawResourceNode(node: ResourceNode, t: Float) {
    val shake = if (node.shakeTimer > 0f) sin(node.shakeTimer * 55f) * 6f else 0f
    val x = node.x + shake
    val y = node.y

    if (node.isTree) {
        val sway = sin(t * 1.8f + node.x * 0.01f) * 3f
        drawOval(Color(0xFF1A3320).copy(alpha = 0.42f), Offset(x - 32f, y + 14f), Size(64f, 24f))
        // Trunk
        drawRoundRect(Color(0xFF6B4226), Offset(x - 10f, y - 10f), Size(20f, 38f), CornerRadius(5f, 5f))
        val (foliageDark, foliageLight) = when (node.kind) {
            ResourceNodeKind.PINE_TREE -> Color(0xFF1E5936) to Color(0xFF318A53)
            ResourceNodeKind.OAK_TREE -> Color(0xFF2D6E3B) to Color(0xFF4CA855)
            else -> Color(0xFF5D3A1F) to Color(0xFFA86B34) // Golden-amber Ironwood
        }
        drawCircle(foliageDark, 34f, Offset(x + sway * 0.5f, y - 24f))
        drawCircle(foliageLight, 26f, Offset(x - 8f + sway, y - 34f))
        drawCircle(foliageLight.copy(alpha = 0.85f), 20f, Offset(x + 12f + sway, y - 22f))
    } else {
        // Mineral Rock / Ore Vein
        drawOval(Color(0xFF1E262E).copy(alpha = 0.45f), Offset(x - 32f, y + 12f), Size(64f, 22f))
        val rockPath = Path().apply {
            moveTo(x - 30f, y + 18f)
            lineTo(x - 24f, y - 14f)
            lineTo(x - 2f, y - 26f)
            lineTo(x + 26f, y - 12f)
            lineTo(x + 30f, y + 18f)
            close()
        }
        drawPath(rockPath, Color(0xFF6F7A84))
        val glintColor = when (node.kind) {
            ResourceNodeKind.STONE_ROCK -> Color(0xFFB4BEC7)
            ResourceNodeKind.IRON_VEIN -> Color(0xFF7FA6C9)
            ResourceNodeKind.GOLD_VEIN -> Color(0xFFF2C14E)
            else -> Color(0xFFB888FF)
        }
        drawCircle(glintColor, 7f, Offset(x - 10f, y - 4f))
        drawCircle(glintColor, 6f, Offset(x + 11f, y - 8f))
        drawCircle(glintColor, 5f, Offset(x + 2f, y + 6f))
        if (node.kind == ResourceNodeKind.CRYSTAL_VEIN || node.kind == ResourceNodeKind.GOLD_VEIN) {
            val shimmer = 0.4f + 0.6f * sin(t * 4.5f + node.x)
            drawCircle(Color.White.copy(alpha = shimmer), 3.5f, Offset(x + 10f, y - 10f))
        }
    }

    // Mini HP bar when partially damaged
    if (node.hp < node.maxHp) {
        val ratio = node.hp.toFloat() / node.maxHp.toFloat()
        drawRoundRect(Color(0xFF121F18), Offset(x - 24f, y - 58f), Size(48f, 8f), CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF3CCB7F), Offset(x - 23f, y - 57f), Size(46f * ratio, 6f), CornerRadius(3f, 3f))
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

private fun DrawScope.drawLivestock(anim: AnimalWorldPos, ready: Boolean, t: Float) {
    val hop = kotlin.math.abs(sin(t * 5f + anim.x * 0.05f)) * 4f
    val x = anim.x
    val y = anim.y - hop

    drawOval(Color(0xFF1D3822).copy(alpha = 0.35f), Offset(anim.x - 16f, anim.y + 10f), Size(32f, 12f))

    val bodyColor = Color(GameCatalog.animalByType[anim.animalType]?.colorHex ?: 0xFFF7E5C8)
    when (anim.animalType) {
        "chicken" -> {
            drawCircle(bodyColor, 13f, Offset(x, y))
            drawCircle(Color(0xFFE05252), 4f, Offset(x + if (anim.facingRight) 6f else -6f, y - 12f))
            drawCircle(Color(0xFFF2C14E), 4f, Offset(x + if (anim.facingRight) 13f else -13f, y - 2f))
        }
        "sheep" -> {
            drawCircle(bodyColor, 18f, Offset(x, y))
            drawCircle(Color(0xFF3B322C), 9f, Offset(x + if (anim.facingRight) 15f else -15f, y - 3f))
        }
        "cow" -> {
            drawRoundRect(Color(0xFFF7F2E4), Offset(x - 20f, y - 13f), Size(40f, 26f), CornerRadius(10f, 10f))
            drawCircle(Color(0xFF4B372B), 7f, Offset(x - 6f, y - 2f))
            drawCircle(Color(0xFF4B372B), 5f, Offset(x + 8f, y + 3f))
            drawCircle(Color(0xFFE6C2A8), 9f, Offset(x + if (anim.facingRight) 20f else -20f, y - 5f))
        }
        else -> {
            // Golden Stag
            drawRoundRect(bodyColor, Offset(x - 18f, y - 12f), Size(36f, 24f), CornerRadius(10f, 10f))
            drawCircle(Color(0xFFFFE588), 10f, Offset(x + if (anim.facingRight) 17f else -17f, y - 9f))
            // Glowing golden antlers
            drawLine(Color(0xFFFFF5B8), Offset(x + if (anim.facingRight) 17f else -17f, y - 18f), Offset(x + if (anim.facingRight) 24f else -24f, y - 30f), 3.5f)
            drawLine(Color(0xFFFFF5B8), Offset(x + if (anim.facingRight) 14f else -14f, y - 18f), Offset(x + if (anim.facingRight) 8f else -8f, y - 30f), 3.5f)
        }
    }

    if (ready) {
        val bob = sin(t * 6f) * 3f
        drawCircle(Color(0xFFF2C14E), 9f, Offset(x, y - 28f + bob))
        drawCircle(Color(0xFF121F18), 4f, Offset(x, y - 28f + bob))
    }
}

private fun DrawScope.drawVillagerNpc(npc: NpcDef, t: Float, labelPaint: Paint, subPaint: Paint) {
    val bob = sin(t * 2.6f + npc.worldX * 0.02f) * 2.5f
    val x = npc.worldX
    val y = npc.worldY + bob

    drawOval(Color(0xFF1B3322).copy(alpha = 0.4f), Offset(x - 18f, npc.worldY + 14f), Size(36f, 14f))
    // Cloak body
    drawRoundRect(Color(npc.cloakHex), Offset(x - 15f, y - 10f), Size(30f, 30f), CornerRadius(12f, 12f))
    // Head
    drawCircle(Color(0xFFF3CFA8), 12f, Offset(x, y - 20f))
    // Hair / Hat accent
    drawArc(
        color = Color(0xFF3E291A),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(x - 13f, y - 33f),
        size = Size(26f, 18f)
    )

    drawContext.canvas.nativeCanvas.drawText(npc.name, x, npc.worldY + 42f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText(npc.role, x, npc.worldY - 40f, subPaint)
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

private fun DrawScope.drawPlayerCharacter(state: GameWorldUiState, labelPaint: Paint) {
    drawHeroCharacter(
        cx = state.playerX,
        cy = state.playerY,
        appearance = state.save.appearance,
        facingX = state.facingX,
        facingY = state.facingY,
        walkPhase = state.walkPhase,
        moving = state.moving,
        swingTimer = state.swingTimer,
        worldTime = state.worldTime,
        scale = 1f,
        showShadow = true
    )
    drawContext.canvas.nativeCanvas.drawText(state.save.displayName, state.playerX, state.playerY + 42f, labelPaint)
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
