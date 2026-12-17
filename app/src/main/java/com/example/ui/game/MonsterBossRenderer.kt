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

fun DrawScope.drawExpandedFrontierBiomes(t: Float, labelPaint: Paint) {
    val roadColor = Color(0xFFC5A879)
    val roadBorder = Color(0xFF9C7E52)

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
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF4A1D1B), Color(0xFF33181C), Color(0xFF211319)),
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

    // Summoning Altar of Raid Bosses (West rim of arena)
    val alx = WorldBounds.RAID_ALTAR_X
    val aly = WorldBounds.RAID_ALTAR_Y
    drawCircle(Color(0xFF473742), 38f, Offset(alx, aly + 8f))
    drawCircle(Color(0xFF7D4B9E), 26f, Offset(alx, aly + 4f))
    drawCircle(Color(0xFFFFB74D).copy(alpha = 0.65f + 0.35f * sin(t * 4f)), 14f, Offset(alx, aly - 14f))
    drawContext.canvas.nativeCanvas.drawText("Altar Raid Bos", alx, aly + 56f, labelPaint)

    // Connecting Frontier Roads (so players never lose their way!)
    // East Gate Road: Alun-Alun Desa -> Rimba Goblin
    drawRoundRect(roadBorder, Offset(1580f, 760f), Size(920f, 82f), CornerRadius(24f, 24f))
    drawRoundRect(roadColor, Offset(1586f, 768f), Size(908f, 66f), CornerRadius(20f, 20f))

    // South Road: Alun-Alun Desa -> Reruntuhan Golem
    drawRoundRect(roadBorder, Offset(1136f, 920f), Size(88f, 660f), CornerRadius(24f, 24f))
    drawRoundRect(roadColor, Offset(1144f, 926f), Size(72f, 648f), CornerRadius(20f, 20f))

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

