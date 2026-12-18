package com.example.ui.game

import android.graphics.Paint
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.BossRaidSession
import com.example.data.CharacterAppearance
import com.example.data.CombatCatalog
import com.example.data.MonsterSpecies
import com.example.data.PartyMemberInfo
import com.example.game.WaypointTarget
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import com.example.game.WorldMonster
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawExpandedFrontierBiomes(t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    val roadBorder = Color(0xFF8A6D43)

    // 1. Rimba Goblin (East Frontier: x=2200..3570, y=30..1180)
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF23523C), Color(0xFF1A3F32), Color(0xFF285842)),
            center = Offset(2880f, 600f),
            radius = 780f
        ),
        topLeft = Offset(2200f, 30f),
        size = Size(1370f, 1150f),
        cornerRadius = CornerRadius(64f, 64f)
    )
    // Glowing forest mushrooms & goblin campfires
    val mushCoords = listOf(
        Offset(2380f, 560f), Offset(2690f, 440f), Offset(3120f, 380f),
        Offset(2780f, 840f), Offset(3290f, 710f)
    )
    val glowPulse = 0.45f + 0.35f * sin(t * 3.2f)
    for (p in mushCoords) {
        drawCircle(Color(0xFF4BE08A).copy(alpha = glowPulse * 0.45f), 26f, p)
        drawCircle(Color(0xFF2EE898), 10f, Offset(p.x - 6f, p.y - 3f))
        drawCircle(Color(0xFF7BFFCA), 7f, Offset(p.x + 8f, p.y + 4f))
    }

    // 2. Reruntuhan Golem (South-West Frontier: x=30..1860, y=1390..2365)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF705E44), Color(0xFF5D4D38), Color(0xFF4A3D2D))
        ),
        topLeft = Offset(30f, 1390f),
        size = Size(1830f, 975f),
        cornerRadius = CornerRadius(58f, 58f)
    )
    // Ancient stone ruin pillars & rune tiles
    val ruinPillars = listOf(
        Offset(520f, 1560f), Offset(940f, 1560f), Offset(520f, 1980f),
        Offset(940f, 1980f), Offset(1380f, 1680f), Offset(1380f, 2060f)
    )
    for (p in ruinPillars) {
        drawOval(Color(0xFF231D15).copy(alpha = 0.45f), Offset(p.x - 28f, p.y + 12f), Size(56f, 20f))
        drawRoundRect(Color(0xFF8C8679), Offset(p.x - 20f, p.y - 38f), Size(40f, 54f), CornerRadius(6f, 6f))
        drawRect(Color(0xFFA8A192), Offset(p.x - 24f, p.y - 44f), Size(48f, 12f))
        drawCircle(Color(0xFF64E3FF).copy(alpha = glowPulse), 5f, Offset(p.x, p.y - 14f))
    }

    // 3. Kawah Naga — Arena Raid Bos (South-East Volcanic Basin: x=1900..3570, y=1210..2365)
    drawRoundRect(
        brush = atlas.volcanicBrush,
        topLeft = Offset(1900f, 1210f),
        size = Size(1670f, 1155f),
        cornerRadius = CornerRadius(72f, 72f)
    )
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF5A1D19).copy(alpha = 0.25f), Color(0xFF1A0C12).copy(alpha = 0.55f)),
            center = Offset(WorldBounds.RAID_ARENA_X, WorldBounds.RAID_ARENA_Y),
            radius = 840f
        ),
        topLeft = Offset(1900f, 1210f),
        size = Size(1670f, 1155f),
        cornerRadius = CornerRadius(72f, 72f)
    )
    // Glowing magma fissures
    val lavaAlpha = 0.55f + 0.35f * sin(t * 2.8f)
    val lavaColor = Color(0xFFFF6D3A).copy(alpha = lavaAlpha)
    drawLine(lavaColor, Offset(2100f, 1400f), Offset(2460f, 1620f), strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(lavaColor, Offset(3200f, 1380f), Offset(3060f, 1620f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(lavaColor, Offset(2340f, 2240f), Offset(2620f, 2040f), strokeWidth = 9f, cap = StrokeCap.Round)
    drawLine(lavaColor, Offset(3410f, 2120f), Offset(3120f, 1980f), strokeWidth = 8f, cap = StrokeCap.Round)

    // Raid Boss Volcanic Ritual Circle
    val ax = WorldBounds.RAID_ARENA_X
    val ay = WorldBounds.RAID_ARENA_Y
    drawCircle(
        color = Color(0xFF2A1114),
        radius = 275f,
        center = Offset(ax, ay)
    )
    drawCircle(
        color = Color(0xFFE85D5D).copy(alpha = 0.55f + 0.25f * sin(t * 2.4f)),
        radius = 270f,
        center = Offset(ax, ay),
        style = Stroke(width = 6f)
    )
    drawCircle(
        color = Color(0xFFF2C14E).copy(alpha = 0.45f),
        radius = 190f,
        center = Offset(ax, ay),
        style = Stroke(width = 3.5f)
    )

    // Summoning Altar of Raid Bosses — Ancient Nusantara Candi Sanctuary (West rim of arena)
    val alx = WorldBounds.RAID_ALTAR_X
    val aly = WorldBounds.RAID_ALTAR_Y
    drawBuildingFoundation(alx, aly + 18f, width = 128f, height = 44f)
    drawSprite(atlas.candiAltar, cx = alx, bottomY = aly + 28f, targetHeight = 136f)
    drawCircle(Color(0xFFFFB74D).copy(alpha = 0.35f + 0.25f * sin(t * 4f)), 24f, Offset(alx, aly - 22f))
    drawContext.canvas.nativeCanvas.drawText("Altar Raid Bos", alx, aly + 52f, labelPaint)

    // Connecting Frontier Roads (so players never lose their way!)
    // East Gate Road: Alun-Alun Desa -> Rimba Goblin
    drawRoundRect(roadBorder, Offset(1580f, 760f), Size(920f, 82f), CornerRadius(24f, 24f))
    drawRoundRect(atlas.cobbleBrush, Offset(1586f, 768f), Size(908f, 66f), CornerRadius(20f, 20f))

    // South Road: Alun-Alun Desa -> Reruntuhan Golem
    drawRoundRect(roadBorder, Offset(1136f, 920f), Size(88f, 660f), CornerRadius(24f, 24f))
    drawRoundRect(atlas.cobbleBrush, Offset(1144f, 926f), Size(72f, 648f), CornerRadius(20f, 20f))

    // South-East Volcanic Bridge: Reruntuhan Golem -> Kawah Naga Altar
    drawRoundRect(Color(0xFF4C3E38), Offset(1380f, 1780f), Size(1180f, 84f), CornerRadius(20f, 20f))
    drawRoundRect(Color(0xFF755D51), Offset(1388f, 1788f), Size(1164f, 68f), CornerRadius(16f, 16f))

    // North-South Trail: Rimba Goblin -> Kawah Naga
    drawRoundRect(Color(0xFF3E4B3E), Offset(2820f, 900f), Size(76f, 660f), CornerRadius(22f, 22f))

    // Roadway Zone Signposts
    drawContext.canvas.nativeCanvas.drawText("→ Rimba Goblin (Lv.1-5)", 2020f, 742f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText("↓ Reruntuhan Golem (Lv.6-8)", 1180f, 1345f, labelPaint)
    drawContext.canvas.nativeCanvas.drawText("→ Kawah Naga (RAID BOS)", 1980f, 1762f, labelPaint)
}

fun DrawScope.drawWorldMonster(m: WorldMonster, t: Float, labelPaint: Paint, atlas: GameSpriteAtlas) {
    if (!m.isAlive) return
    val x = m.x
    val phase = t * 5.2f + m.homeX * 0.02f
    val bounce = kotlin.math.abs(sin(phase)) * 6f
    val y = m.y - bounce
    val tilt = sin(phase) * 4.5f
    val stretchY = 1f + sin(phase * 2f) * 0.045f
    val stretchX = 1f - sin(phase * 2f) * 0.03f

    // Attack windup warning ring
    if (m.windupTimer > 0f) {
        val ratio = (m.windupTimer / 0.45f).coerceIn(0f, 1f)
        drawCircle(
            color = Color(0xFFFF5252).copy(alpha = 0.28f + ratio * 0.35f),
            radius = 38f + ratio * 24f,
            center = Offset(m.x, m.y + 10f)
        )
    }

    // Grounded contact shadow (scales subtly with bounce)
    val shadowW = when (m.species) {
        MonsterSpecies.STONE_GOLEM, MonsterSpecies.FLAME_WYVERN -> 76f
        else -> 54f
    } * (1f - bounce * 0.015f)
    drawGroundedShadow(m.x, m.y + 18f, shadowW, 20f, alpha = 0.46f)

    val walkFrame = if (((t * 3.8f + m.homeX * 0.01f).toInt() % 2) == 0) 0 else 1
    val animIdx = when {
        m.hitFlashTimer > 0.06f -> 3
        m.windupTimer > 0f -> 2
        else -> walkFrame
    }
    val (sprite, targetHeight) = when (m.species) {
        MonsterSpecies.FOREST_SLIME -> atlas.slimeFrames[animIdx] to 72f
        MonsterSpecies.GOBLIN_RAIDER -> atlas.goblinFrames[animIdx] to 86f
        MonsterSpecies.SHADOW_WOLF -> atlas.monWolf to 74f
        MonsterSpecies.ANCIENT_SKELETON -> atlas.monSkeleton to 82f
        MonsterSpecies.STONE_GOLEM -> atlas.golemFrames[animIdx] to 108f
        MonsterSpecies.FLAME_WYVERN -> atlas.monWyvern to 102f
    }

    drawSprite(
        bitmap = sprite,
        cx = x,
        bottomY = y + 20f,
        targetHeight = targetHeight,
        flipX = !m.facingRight,
        hitFlash = m.hitFlashTimer > 0f,
        rotationDegrees = tilt,
        scaleX = stretchX,
        scaleY = stretchY
    )

    // Impact burst sparks when struck
    if (m.hitFlashTimer > 0f) {
        val p = 1f - (m.hitFlashTimer / 0.22f).coerceIn(0f, 1f)
        for (i in 0..5) {
            val ang = i * (PI.toFloat() / 3f) + 0.4f
            val r = 14f + p * 34f
            drawCircle(
                color = Color(0xFFFFE082).copy(alpha = (1f - p) * 0.9f),
                radius = 5f * (1f - p) + 1.5f,
                center = Offset(x + cos(ang) * r, y - 16f + sin(ang) * r)
            )
        }
    }

    // Monster HP Bar & Level Label
    val ratio = (m.hp.toFloat() / m.maxHp.toFloat()).coerceIn(0f, 1f)
    val barY = y - targetHeight + 10f
    drawRoundRect(Color(0xFF14181C), Offset(x - 30f, barY), Size(60f, 9f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFE85D5D), Offset(x - 29f, barY + 1f), Size(58f * ratio, 7f), CornerRadius(3f, 3f))
    drawContext.canvas.nativeCanvas.drawText("Lv.${m.species.level} ${m.species.displayName}", x, barY - 6f, labelPaint)
}

fun DrawScope.drawRaidBossEntity(
    raid: BossRaidSession,
    bossHitFlash: Float,
    telegraphProgress: Float,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    if (raid.status != "ACTIVE" || raid.currentHp <= 0L) return
    val bx = WorldBounds.RAID_ARENA_X
    val hover = sin(t * 2.8f) * 8f
    val by = WorldBounds.RAID_ARENA_Y + hover
    val def = CombatCatalog.raidBossById[raid.bossId]
    val glow = Color(def?.glowHex ?: 0xFFFFB74D)

    // AoE Boss Telegraph Danger Circle
    if (telegraphProgress > 0f) {
        drawCircle(
            color = Color(0xFFFF3D3D).copy(alpha = 0.16f + telegraphProgress * 0.28f),
            radius = 195f * telegraphProgress,
            center = Offset(WorldBounds.RAID_ARENA_X, WorldBounds.RAID_ARENA_Y)
        )
        drawCircle(
            color = Color(0xFFFF8A65).copy(alpha = 0.85f),
            radius = 195f,
            center = Offset(WorldBounds.RAID_ARENA_X, WorldBounds.RAID_ARENA_Y),
            style = Stroke(width = 5f)
        )
    }

    // Colossal Grounded Shadow & Aura
    drawGroundedShadow(bx, WorldBounds.RAID_ARENA_Y + 66f, 190f, 52f, alpha = 0.62f)
    drawCircle(glow.copy(alpha = 0.22f + 0.14f * sin(t * 4f)), 112f, Offset(bx, by - 16f))

    val bossFrameIdx = when {
        bossHitFlash > 0.10f -> 3
        telegraphProgress > 0.45f -> 2
        telegraphProgress > 0.05f -> 1
        ((t * 1.8f).toInt() % 2) == 1 -> 1
        else -> 0
    }
    val (bossSprite, bossTint) = when (raid.bossId) {
        "golem_titan" -> atlas.bossTitanFrames[bossFrameIdx] to null
        "abyssal_kronos" -> atlas.bossTitanFrames[bossFrameIdx] to Color(0xFF7B3FF2).copy(alpha = 0.24f)
        else -> atlas.bossDragon to null
    }
    val bossBreathe = 1f + sin(t * 2.6f) * 0.03f
    drawSprite(
        bitmap = bossSprite,
        cx = bx,
        bottomY = by + 76f,
        targetHeight = 215f,
        hitFlash = bossHitFlash > 0f,
        tintOverlay = bossTint,
        scaleX = 2f - bossBreathe,
        scaleY = bossBreathe
    )

    // World Boss Nameplate & HP Bar
    val hpBarY = by - 148f
    drawRoundRect(Color(0xFF140D10), Offset(bx - 82f, hpBarY), Size(164f, 14f), CornerRadius(7f, 7f))
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFFF5252), Color(0xFFFFB74D))),
        topLeft = Offset(bx - 80f, hpBarY + 2f),
        size = Size(160f * raid.hpFraction, 10f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawContext.canvas.nativeCanvas.drawText("★ BOS RAID: ${raid.bossName}", bx, hpBarY - 10f, labelPaint)
}

fun DrawScope.drawPartyTeammate(
    member: PartyMemberInfo,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    // Cyan Party Synergy Ring under teammate
    val pulse = 1f + 0.08f * sin(t * 4f)
    drawCircle(
        color = Color(0xFF3BB8D8).copy(alpha = 0.65f),
        radius = 30f * pulse,
        center = Offset(member.posX, member.posY + 14f),
        style = Stroke(width = 3.5f)
    )
    drawOval(Color(0xFF0E1D14).copy(alpha = 0.45f), Offset(member.posX - 24f, member.posY + 12f), Size(48f, 16f))
    val bob = sin(t * 3.2f) * 2f
    drawSprite(
        bitmap = atlas.hero,
        cx = member.posX,
        bottomY = member.posY + 24f + bob,
        targetHeight = 82f,
        tintOverlay = Color(0xFF3BB8D8).copy(alpha = 0.14f)
    )
    drawContext.canvas.nativeCanvas.drawText("[Party] ${member.displayName}", member.posX, member.posY + 46f, labelPaint)
}

fun DrawScope.drawSpecialSkillWave(px: Float, py: Float, flashTimer: Float) {
    if (flashTimer <= 0f) return
    val progress = 1f - (flashTimer / 0.55f).coerceIn(0f, 1f)
    val radius = 38f + progress * 175f
    val alpha = (1f - progress).coerceIn(0f, 1f)
    drawCircle(
        color = Color(0xFFB888FF).copy(alpha = alpha * 0.28f),
        radius = radius,
        center = Offset(px, py)
    )
    drawCircle(
        color = Color(0xFFF2C14E).copy(alpha = alpha * 0.9f),
        radius = radius,
        center = Offset(px, py),
        style = Stroke(width = 7f * alpha + 2f)
    )
}

fun DrawScope.drawWaypointGuideArrow(
    px: Float,
    py: Float,
    waypoint: WaypointTarget,
    t: Float,
    labelPaint: Paint
) {
    val dist = WorldLayout.distance(px, py, waypoint.worldX, waypoint.worldY)
    val wpColor = Color(waypoint.colorHex)

    // Pulsing destination pillar beacon
    val beaconPulse = 0.55f + 0.45f * sin(t * 5f)
    drawCircle(wpColor.copy(alpha = 0.25f * beaconPulse), 54f, Offset(waypoint.worldX, waypoint.worldY))
    drawCircle(wpColor, 26f, Offset(waypoint.worldX, waypoint.worldY), style = Stroke(width = 5f))
    drawContext.canvas.nativeCanvas.drawText("Tujuan: ${waypoint.label}", waypoint.worldX, waypoint.worldY - 34f, labelPaint)

    if (dist < 110f) return

    // Floating directional compass chevron orbiting around player
    val angle = atan2(waypoint.worldY - py, waypoint.worldX - px)
    val orbitDist = 72f + sin(t * 6f) * 5f
    val tipX = px + cos(angle) * (orbitDist + 16f)
    val tipY = py + sin(angle) * (orbitDist + 16f)
    val leftX = px + cos(angle - 0.24f) * (orbitDist - 4f)
    val leftY = py + sin(angle - 0.24f) * (orbitDist - 4f)
    val rightX = px + cos(angle + 0.24f) * (orbitDist - 4f)
    val rightY = py + sin(angle + 0.24f) * (orbitDist - 4f)

    val arrow = Path().apply {
        moveTo(tipX, tipY)
        lineTo(leftX, leftY)
        lineTo(rightX, rightY)
        close()
    }
    drawPath(arrow, wpColor)
    drawPath(arrow, Color(0xFF102016), style = Stroke(width = 2.5f))
}
