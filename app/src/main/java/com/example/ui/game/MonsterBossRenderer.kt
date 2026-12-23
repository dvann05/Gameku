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
import com.example.data.GameCatalog
import com.example.data.MonsterSpecies
import com.example.data.PartyMemberInfo
import com.example.game.AnimalFacing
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
    val seed = m.homeX * 0.017f + m.homeY * 0.013f
    val directionalSheet = atlas.getDirectionalMonsterSheet(m.species)

    // Compute directional lunge offset when monster strikes
    val lungeFactor = if (m.attackLungeTimer > 0f) {
        val progress = (1f - (m.attackLungeTimer / 0.26f)).coerceIn(0f, 1f)
        sin(progress * PI.toFloat())
    } else 0f
    val lungeDist = lungeFactor * 20f
    val (lungeDx, lungeDy) = when (m.facingDir) {
        AnimalFacing.RIGHT -> lungeDist to 0f
        AnimalFacing.LEFT -> -lungeDist to 0f
        AnimalFacing.DOWN -> 0f to lungeDist
        AnimalFacing.UP -> 0f to -lungeDist
    }

    val windupDuration = if (m.species.level >= 8) 0.50f else 0.42f
    val windupRatio = (m.windupTimer / windupDuration).coerceIn(0f, 1f)

    // Movement bob / flying hover physics (ground monsters stay firmly planted on the ground!)
    val phase = t * (if (m.isMoving) 6.2f else 3.4f) + seed
    val hoverLift = when (m.species) {
        MonsterSpecies.CAVE_BAT -> 14f + sin(t * 7.2f + seed) * 6f
        MonsterSpecies.GIANT_HORNET -> 16f + sin(t * 9.5f + seed) * 5f
        MonsterSpecies.FLAME_WYVERN -> 14f + sin(t * 5.8f + seed) * 5.5f
        MonsterSpecies.WATER_ELEMENTAL -> 6f + sin(t * 4.5f + seed) * 4.5f
        MonsterSpecies.SKY_GRIFFIN -> 16f + sin(t * 6.4f + seed) * 6f
        MonsterSpecies.ICE_ELEMENTAL -> 12f + sin(t * 4.2f + seed) * 5f
        else -> 0f
    }
    val bounce = if (m.species.isFlying) hoverLift else 0f

    val x = m.x + lungeDx
    val y = m.y - bounce + lungeDy
    val tilt = when {
        m.attackLungeTimer > 0f -> when (m.facingDir) {
            AnimalFacing.RIGHT -> 8f * lungeFactor
            AnimalFacing.LEFT -> -8f * lungeFactor
            else -> 0f
        }
        directionalSheet != null -> if (m.isMoving) sin(phase) * 2.2f else 0f
        else -> sin(phase) * 4.5f
    }
    val coilSquash = if (m.windupTimer > 0f) 0.08f * windupRatio else 0f
    val stretchY = (1f + sin(phase * 2f) * (if (directionalSheet != null) 0.025f else 0.045f)) - coilSquash + lungeFactor * 0.06f
    val stretchX = (1f - sin(phase * 2f) * (if (directionalSheet != null) 0.02f else 0.03f)) + coilSquash * 1.1f + lungeFactor * 0.04f

    // Subtle elite ground aura for apex Lv.20+ monsters
    if (m.species.level >= 20) {
        val auraPulse = 0.16f + 0.08f * sin(t * 3.4f + seed)
        drawCircle(
            color = m.species.accentColor.copy(alpha = auraPulse),
            radius = if (m.species.level >= 27) 48f else 40f,
            center = Offset(m.x, m.y + 10f)
        )
    }

    // Attack windup telegraph ring
    if (m.windupTimer > 0f) {
        val ringR = m.species.attackRange * (0.48f + windupRatio * 0.52f)
        drawCircle(
            color = Color(0xFFFF5252).copy(alpha = 0.22f + windupRatio * 0.34f),
            radius = ringR,
            center = Offset(m.x, m.y + 8f)
        )
        drawCircle(
            color = m.species.accentColor.copy(alpha = 0.55f + windupRatio * 0.35f),
            radius = ringR,
            center = Offset(m.x, m.y + 8f),
            style = Stroke(width = 3f)
        )
    }

    // Grounded contact shadow (shrinks subtly while flying or bouncing)
    val shadowW = when (m.species) {
        MonsterSpecies.INFERNAL_DEMON, MonsterSpecies.ARMORED_POLAR_BEAR,
        MonsterSpecies.FROST_YETI, MonsterSpecies.MINOTAUR_BERSERKER -> 84f
        MonsterSpecies.ANCIENT_TREANT, MonsterSpecies.ORC_WARLORD,
        MonsterSpecies.DARK_KNIGHT, MonsterSpecies.STONE_GARGOYLE -> 78f
        MonsterSpecies.STONE_GOLEM, MonsterSpecies.FLAME_WYVERN,
        MonsterSpecies.SKY_GRIFFIN, MonsterSpecies.DESERT_SCORPION -> 74f
        MonsterSpecies.MOSSY_BOAR, MonsterSpecies.VENOM_SPIDER,
        MonsterSpecies.ICE_ELEMENTAL, MonsterSpecies.SHADOW_NECROMANCER -> 64f
        MonsterSpecies.EMERALD_COBRA, MonsterSpecies.WATER_ELEMENTAL,
        MonsterSpecies.CURSED_MUMMY -> 58f
        MonsterSpecies.CAVE_BAT, MonsterSpecies.GIANT_HORNET -> 46f
        else -> 52f
    } * (1f - (bounce * 0.012f).coerceAtMost(0.24f))
    drawGroundedShadow(m.x + lungeDx * 0.6f, m.y + 18f + lungeDy * 0.6f, shadowW, 20f, alpha = if (m.species.isFlying) 0.34f else 0.46f)

    val targetHeight = when (m.species) {
        MonsterSpecies.FOREST_SLIME -> 72f
        MonsterSpecies.WILD_SHROOM -> 74f
        MonsterSpecies.BANDIT_RAT -> 82f
        MonsterSpecies.CAVE_BAT -> 82f
        MonsterSpecies.GOBLIN_RAIDER -> 86f
        MonsterSpecies.GIANT_HORNET -> 84f
        MonsterSpecies.FROG_WARRIOR -> 92f
        MonsterSpecies.MOSSY_BOAR -> 92f
        MonsterSpecies.SHADOW_WOLF -> 74f
        MonsterSpecies.EMERALD_COBRA -> 88f
        MonsterSpecies.ANCIENT_SKELETON -> 82f
        MonsterSpecies.VENOM_SPIDER -> 86f
        MonsterSpecies.WATER_ELEMENTAL -> 96f
        MonsterSpecies.STONE_GOLEM -> 108f
        MonsterSpecies.ANCIENT_TREANT -> 116f
        MonsterSpecies.FLAME_WYVERN -> 102f
        MonsterSpecies.ORC_WARLORD -> 112f
        MonsterSpecies.DESERT_SCORPION -> 96f
        MonsterSpecies.CURSED_MUMMY -> 102f
        MonsterSpecies.SKY_GRIFFIN -> 114f
        MonsterSpecies.STONE_GARGOYLE -> 110f
        MonsterSpecies.MINOTAUR_BERSERKER -> 122f
        MonsterSpecies.FROST_YETI -> 124f
        MonsterSpecies.ICE_ELEMENTAL -> 114f
        MonsterSpecies.ARMORED_POLAR_BEAR -> 122f
        MonsterSpecies.SHADOW_NECROMANCER -> 112f
        MonsterSpecies.DARK_KNIGHT -> 118f
        MonsterSpecies.INFERNAL_DEMON -> 128f
        MonsterSpecies.GIFT_GOBLIN -> 90f
    }

    val sprite = if (directionalSheet != null) {
        val dirFrames = when (m.facingDir) {
            AnimalFacing.DOWN -> directionalSheet.down
            AnimalFacing.UP -> directionalSheet.up
            AnimalFacing.LEFT -> directionalSheet.left
            AnimalFacing.RIGHT -> directionalSheet.right
        }
        val frameIdx = if (m.species == MonsterSpecies.GIFT_GOBLIN && dirFrames.size >= 6) {
            when {
                m.hitFlashTimer > 0f -> 1 // Startled '!' frame
                m.isMoving -> 2 + ((t * 10.5f + seed * 3f).toInt() and 3) // Panicked sprint frames 2..5
                else -> 0 // Idle thief stance
            }
        } else {
            when {
                m.attackLungeTimer > 0f -> 3
                m.windupTimer > 0f -> 2
                m.species.isFlying -> ((t * (if (m.isMoving) 9.0f else 6.8f) + seed * 3f).toInt() and 3)
                m.isMoving -> ((t * 7.2f + seed * 3f).toInt() and 3)
                else -> 0
            }
        }
        dirFrames[frameIdx.coerceIn(0, dirFrames.lastIndex)]
    } else {
        val walkFrame = if (((t * 3.8f + m.homeX * 0.01f).toInt() % 2) == 0) 0 else 1
        val animIdx = when {
            m.hitFlashTimer > 0.06f -> 3
            m.windupTimer > 0f || m.attackLungeTimer > 0f -> 2
            else -> walkFrame
        }
        when (m.species) {
            MonsterSpecies.FOREST_SLIME -> atlas.slimeFrames[animIdx]
            MonsterSpecies.GOBLIN_RAIDER -> atlas.goblinFrames[animIdx]
            MonsterSpecies.SHADOW_WOLF -> atlas.monWolf
            MonsterSpecies.ANCIENT_SKELETON -> atlas.monSkeleton
            MonsterSpecies.STONE_GOLEM -> atlas.golemFrames[animIdx]
            MonsterSpecies.FLAME_WYVERN -> atlas.monWyvern
            else -> atlas.slimeFrames[0]
        }
    }

    val windupTint = if (m.windupTimer > 0f) {
        Color(0xFFFF5252).copy(alpha = 0.14f + windupRatio * 0.20f)
    } else null

    drawSprite(
        bitmap = sprite,
        cx = x,
        bottomY = if (m.species.isFlying) y + 20f else y + 26f,
        targetHeight = targetHeight,
        flipX = if (directionalSheet != null) false else !m.facingRight,
        hitFlash = m.hitFlashTimer > 0f,
        tintOverlay = windupTint,
        rotationDegrees = tilt,
        scaleX = stretchX,
        scaleY = stretchY
    )

    // Directional strike slash / impact wave when monster attacks
    if (m.attackLungeTimer > 0f) {
        val strikeAlpha = (m.attackLungeTimer / 0.26f).coerceIn(0f, 1f)
        val strikeAngle = when (m.facingDir) {
            AnimalFacing.RIGHT -> 0f
            AnimalFacing.LEFT -> PI.toFloat()
            AnimalFacing.DOWN -> (PI / 2.0).toFloat()
            AnimalFacing.UP -> -(PI / 2.0).toFloat()
        }
        val impactX = x + cos(strikeAngle) * 32f
        val impactY = y - 16f + sin(strikeAngle) * 28f
        drawCircle(
            color = m.species.accentColor.copy(alpha = strikeAlpha * 0.35f),
            radius = 22f + (1f - strikeAlpha) * 22f,
            center = Offset(impactX, impactY)
        )
        drawCircle(
            color = Color.White.copy(alpha = strikeAlpha * 0.72f),
            radius = 14f + (1f - strikeAlpha) * 18f,
            center = Offset(impactX, impactY),
            style = Stroke(width = 4f * strikeAlpha + 1.5f)
        )
    }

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
    val isElite = m.species.level >= 15
    val barW = if (isElite) 76f else 64f
    val barY = y - targetHeight + 10f
    drawRoundRect(Color(0xFF14181C), Offset(x - barW / 2f, barY), Size(barW, 10f), CornerRadius(4f, 4f))
    drawRoundRect(
        color = when {
            m.species == MonsterSpecies.GIFT_GOBLIN -> Color(0xFFFFD54F)
            m.species.level >= 25 -> Color(0xFFFF5252)
            isElite -> Color(0xFFFF7043)
            else -> Color(0xFFE85D5D)
        },
        topLeft = Offset(x - barW / 2f + 1f, barY + 1f),
        size = Size((barW - 2f) * ratio, 8f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    val titlePrefix = when {
        m.species == MonsterSpecies.GIFT_GOBLIN -> "🎁 "
        m.species.level >= 25 -> "★ "
        else -> ""
    }
    drawContext.canvas.nativeCanvas.drawText(
        if (m.species == MonsterSpecies.GIFT_GOBLIN) "${titlePrefix}${m.species.displayName}" else "${titlePrefix}Lv.${m.species.level} ${m.species.displayName}",
        x,
        barY - 6f,
        labelPaint
    )
}

fun DrawScope.drawRaidBossEntity(
    raid: BossRaidSession,
    bossX: Float,
    bossY: Float,
    bossFacing: AnimalFacing,
    bossIsMoving: Boolean,
    bossAttackAnimTimer: Float,
    bossAttackAnimDuration: Float,
    bossHitFlash: Float,
    telegraphProgress: Float,
    t: Float,
    labelPaint: Paint,
    atlas: GameSpriteAtlas
) {
    if (raid.status != "ACTIVE" || raid.currentHp <= 0L) return
    val bx = bossX
    val by = bossY
    val def = CombatCatalog.raidBossById[raid.bossId]
    val glow = Color(def?.glowHex ?: 0xFFFFB74D)

    // Colossal Boss Size scaled by Tier (2.5x - 3.0x player height!)
    val targetHeight = when (raid.bossId) {
        "golem_titan" -> 290f
        "ignis_dragon" -> 325f
        "abyssal_kronos" -> 345f
        else -> 310f
    }
    val footY = by + 76f

    // AoE Boss Telegraph Danger Circle centered on Boss's LIVE position
    if (telegraphProgress > 0f) {
        drawCircle(
            color = Color(0xFFFF3D3D).copy(alpha = 0.18f + telegraphProgress * 0.30f),
            radius = 235f * telegraphProgress,
            center = Offset(bx, by + 16f)
        )
        drawCircle(
            color = glow.copy(alpha = 0.88f),
            radius = 235f,
            center = Offset(bx, by + 16f),
            style = Stroke(width = 5.5f)
        )
    }

    // Colossal Grounded Shadow & Elemental Aura
    drawGroundedShadow(bx, footY - 8f, targetHeight * 0.78f, targetHeight * 0.22f, alpha = 0.62f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.30f + 0.14f * sin(t * 3.8f)), Color.Transparent),
            center = Offset(bx, by - 12f),
            radius = targetHeight * 0.56f
        ),
        radius = targetHeight * 0.56f,
        center = Offset(bx, by - 12f)
    )

    // 4-Directional Run & Fight Sprite Sheet Animation
    val bossSheets = atlas.getRaidBossSheet(raid.bossId)
    val runFrames = when (bossFacing) {
        AnimalFacing.DOWN -> bossSheets.run.down
        AnimalFacing.UP -> bossSheets.run.up
        AnimalFacing.LEFT -> bossSheets.run.left
        AnimalFacing.RIGHT -> bossSheets.run.right
    }
    val fightFrames = when (bossFacing) {
        AnimalFacing.DOWN -> bossSheets.fight.down
        AnimalFacing.UP -> bossSheets.fight.up
        AnimalFacing.LEFT -> bossSheets.fight.left
        AnimalFacing.RIGHT -> bossSheets.fight.right
    }

    val bossSprite = when {
        bossAttackAnimTimer > 0f -> {
            val dur = bossAttackAnimDuration.coerceAtLeast(0.1f)
            val progress = (1f - (bossAttackAnimTimer / dur)).coerceIn(0f, 0.999f)
            val idx = (progress * fightFrames.size).toInt().coerceIn(0, fightFrames.lastIndex)
            fightFrames[idx]
        }
        telegraphProgress > 0.05f -> {
            val windupIdx = if (telegraphProgress > 0.55f) 1.coerceAtMost(fightFrames.lastIndex) else 0
            fightFrames[windupIdx]
        }
        bossIsMoving -> {
            val idx = ((t * 8.5f).toInt() % runFrames.size).coerceIn(0, runFrames.lastIndex)
            runFrames[idx]
        }
        else -> runFrames[0]
    }

    val bossBreathe = if (bossIsMoving || bossAttackAnimTimer > 0f) 1f else 1f + sin(t * 2.6f) * 0.022f
    drawSprite(
        bitmap = bossSprite,
        cx = bx,
        bottomY = footY,
        targetHeight = targetHeight,
        hitFlash = bossHitFlash > 0f,
        scaleX = 2f - bossBreathe,
        scaleY = bossBreathe
    )

    // Impact burst sparks when struck
    if (bossHitFlash > 0f) {
        val p = 1f - (bossHitFlash / 0.26f).coerceIn(0f, 1f)
        for (i in 0..7) {
            val ang = i * (PI.toFloat() / 4f) + 0.3f
            val r = 28f + p * 64f
            drawCircle(
                color = glow.copy(alpha = (1f - p) * 0.9f),
                radius = 7f * (1f - p) + 2f,
                center = Offset(bx + cos(ang) * r, by - 40f + sin(ang) * r)
            )
        }
    }

    // World Boss Nameplate & Colossal HP Bar
    val hpBarW = 210f
    val hpBarY = footY - targetHeight - 16f
    drawRoundRect(Color(0xFF140D10), Offset(bx - hpBarW / 2f, hpBarY), Size(hpBarW, 16f), CornerRadius(8f, 8f))
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFFF5252), glow)),
        topLeft = Offset(bx - hpBarW / 2f + 2f, hpBarY + 2f),
        size = Size((hpBarW - 4f) * raid.hpFraction, 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawContext.canvas.nativeCanvas.drawText("★ BOS RAID: ${raid.bossName}", bx, hpBarY - 10f, labelPaint)
}