fun DrawScope.drawWorldMonster(m: WorldMonster, t: Float, labelPaint: Paint) {
    if (!m.isAlive) return
    val x = m.x
    val bounce = kotlin.math.abs(sin(t * 4.5f + m.homeX * 0.02f)) * 5f
    val y = m.y - bounce
    val dir = if (m.facingRight) 1f else -1f

    // Attack windup warning ring
    if (m.windupTimer > 0f) {
        val ratio = (m.windupTimer / 0.45f).coerceIn(0f, 1f)
        drawCircle(
            color = Color(0xFFFF5252).copy(alpha = 0.28f + ratio * 0.35f),
            radius = 34f + ratio * 22f,
            center = Offset(m.x, m.y + 8f)
        )
    }

    // Ground shadow
    drawOval(Color(0xFF0E1A12).copy(alpha = 0.48f), Offset(m.x - 24f, m.y + 12f), Size(48f, 18f))

    val baseBody = if (m.hitFlashTimer > 0f) Color.White else m.species.bodyColor
    val accent = m.species.accentColor

    when (m.species) {
        MonsterSpecies.FOREST_SLIME -> {
            drawOval(baseBody, Offset(x - 24f, y - 16f), Size(48f, 34f))
            drawOval(accent.copy(alpha = 0.65f), Offset(x - 14f, y - 11f), Size(14f, 9f))
            drawCircle(Color(0xFF102218), 4f, Offset(x + dir * 7f - 5f, y - 2f))
            drawCircle(Color(0xFF102218), 4f, Offset(x + dir * 7f + 7f, y - 2f))
        }
        MonsterSpecies.GOBLIN_RAIDER -> {
            // Tunic + green head + pointy ears + wooden club
            drawRoundRect(Color(0xFF5D3A24), Offset(x - 15f, y - 8f), Size(30f, 26f), CornerRadius(8f, 8f))
            drawCircle(baseBody, 14f, Offset(x, y - 18f))
            // Pointy ears
            drawLine(baseBody, Offset(x - 12f, y - 18f), Offset(x - 24f, y - 24f), 6f, StrokeCap.Round)
            drawLine(baseBody, Offset(x + 12f, y - 18f), Offset(x + 24f, y - 24f), 6f, StrokeCap.Round)
            // Glowing angry eyes
            drawCircle(accent, 3.2f, Offset(x + dir * 4f - 4f, y - 19f))
            drawCircle(accent, 3.2f, Offset(x + dir * 4f + 4f, y - 19f))
            // Club
            drawLine(Color(0xFF8C5A32), Offset(x + dir * 16f, y + 6f), Offset(x + dir * 28f, y - 14f), 7f, StrokeCap.Round)
        }
        MonsterSpecies.SHADOW_WOLF -> {
            // Sleek dark wolf with glowing purple eyes & aura
            drawRoundRect(baseBody, Offset(x - 24f, y - 12f), Size(48f, 24f), CornerRadius(12f, 12f))
            drawCircle(baseBody, 13f, Offset(x + dir * 20f, y - 10f))
            drawLine(baseBody, Offset(x + dir * 16f, y - 20f), Offset(x + dir * 12f, y - 30f), 5f, StrokeCap.Round)
            drawLine(baseBody, Offset(x + dir * 22f, y - 20f), Offset(x + dir * 25f, y - 30f), 5f, StrokeCap.Round)
            drawCircle(accent, 3.5f, Offset(x + dir * 24f, y - 12f))
            // Tail
            drawLine(accent.copy(alpha = 0.7f), Offset(x - dir * 22f, y - 4f), Offset(x - dir * 34f, y - 16f), 6f, StrokeCap.Round)
        }
        MonsterSpecies.ANCIENT_SKELETON -> {
            // Ribcage & skull with cyan rune blade
            drawRoundRect(Color(0xFF2D333B), Offset(x - 13f, y - 8f), Size(26f, 26f), CornerRadius(6f, 6f))
            for (r in -1..1) {
                drawLine(baseBody, Offset(x - 10f, y + r * 6f), Offset(x + 10f, y + r * 6f), 3.5f, StrokeCap.Round)
            }
            drawCircle(baseBody, 13f, Offset(x, y - 20f))
            drawCircle(accent, 3.5f, Offset(x - 4.5f, y - 21f))
            drawCircle(accent, 3.5f, Offset(x + 4.5f, y - 21f))
            drawLine(accent, Offset(x + dir * 16f, y + 4f), Offset(x + dir * 30f, y - 18f), 5f, StrokeCap.Round)
        }
        MonsterSpecies.STONE_GOLEM -> {
            // Bulky ancient stone titan with glowing gold core
            drawRoundRect(baseBody, Offset(x - 28f, y - 26f), Size(56f, 48f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF5A636E), Offset(x - 36f, y - 14f), Size(14f, 32f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF5A636E), Offset(x + 22f, y - 14f), Size(14f, 32f), CornerRadius(6f, 6f))
            drawCircle(accent, 9f, Offset(x, y - 4f))
            drawCircle(Color.White.copy(alpha = 0.8f), 4f, Offset(x, y - 4f))
            drawCircle(accent, 3.5f, Offset(x - 7f, y - 17f))
            drawCircle(accent, 3.5f, Offset(x + 7f, y - 17f))
        }
        MonsterSpecies.FLAME_WYVERN -> {
            // Winged volcanic drake
            val wingFlap = sin(t * 7f + m.homeX) * 14f
            val leftWing = Path().apply {
                moveTo(x - 10f, y - 8f)
                lineTo(x - 44f, y - 28f + wingFlap)
                lineTo(x - 26f, y + 8f)
                close()
            }
            val rightWing = Path().apply {
                moveTo(x + 10f, y - 8f)
                lineTo(x + 44f, y - 28f + wingFlap)
                lineTo(x + 26f, y + 8f)
                close()
            }
            drawPath(leftWing, Color(0xFF8C1E14))
            drawPath(rightWing, Color(0xFF8C1E14))
            drawOval(baseBody, Offset(x - 18f, y - 22f), Size(36f, 40f))
            drawCircle(accent, 4.5f, Offset(x + dir * 6f - 5f, y - 12f))
            drawCircle(accent, 4.5f, Offset(x + dir * 6f + 5f, y - 12f))
        }
    }

    // Monster HP Bar & Level Label
    val ratio = (m.hp.toFloat() / m.maxHp.toFloat()).coerceIn(0f, 1f)
    val barY = y - 46f
    drawRoundRect(Color(0xFF14181C), Offset(x - 28f, barY), Size(56f, 9f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFE85D5D), Offset(x - 27f, barY + 1f), Size(54f * ratio, 7f), CornerRadius(3f, 3f))
    drawContext.canvas.nativeCanvas.drawText("Lv.${m.species.level} ${m.species.displayName}", x, barY - 6f, labelPaint)
}