fun DrawScope.drawEmoteSpeechBubble(
    cx: Float,
    topY: Float,
    text: String,
    labelPaint: Paint
) {
    val clean = text.trim()
    if (clean.isEmpty()) return

    val prevSize = labelPaint.textSize
    val prevColor = labelPaint.color
    labelPaint.textSize = 21f

    // Auto word-wrap menyesuaikan isi chat (maks 4 baris, lebar dinamis mengikuti teks)
    val maxLineWidth = 220f
    val wrappedLines = mutableListOf<String>()
    val words = clean.split(Regex("\\s+"))
    var currentLine = StringBuilder()

    for (word in words) {
        val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
        if (labelPaint.measureText(candidate) <= maxLineWidth) {
            currentLine.clear()
            currentLine.append(candidate)
        } else {
            if (currentLine.isNotEmpty()) {
                wrappedLines.add(currentLine.toString())
                currentLine.clear()
            }
            if (labelPaint.measureText(word) <= maxLineWidth) {
                currentLine.append(word)
            } else {
                // Pecah kata yang sangat panjang agar tetap rapi di dalam kotak grid
                var chunk = StringBuilder()
                for (ch in word) {
                    val next = chunk.toString() + ch
                    if (labelPaint.measureText(next) > maxLineWidth && chunk.isNotEmpty()) {
                        wrappedLines.add(chunk.toString())
                        chunk = StringBuilder().append(ch)
                    } else {
                        chunk.append(ch)
                    }
                }
                if (chunk.isNotEmpty()) currentLine.append(chunk)
            }
        }
        if (wrappedLines.size >= 4) break
    }
    if (currentLine.isNotEmpty() && wrappedLines.size < 4) {
        wrappedLines.add(currentLine.toString())
    }
    if (wrappedLines.isEmpty()) wrappedLines.add(clean.take(28))

    val longestW = wrappedLines.maxOf { labelPaint.measureText(it) }
    val padX = 16f
    val padY = 10f
    val lineHeight = 25f
    val bw = (longestW + padX * 2f).coerceAtLeast(64f)
    val bh = padY * 2f + wrappedLines.size * lineHeight + 2f
    val left = cx - bw / 2f
    val top = topY - bh - 7f

    // Drop shadow lembut
    drawRoundRect(
        color = Color(0x40120B05),
        topLeft = Offset(left + 2f, top + 3f),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(9f, 9f)
    )
    // Kotak luar persegi panjang transparan halus (Royal Parchment Cream)
    drawRoundRect(
        color = Color(0xF2FFFAF0),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(9f, 9f)
    )
    // Bingkai grid dalam tipis
    drawRoundRect(
        color = Color(0x45C9A063),
        topLeft = Offset(left + 3.5f, top + 3.5f),
        size = Size(bw - 7f, bh - 7f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 1.1f)
    )
    // Border emas luar
    drawRoundRect(
        color = Color(0xFFB87B14),
        topLeft = Offset(left, top),
        size = Size(bw, bh),
        cornerRadius = CornerRadius(9f, 9f),
        style = Stroke(width = 2.2f)
    )
    // Pointer kecil di bawah kotak mengarah ke kepala player
    val pointerPath = Path().apply {
        moveTo(cx - 7f, top + bh - 1f)
        lineTo(cx + 7f, top + bh - 1f)
        lineTo(cx, top + bh + 7f)
        close()
    }
    drawPath(pointerPath, Color(0xF2FFFAF0))
    drawLine(Color(0xFFB87B14), Offset(cx - 7f, top + bh), Offset(cx, top + bh + 7f), strokeWidth = 2f)
    drawLine(Color(0xFFB87B14), Offset(cx + 7f, top + bh), Offset(cx, top + bh + 7f), strokeWidth = 2f)

    // Gambar teks rata tengah di dalam grid
    labelPaint.color = android.graphics.Color.parseColor("#FF3A2414")
    labelPaint.clearShadowLayer()
    wrappedLines.forEachIndexed { idx, line ->
        val textY = top + padY + (idx + 1) * lineHeight - 5f
        drawContext.canvas.nativeCanvas.drawText(line, cx, textY, labelPaint)
    }
    labelPaint.setShadowLayer(4f, 0f, 2f, android.graphics.Color.argb(210, 12, 22, 16))
    labelPaint.textSize = prevSize
    labelPaint.color = prevColor
}