fun DrawScope.drawRaidBossEntity(
    raid: BossRaidSession,
    bossHitFlash: Float,
    telegraphProgress: Float,
    t: Float,
    labelPaint: Paint
) {
    if (raid.status != "ACTIVE" || raid.currentHp <= 0L) return
    val bx = WorldBounds.RAID_ARENA_X
    val hover = sin(t * 2.8f) * 8f
    val by = WorldBounds.RAID_ARENA_Y + hover
    val def = CombatCatalog.raidBossById[raid.bossId]
    val primary = if (bossHitFlash > 0f) Color.White else Color(def?.primaryHex ?: 0xFFD83C2E)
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

    // Colossal Ground Shadow & Aura
    drawOval(Color(0xFF0A060A).copy(alpha = 0.65f), Offset(bx - 76f, WorldBounds.RAID_ARENA_Y + 46f), Size(152f, 44f))
    drawCircle(glow.copy(alpha = 0.22f + 0.14f * sin(t * 4f)), 95f, Offset(bx, by))

    when (raid.bossId) {
        "golem_titan" -> {
            // Giant Crystal Aether Titan
            drawRoundRect(primary, Offset(bx - 56f, by - 58f), Size(112f, 96f), CornerRadius(20f, 20f))
            drawRoundRect(Color(0xFF42546B), Offset(bx - 76f, by - 36f), Size(28f, 70f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF42546B), Offset(bx + 48f, by - 36f), Size(28f, 70f), CornerRadius(12f, 12f))
            // Shoulder crystal spikes
            val spikeL = Path().apply {
                moveTo(bx - 52f, by - 54f)
                lineTo(bx - 72f, by - 96f)
                lineTo(bx - 24f, by - 54f)
                close()
            }
            val spikeR = Path().apply {
                moveTo(bx + 52f, by - 54f)
                lineTo(bx + 72f, by - 96f)
                lineTo(bx + 24f, by - 54f)
                close()
            }
            drawPath(spikeL, glow)
            drawPath(spikeR, glow)
            drawCircle(glow, 20f, Offset(bx, by - 8f))
            drawCircle(Color.White, 9f, Offset(bx, by - 8f))
            drawCircle(glow, 7f, Offset(bx - 16f, by - 36f))
            drawCircle(glow, 7f, Offset(bx + 16f, by - 36f))
        }
        "abyssal_kronos" -> {
            // Levitating Crowned Abyssal Sovereign
            for (i in 0..5) {
                val ang = t * 1.8f + i * (PI.toFloat() / 3f)
                drawCircle(glow.copy(alpha = 0.78f), 8f, Offset(bx + cos(ang) * 78f, by + sin(ang) * 44f))
            }
            val cloak = Path().apply {
                moveTo(bx - 48f, by - 44f)
                lineTo(bx + 48f, by - 44f)
                lineTo(bx + 68f, by + 56f)
                lineTo(bx - 68f, by + 56f)
                close()
            }
            drawPath(cloak, primary)
            drawCircle(Color(0xFF1F1233), 28f, Offset(bx, by - 58f))
            // Floating Abyssal Crown
            drawLine(glow, Offset(bx - 24f, by - 86f), Offset(bx, by - 108f), 7f, StrokeCap.Round)
            drawLine(glow, Offset(bx + 24f, by - 86f), Offset(bx, by - 108f), 7f, StrokeCap.Round)
            drawCircle(glow, 7f, Offset(bx - 10f, by - 60f))
            drawCircle(glow, 7f, Offset(bx + 10f, by - 60f))
        }
        else -> {
            // Raja Naga Ignis (Colossal Winged Fire Dragon)
            val flap = sin(t * 5.2f) * 26f
            val wingL = Path().apply {
                moveTo(bx - 22f, by - 18f)
                lineTo(bx - 118f, by - 68f + flap)
                lineTo(bx - 88f, by + 26f + flap * 0.4f)
                close()
            }
            val wingR = Path().apply {
                moveTo(bx + 22f, by - 18f)
                lineTo(bx + 118f, by - 68f + flap)
                lineTo(bx + 88f, by + 26f + flap * 0.4f)
                close()
            }
            drawPath(wingL, Color(0xFF7D1912))
            drawPath(wingR, Color(0xFF7D1912))
            drawOval(primary, Offset(bx - 42f, by - 52f), Size(84f, 92f))
            // Golden dragon horns
            drawLine(glow, Offset(bx - 18f, by - 48f), Offset(bx - 36f, by - 88f), 8f, StrokeCap.Round)
            drawLine(glow, Offset(bx + 18f, by - 48f), Offset(bx + 36f, by - 88f), 8f, StrokeCap.Round)
            // Fiery core & eyes
            drawCircle(glow, 14f, Offset(bx, by + 4f))
            drawCircle(glow, 7f, Offset(bx - 15f, by - 26f))
            drawCircle(glow, 7f, Offset(bx + 15f, by - 26f))
        }
    }

    // World Boss Nameplate & HP Bar
    val hpBarY = by - 116f
    drawRoundRect(Color(0xFF140D10), Offset(bx - 76f, hpBarY), Size(152f, 14f), CornerRadius(7f, 7f))
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFFF5252), Color(0xFFFFB74D))),
        topLeft = Offset(bx - 74f, hpBarY + 2f),
        size = Size(148f * raid.hpFraction, 10f),
        cornerRadius = CornerRadius(5f, 5f)
    )
    drawContext.canvas.nativeCanvas.drawText("★ BOS RAID: ${raid.bossName}", bx, hpBarY - 10f, labelPaint)
}

fun DrawScope.drawPartyTeammate(
    member: PartyMemberInfo,
    t: Float,
    labelPaint: Paint
) {
    // Cyan Party Synergy Ring under teammate
    val pulse = 1f + 0.08f * sin(t * 4f)
    drawCircle(
        color = Color(0xFF3BB8D8).copy(alpha = 0.65f),
        radius = 28f * pulse,
        center = Offset(member.posX, member.posY + 10f),
        style = Stroke(width = 3.5f)
    )
    drawHeroCharacter(
        cx = member.posX,
        cy = member.posY,
        appearance = CharacterAppearance(
            outfitId = member.outfitId,
            hatId = member.hatId
        ),
        facingX = 0f,
        facingY = 1f,
        walkPhase = 0f,
        moving = false,
        swingTimer = 0f,
        worldTime = t,
        scale = 0.96f,
        showShadow = true
    )
    drawContext.canvas.nativeCanvas.drawText("[Party] ${member.displayName}", member.posX, member.posY + 42f, labelPaint)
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