data class RemotePlayerVisualState(
    var renderX: Float,
    var renderY: Float,
    var walkPhase: Float = 0f,
    var isMoving: Boolean = false,
    var facing: String = "down",
    var swingTimer: Float = 0f,
    var activeAction: String = "idle",
    var skill2Elapsed: Float = -1f,
    var skill2TargetX: Float = 0f,
    var skill2TargetY: Float = 0f
)

fun DrawScope.drawPartyTeammate(
    member: PartyMemberInfo,
    visual: RemotePlayerVisualState,
    t: Float,
    labelPaint: Paint,
    subPaint: Paint,
    atlas: GameSpriteAtlas,
    emoteText: String? = null,
    isSelected: Boolean = false
) {
    val cx = visual.renderX
    val cy = visual.renderY
    val facing = visual.facing.ifBlank { member.facing }
    val facingUp = facing == "up"
    val facingDown = facing == "down"
    val facingLeft = facing == "left"
    val rawAction = member.action.ifBlank { visual.activeAction }
    val isFishing = rawAction == "fish"
    val isFishCatch = rawAction == "fish_catch"
    val isMine = rawAction == "mine"
    val isChop = rawAction == "chop"
    val isHoe = rawAction == "hoe"
    val isWater = rawAction == "water"
    val isHarvest = rawAction == "harvest"
    val isSkill = rawAction == "skill"
    val isSkill2Casting = visual.skill2Elapsed in 0f..1.0f || rawAction.startsWith("s2:")
    val isToolAction = isMine || isChop || isHoe || isWater || isHarvest || isFishCatch
    val isCombatSwing = rawAction == "sword" || rawAction == "swing" || isSkill
    val swingActive = visual.swingTimer > 0f || isCombatSwing || isToolAction
    val maxDur = if (isToolAction || isSkill) 0.44f else 0.32f
    val swingProgress = if (visual.swingTimer > 0f) {
        (1f - visual.swingTimer / maxDur).coerceIn(0f, 1f)
    } else {
        ((t * if (isToolAction) 2.6f else 3.5f) % 1f)
    }

    // Footstep dust puffs while remote player is walking
    if (visual.isMoving && !isFishing) {
        val dirX = when (facing) {
            "left" -> -1f
            "right" -> 1f
            else -> 0f
        }
        val dirY = when (facing) {
            "up" -> -1f
            "down" -> 1f
            else -> 0f
        }
        for (i in 0..1) {
            val puffPhase = ((visual.walkPhase * 0.45f + i * 0.5f) % 1f)
            val trailDist = 12f + puffPhase * 22f
            val px = cx - dirX * trailDist + sin(t * 8f + i * 2f) * 3.5f
            val py = cy + 18f - dirY * trailDist - puffPhase * 6f
            drawCircle(
                Color(0xFFE8DFC8).copy(alpha = (1f - puffPhase) * 0.40f),
                3.5f + puffPhase * 5f,
                Offset(px, py)
            )
        }
    }

    // Grounded contact shadow (same proportion as local hero)
    drawOval(
        Color(0xFF0E1D14).copy(alpha = 0.46f),
        Offset(cx - 26f, cy + 12f),
        Size(52f, 16f)
    )

    // Selection ring when tapped, or subtle Party synergy ring for party members
    if (isSelected) {
        val selPulse = 1f + 0.08f * sin(t * 5.5f)
        drawOval(
            color = Color(0xFFF2C14E).copy(alpha = 0.85f),
            topLeft = Offset(cx - 34f * selPulse, cy + 5f),
            size = Size(68f * selPulse, 24f),
            style = Stroke(width = 3.5f)
        )
    } else if (member.isPartyMember) {
        val pulse = 1f + 0.06f * sin(t * 4f)
        drawOval(
            color = Color(0xFF3BB8D8).copy(alpha = 0.58f),
            topLeft = Offset(cx - 32f * pulse, cy + 6f),
            size = Size(64f * pulse, 22f),
            style = Stroke(width = 3f)
        )
    }

    // Remote player fishing rod, curved line, detailed bobber & fish ripple when actively fishing!
    if (isFishing) {
        val (dxF, dyF) = when (facing) {
            "left" -> -1f to 0f
            "right" -> 1f to 0f
            "up" -> 0f to -1f
            else -> 0f to 1f
        }
        val handX = cx + dxF * 14f
        val handY = cy - 18f + dyF * 6f
        val rodTipX = handX + dxF * 48f + (if (dxF == 0f) 14f else 0f)
        val rodTipY = handY - 34f + dyF * 16f
        val bobX = cx + dxF * 135f + (if (dxF == 0f) 18f else 0f)
        val bobY = cy + dyF * 120f + 10f + sin(t * 3.4f) * 3.0f
        val ripR = 9f + ((t * 15f) % 18f)
        val ripA = (1f - (ripR - 9f) / 18f).coerceIn(0f, 1f) * 0.55f
        drawOval(
            color = Color.White.copy(alpha = ripA),
            topLeft = Offset(bobX - ripR, bobY - ripR * 0.42f),
            size = Size(ripR * 2f, ripR * 0.84f),
            style = Stroke(width = 1.8f)
        )
        // Curved bamboo rod + curved fishing line
        val rodPath = Path().apply {
            moveTo(handX, handY)
            quadraticTo((handX + rodTipX) * 0.5f, (handY + rodTipY) * 0.5f - 7f, rodTipX, rodTipY)
        }
        drawPath(rodPath, Color(0xFF3E2312), style = Stroke(width = 5.4f, cap = StrokeCap.Round))
        drawPath(rodPath, Color(0xFF9E6B3B), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
        val linePath = Path().apply {
            moveTo(rodTipX, rodTipY)
            quadraticTo((rodTipX + bobX) * 0.5f, (rodTipY + bobY) * 0.5f + 18f, bobX, bobY - 4f)
        }
        drawPath(linePath, Color(0xFFEAF7FF).copy(alpha = 0.88f), style = Stroke(width = 1.8f))
        // Detailed red & white bobber with antenna
        drawLine(Color(0xFF2B1810), Offset(bobX, bobY - 11f), Offset(bobX, bobY - 4f), strokeWidth = 1.8f)
        drawCircle(Color(0xFFFFEB3B), 2.0f, Offset(bobX, bobY - 11f))
        drawCircle(Color(0xFF241111), 6.0f, Offset(bobX, bobY - 1.5f))
        drawCircle(Color(0xFFE63946), 4.8f, Offset(bobX, bobY - 2.4f))
        drawCircle(Color.White, 3.8f, Offset(bobX, bobY + 0.8f))
    }

    // Choose authentic 4-directional tier sprite (including female sword & mage 6/8-frame sheets!)
    val isFemaleSword = member.heroClass == "FEMALE_SWORD"
    val isMage = member.heroClass == "MAGE"
    val tier = member.equippedTier.coerceIn(1, 5)
    fun DirectionalSpriteSheet.forFacing(): List<androidx.compose.ui.graphics.ImageBitmap> = when {
        facingUp -> up
        facingDown -> down
        facingLeft -> left
        else -> right
    }
    val walkIdx = ((visual.walkPhase * 4f).toInt() % 4 + 4) % 4
    val walkIdx6 = ((visual.walkPhase * 5.2f).toInt() % 6 + 6) % 6
    val actionIdx = (swingProgress * 4f).toInt().coerceIn(0, 3)
    val actionIdx6 = (swingProgress * 6f).toInt().coerceIn(0, 5)
    val sixSet = when {
        isMage -> atlas.getMageSprites(tier)
        isFemaleSword -> atlas.getFemaleSwordSprites(tier)
        else -> null
    }
    val sprite = if (sixSet != null) {
        when {
            isFishing || isFishCatch -> sixSet.run.forFacing()[0]
            isMine -> sixSet.mine.forFacing()[actionIdx6]
            isChop -> sixSet.chop.forFacing()[actionIdx6]
            isHoe -> sixSet.hoe.forFacing()[actionIdx6]
            isWater || isHarvest -> sixSet.harvest.forFacing()[actionIdx6]
            isSkill2Casting -> {
                val castProgress = if (visual.skill2Elapsed in 0f..1.0f) visual.skill2Elapsed else ((t * 1.5f) % 1f)
                sixSet.skill.forFacing()[(castProgress * 6f).toInt().coerceIn(0, 5)]
            }
            isSkill -> sixSet.skill.forFacing()[actionIdx6]
            isCombatSwing && swingActive -> sixSet.fight.forFacing()[actionIdx6]
            visual.isMoving -> sixSet.run.forFacing()[walkIdx6]
            else -> sixSet.run.forFacing()[0]
        }
    } else {
        val tierFrames = atlas.getTierCharacterFrames(tier)
        when {
            isFishing || isFishCatch -> when {
                facingUp -> tierFrames.up[0]
                facingDown -> tierFrames.down[0]
                facingLeft -> tierFrames.left[1]
                else -> tierFrames.right[1]
            }
            isMine -> atlas.getTierActionSheet(tier, TierActionKind.MINE).forFacing()[actionIdx]
            isChop -> atlas.getTierActionSheet(tier, TierActionKind.CHOP).forFacing()[actionIdx]
            isHoe || isHarvest -> atlas.getTierActionSheet(tier, TierActionKind.HOE).forFacing()[actionIdx]
            isWater -> atlas.getTierActionSheet(tier, TierActionKind.WATER).forFacing()[actionIdx]
            isSkill2Casting -> {
                val s2Frames = atlas.getTierSkill2CharSheet(tier).forFacing()
                val castProgress = if (visual.skill2Elapsed in 0f..1.0f) visual.skill2Elapsed else ((t * 1.5f) % 1f)
                val castIdx = (castProgress * s2Frames.size).toInt().coerceIn(0, (s2Frames.size - 1).coerceAtLeast(0))
                s2Frames[castIdx]
            }
            isSkill -> tierFrames.spin
            isCombatSwing && swingActive -> when {
                facingDown -> tierFrames.attackDown[actionIdx]
                facingLeft -> tierFrames.attackLeft[actionIdx]
                else -> tierFrames.attackRight[actionIdx]
            }
            visual.isMoving -> when {
                facingUp -> tierFrames.up[walkIdx]
                facingDown -> tierFrames.down[walkIdx]
                facingLeft -> tierFrames.left[walkIdx]
                else -> tierFrames.right[walkIdx]
            }
            else -> when {
                facingUp -> tierFrames.up[0]
                facingDown -> tierFrames.down[0]
                facingLeft -> tierFrames.left[1]
                else -> tierFrames.right[1]
            }
        }
    }

    // Show matching equipped weapon (staff for Mage, sword for Sword characters) except during tools/fishing/Skill 2
    val eqWeaponBmp = if (!isFishing && !isToolAction && !isSkill2Casting) {
        member.weaponId.takeIf { id ->
            id.isNotBlank() && (if (isMage) id.startsWith("staff_") else id.startsWith("sword_"))
        }?.let { atlas.getItemBitmap(it) }
    } else null
    val weaponBehind = facingUp && !isCombatSwing

    fun drawRemoteWeapon() {
        val bmp = eqWeaponBmp ?: return
        val mirrored = facingLeft || facingDown
        val side = if (mirrored) -1f else 1f
        val isStaff = isMage || member.weaponId.startsWith("staff_")
        val castThrust = if (isCombatSwing && swingActive) sin(swingProgress * PI.toFloat()) else 0f
        val slashAngle = if (isStaff) {
            val baseStaffRot = side * if (facingUp || facingDown) -28f else -26f
            baseStaffRot + side * castThrust * 26f
        } else if (isCombatSwing && swingActive) {
            side * (112f - swingProgress * 162f)
        } else if (isFemaleSword) {
            side * when {
                facingUp -> 18f
                facingDown -> 14f
                else -> 10f
            }
        } else {
            side * if (facingUp) 18f else 14f
        }
        val swingReach = if (isCombatSwing && swingActive) side * (if (isStaff) 6f * castThrust else 4f) else 0f
        val weapX = cx + swingReach + if (isStaff) {
            side * if (facingUp || facingDown) 36f else 34f
        } else if (isFemaleSword) {
            side * when {
                facingUp -> 18f
                else -> 22f
            }
        } else {
            side * if (facingUp) 17f else 19f
        }
        val weapY = cy + if (isStaff) {
            (if (facingUp || facingDown) 14f else 12f) - castThrust * 7f
        } else if (isFemaleSword) {
            when {
                facingUp -> -8f
                facingDown -> -8f
                else -> -11f
            }
        } else {
            if (facingUp) -6f else -4f
        }
        if (isSkill) {
            // Aether spin shockwave ring
            drawCircle(
                color = Color(0xFF4FC3F7).copy(alpha = (1f - swingProgress) * 0.55f),
                radius = 42f + swingProgress * 54f,
                center = Offset(cx, cy - 8f),
                style = Stroke(width = 5f)
            )
        }
        if (isCombatSwing && swingActive) {
            val fx = GameCatalog.weaponEffectById[member.weaponId]
            val fxColor = Color(fx?.effectType?.fxColorHex ?: 0xFFFFE082)
            val baseAngle = when (facing) {
                "left" -> 180f
                "up" -> -90f
                "down" -> 90f
                else -> 0f
            }
            val arcR = 46f
            drawArc(
                color = fxColor.copy(alpha = (1f - swingProgress * 0.7f).coerceIn(0.15f, 0.85f)),
                startAngle = baseAngle - 55f,
                sweepAngle = 110f * swingProgress.coerceIn(0.25f, 1f),
                useCenter = false,
                topLeft = Offset(cx - arcR, cy - arcR),
                size = Size(arcR * 2f, arcR * 2f),
                style = Stroke(width = 6.5f, cap = StrokeCap.Round)
            )
        }
        val swordHeight = if (isStaff) {
            68f + castThrust * 4f
        } else if (isFemaleSword) {
            if (isCombatSwing && swingActive) 52f else 44f
        } else {
            if (isCombatSwing && swingActive) 56f else 48f
        }
        drawSprite(
            bitmap = bmp,
            cx = weapX,
            bottomY = weapY,
            targetHeight = swordHeight,
            flipX = mirrored,
            rotationDegrees = slashAngle
        )
    }

    if (eqWeaponBmp != null && weaponBehind) {
        drawRemoteWeapon()
    }

    // Natural breathing & stride scale (matches local hero: targetHeight = 118f, zero blue tint!)
    val idleBreath = if (!visual.isMoving && !swingActive && !isFishing) sin(t * 2.8f + member.uid.hashCode() * 0.1f) else 0f
    val walkBob = if (visual.isMoving && !swingActive && !isFishing) kotlin.math.abs(sin(visual.walkPhase * 1.15f)) * 2.0f else 0f
    val scaleX = if (visual.isMoving && !isFishing) 1f - sin(visual.walkPhase * 2.3f) * 0.012f else 1f - idleBreath * 0.010f
    val scaleY = if (visual.isMoving && !isFishing) 1f + sin(visual.walkPhase * 2.3f) * 0.014f else 1f + idleBreath * 0.018f

    drawSprite(
        bitmap = sprite,
        cx = cx,
        bottomY = cy + 24f - walkBob,
        targetHeight = 118f,
        scaleX = scaleX,
        scaleY = scaleY
    )

    // Tool impact sparks for remote mining & wood-chip bursts for remote chopping!
    if ((isMine || isChop) && swingProgress > 0.45f) {
        val (dxT, dyT) = when (facing) {
            "left" -> -34f to -12f
            "right" -> 34f to -12f
            "up" -> 0f to -42f
            else -> 0f to 24f
        }
        val sparkAlpha = (1f - (swingProgress - 0.45f) / 0.55f).coerceIn(0f, 1f)
        val sparkColor = if (isMine) Color(0xFFFFE082) else Color(0xFFD7A86E)
        for (i in 0..3) {
            val ang = i * (PI.toFloat() / 2f) + 0.5f
            val r = 6f + (1f - sparkAlpha) * 18f
            drawCircle(
                color = sparkColor.copy(alpha = sparkAlpha * 0.85f),
                radius = 3.8f * sparkAlpha + 1.2f,
                center = Offset(cx + dxT + cos(ang) * r, cy + dyT + sin(ang) * r)
            )
        }
    }

    if (eqWeaponBmp != null && !weaponBehind) {
        drawRemoteWeapon()
    }

    // Crisp, readable nameplate pill above head (or emote bubble when emoting)
    if (!emoteText.isNullOrBlank()) {
        drawEmoteSpeechBubble(cx, cy - 98f, emoteText, labelPaint)
    } else {
        val namePrefix = if (member.isPartyMember) "★ " else ""
        val displayLabel = "${namePrefix}Lv.${member.level} ${member.displayName}"
        val prevSize = labelPaint.textSize
        val prevColor = labelPaint.color
        labelPaint.textSize = 23f
        val textW = labelPaint.measureText(displayLabel)
        val hasTitle = member.title.isNotBlank()
        val showPartyHp = member.isPartyMember
        val hpLift = if (showPartyHp) 14f else 0f
        val pillBaseY = (if (hasTitle) cy - 118f else cy - 102f) - hpLift
        val pillW = textW + 24f
        val pillH = 30f
        val pillTop = pillBaseY - 22f
        val pillBg = if (member.isPartyMember) Color(0xFF102824).copy(alpha = 0.78f) else Color(0xFF132018).copy(alpha = 0.72f)
        val pillBorder = when {
            isSelected -> Color(0xFFF2C14E)
            member.isPartyMember -> Color(0xFF4CC9F0).copy(alpha = 0.85f)
            else -> Color(0xFFE8DFC8).copy(alpha = 0.45f)
        }
        drawRoundRect(
            color = pillBg,
            topLeft = Offset(cx - pillW / 2f, pillTop),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRoundRect(
            color = pillBorder,
            topLeft = Offset(cx - pillW / 2f, pillTop),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = if (isSelected) 2.2f else 1.4f)
        )
        labelPaint.color = if (member.isPartyMember) {
            android.graphics.Color.parseColor("#FF9BE8FF")
        } else {
            android.graphics.Color.parseColor("#FFF7F2E4")
        }
        drawContext.canvas.nativeCanvas.drawText(displayLabel, cx, pillBaseY, labelPaint)
        labelPaint.textSize = prevSize
        labelPaint.color = prevColor

        if (hasTitle) {
            drawContext.canvas.nativeCanvas.drawText("«${member.title}»", cx, cy - 95f - hpLift, subPaint)
        }

        // Live Party Teammate HP Bar directly below Name & Title!
        if (showPartyHp) {
            val safeMax = member.maxHp.coerceAtLeast(1)
            val hpRatio = (member.hp.toFloat() / safeMax.toFloat()).coerceIn(0f, 1f)
            val barW = 82f
            val barH = 10f
            val barTop = cy - 98f
            val hpFillColor = when {
                hpRatio > 0.55f -> Color(0xFF3CCB7F)
                hpRatio > 0.25f -> Color(0xFFF2C14E)
                else -> Color(0xFFFF5252)
            }
            drawRoundRect(
                color = Color(0xD9101A14),
                topLeft = Offset(cx - barW / 2f, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                color = hpFillColor,
                topLeft = Offset(cx - barW / 2f + 1.5f, barTop + 1.5f),
                size = Size((barW - 3f) * hpRatio, barH - 3f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFF4CC9F0).copy(alpha = 0.75f),
                topLeft = Offset(cx - barW / 2f, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = 1.2f)
            )
        }
    }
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
