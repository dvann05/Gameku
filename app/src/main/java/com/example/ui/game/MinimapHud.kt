package com.example.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BossRaidSession
import com.example.data.CombatCatalog
import com.example.data.PartyMemberInfo
import com.example.game.EstateBounds
import com.example.game.GameWorldUiState
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MinimapHud(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    onOpenWorldMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenWorldMap,
        shape = RoundedCornerShape(14.dp),
        color = DeepForestBg.copy(alpha = 0.88f),
        border = BorderStroke(1.3.dp, SovereignGold.copy(alpha = 0.72f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .width(126.dp)
            .height(74.dp)
            .testTag("hud_minimap_button")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                if (state.inEstate) {
                    val houseLv = state.save.houseLevel.toInt()
                    val estW = EstateBounds.widthForHouseLevel(houseLv)
                    val estH = EstateBounds.heightForHouseLevel(houseLv)
                    val gateY = EstateBounds.exitGateY(houseLv)
                    val sx = size.width / estW
                    val sy = size.height / estH
                    drawRoundRect(
                        color = Color(0xFF47854F),
                        size = size,
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Placed Pasture Pens
                    for (pen in state.save.pasturePens) {
                        val hw = EstateBounds.penHalfW(pen.penType)
                        val hh = EstateBounds.penHalfH(pen.penType)
                        drawRect(
                            color = Color(0xFF8BD86A),
                            topLeft = Offset((pen.x - hw) * sx, (pen.y - hh) * sy),
                            size = Size(hw * 2f * sx, hh * 2f * sy)
                        )
                    }
                    // Placed Farm Plots
                    for (plot in state.save.farmPlots) {
                        drawCircle(
                            color = Color(0xFFA37846),
                            radius = 2.6f,
                            center = Offset(plot.x * sx, plot.y * sy)
                        )
                    }
                    // Estate House (Gold square)
                    drawRect(
                        color = SovereignGold,
                        topLeft = Offset(EstateBounds.HOUSE_X * sx - 4f, EstateBounds.HOUSE_Y * sy - 4f),
                        size = Size(8f, 8f)
                    )
                    // Estate Steward NPC (Orange dot)
                    drawCircle(
                        color = Color(0xFFFFB74D),
                        radius = 3.2f,
                        center = Offset(EstateBounds.NPC_X * sx, EstateBounds.NPC_Y * sy)
                    )
                    // South Exit Gate
                    drawRect(
                        color = LakeTurquoise,
                        topLeft = Offset(EstateBounds.EXIT_GATE_X * sx - 8f, gateY * sy - 2f),
                        size = Size(16f, 4f)
                    )
                    // Player Marker
                    val px = state.playerX * sx
                    val py = state.playerY * sy
                    drawCircle(color = Color.White, radius = 4.2f, center = Offset(px, py))
                    drawCircle(color = SovereignGold, radius = 2.8f, center = Offset(px, py))
                    return@Canvas
                }

                val sx = size.width / WorldBounds.WIDTH
                val sy = size.height / WorldBounds.HEIGHT

                // 1. Base valley meadow biome (Alun-Alun Heart + Bukit Kincir + Padang Bunga)
                drawRoundRect(
                    color = Color(0xFF47854E),
                    size = size,
                    cornerRadius = CornerRadius(10f, 10f)
                )

                // New North Belt (y: 0..2400)
                drawRect(Color(0xFF1E5238), Offset.Zero, Size(3200f * sx, 2400f * sy)) // Hutan Pinus Utara
                drawRect(Color(0xFF5FA658), Offset(3200f * sx, 1050f * sy), Size(2400f * sx, 1350f * sy)) // Bukit Kincir Utara
                drawRect(Color(0xFF8F7B58), Offset(3200f * sx, 0f), Size(2400f * sx, 1050f * sy)) // Tambang Emas Purba
                drawRect(Color(0xFF285858), Offset(5600f * sx, 0f), Size(2600f * sx, 2400f * sy)) // Hutan Salju Utara
                drawRect(Color(0xFFCDE7F5), Offset(8200f * sx, 0f), Size(5800f * sx, 2400f * sy)) // Gletser Utara

                // New West Belt (x: 0..3200, y: 2400..5500)
                drawRect(Color(0xFF1A4B33), Offset(0f, 2400f * sy), Size(1760f * sx, 3100f * sy)) // Hutan Purba Barat
                drawRect(Color(0xFF7CB66E), Offset(1760f * sx, 2400f * sy), Size(1440f * sx, 2050f * sy)) // Taman Sakura Barat
                drawRect(Color(0xFFF48FB1).copy(alpha = 0.28f), Offset(1760f * sx, 2400f * sy), Size(1440f * sx, 2050f * sy))

                // Central-East Heartlands (y: 2400..7050)
                drawRect(Color(0xFF7B7E85), Offset(4660f * sx, 2400f * sy), Size(720f * sx, 540f * sy)) // Starter Quarry
                drawRect(Color(0xFF1D4F3C), Offset(5380f * sx, 2400f * sy), Size(2740f * sx, 2150f * sy)) // Rimba Goblin
                drawRect(Color(0xFF475775), Offset(8100f * sx, 2400f * sy), Size(3000f * sx, 2350f * sy)) // Dataran Kristal
                drawRect(Color(0xFFC4DFEE), Offset(11100f * sx, 2400f * sy), Size(2900f * sx, 2500f * sy)) // Puncak Salju
                drawRect(Color(0xFF1A4645), Offset(5450f * sx, 4550f * sy), Size(2680f * sx, 2450f * sy)) // Hutan Kabut
                drawRect(Color(0xFFC6994C), Offset(8100f * sx, 4750f * sy), Size(3000f * sx, 2300f * sy)) // Sabana Emas
                drawRect(Color(0xFF3A303B), Offset(11100f * sx, 4900f * sy), Size(2900f * sx, 2200f * sy)) // Ngarai Obsidian

                // Southern Frontiers (y: 5500..9600)
                drawRect(Color(0xFF6E6254), Offset(0f, 5500f * sy), Size(6650f * sx, 2200f * sy)) // Reruntuhan Golem
                drawRect(Color(0xFFDDBB78), Offset(0f, 7700f * sy), Size(7100f * sx, 1900f * sy)) // Teluk Senja & Pantai Zamrud
                drawRect(Color(0xFF2E2D52), Offset(7100f * sx, 7050f * sy), Size(3450f * sx, 2550f * sy)) // Rawa Aether
                drawRect(Color(0xFF522326), Offset(10550f * sx, 7100f * sy), Size(3450f * sx, 2500f * sy)) // Kawah Naga

                // Southern Emerald Ocean Strip
                drawRect(Color(0xFF1F8BB0), Offset(0f, 9080f * sy), Size(7250f * sx, 520f * sy))

                // Sungai Barat (Western River)
                val westRiverPath = Path()
                var wry = 0f
                while (wry <= 6200f) {
                    val wrx = WorldLayout.westRiverCenterX(wry) * sx
                    if (wry == 0f) westRiverPath.moveTo(wrx, 0f) else westRiverPath.lineTo(wrx, wry * sy)
                    wry += 400f
                }
                drawPath(westRiverPath, color = Color(0xFF28A4C4), style = Stroke(width = 1.9f, cap = StrokeCap.Round))

                // Sungai Zamrud (Eastern Emerald River)
                val riverPath = Path()
                var ry = 0f
                while (ry <= 7450f) {
                    val rx = WorldLayout.riverCenterX(ry) * sx
                    if (ry == 0f) riverPath.moveTo(rx, 0f) else riverPath.lineTo(rx, ry * sy)
                    ry += 400f
                }
                drawPath(riverPath, color = Color(0xFF28A4C4), style = Stroke(width = 2.1f, cap = StrokeCap.Round))

                // 7 Lakes & Oasis
                drawOval(Color(0xFF28A4C4), Offset((WorldBounds.LAKE_CENTER_X - WorldBounds.LAKE_RADIUS_X) * sx, (WorldBounds.LAKE_CENTER_Y - WorldBounds.LAKE_RADIUS_Y) * sy), Size(WorldBounds.LAKE_RADIUS_X * 2f * sx, WorldBounds.LAKE_RADIUS_Y * 2f * sy))
                drawOval(Color(0xFF39C5D8), Offset((WorldBounds.DEW_LAKE_X - WorldBounds.DEW_LAKE_RX) * sx, (WorldBounds.DEW_LAKE_Y - WorldBounds.DEW_LAKE_RY) * sy), Size(WorldBounds.DEW_LAKE_RX * 2f * sx, WorldBounds.DEW_LAKE_RY * 2f * sy))
                drawOval(Color(0xFFA4E6FC), Offset((WorldBounds.GLACIER_LAKE_X - WorldBounds.GLACIER_LAKE_RX) * sx, (WorldBounds.GLACIER_LAKE_Y - WorldBounds.GLACIER_LAKE_RY) * sy), Size(WorldBounds.GLACIER_LAKE_RX * 2f * sx, WorldBounds.GLACIER_LAKE_RY * 2f * sy))
                drawOval(Color(0xFF28A4C4), Offset((WorldBounds.LOTUS_POND_X - WorldBounds.LOTUS_POND_RX) * sx, (WorldBounds.LOTUS_POND_Y - WorldBounds.LOTUS_POND_RY) * sy), Size(WorldBounds.LOTUS_POND_RX * 2f * sx, WorldBounds.LOTUS_POND_RY * 2f * sy))
                drawOval(Color(0xFF56B8E6), Offset((WorldBounds.AETHER_LAKE_X - WorldBounds.AETHER_LAKE_RX) * sx, (WorldBounds.AETHER_LAKE_Y - WorldBounds.AETHER_LAKE_RY) * sy), Size(WorldBounds.AETHER_LAKE_RX * 2f * sx, WorldBounds.AETHER_LAKE_RY * 2f * sy))
                drawOval(Color(0xFF9DE3FA), Offset((WorldBounds.FROST_LAKE_X - WorldBounds.FROST_LAKE_RX) * sx, (WorldBounds.FROST_LAKE_Y - WorldBounds.FROST_LAKE_RY) * sy), Size(WorldBounds.FROST_LAKE_RX * 2f * sx, WorldBounds.FROST_LAKE_RY * 2f * sy))
                drawOval(Color(0xFF28A4C4), Offset((WorldBounds.OASIS_X - WorldBounds.OASIS_RX) * sx, (WorldBounds.OASIS_Y - WorldBounds.OASIS_RY) * sy), Size(WorldBounds.OASIS_RX * 2f * sx, WorldBounds.OASIS_RY * 2f * sy))

                // All 3 Distinct Raid Arena Rings
                for (arena in WorldBounds.raidArenas) {
                    val arenaCenter = Offset(arena.arenaX * sx, arena.arenaY * sy)
                    drawCircle(
                        color = Color(arena.primaryHex).copy(alpha = 0.72f),
                        radius = arena.arenaRadius * sx,
                        center = arenaCenter,
                        style = Stroke(width = 1.6f)
                    )
                }

                // House marker (Gold square)
                drawRect(
                    color = SovereignGold,
                    topLeft = Offset(WorldBounds.HOUSE_X * sx - 3f, WorldBounds.HOUSE_Y * sy - 3f),
                    size = Size(6f, 6f)
                )

                // Waypoint dashed guide line & pin
                state.waypoint?.let { wp ->
                    val pPos = Offset(state.playerX * sx, state.playerY * sy)
                    val wPos = Offset(wp.worldX * sx, wp.worldY * sy)
                    drawLine(
                        color = Color(wp.colorHex),
                        start = pPos,
                        end = wPos,
                        strokeWidth = 1.6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f))
                    )
                    drawCircle(
                        color = Color(wp.colorHex),
                        radius = 4f,
                        center = wPos
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2f,
                        center = wPos
                    )
                }

                // Alive Monsters (Crimson dots)
                for (m in state.monsters) {
                    if (!m.isAlive) continue
                    drawCircle(
                        color = Color(0xFFFF5252),
                        radius = 2.1f,
                        center = Offset(m.x * sx, m.y * sy)
                    )
                }

                // Active Raid Boss (Pulsing bright crimson/gold beacon at live Boss position)
                if (activeRaid != null && activeRaid.status == "ACTIVE" && activeRaid.currentHp > 0L) {
                    val bossCenter = Offset(state.bossX * sx, state.bossY * sy)
                    val pulse = 0.5f + 0.5f * sin(state.worldTime * 6f)
                    drawCircle(
                        color = Color(0xFFFF453A).copy(alpha = 0.35f + pulse * 0.35f),
                        radius = 5.5f + pulse * 3f,
                        center = bossCenter
                    )
                    drawCircle(
                        color = SovereignGold,
                        radius = 3.6f,
                        center = bossCenter
                    )
                }

                // All Online Players & Party Teammates (clearly visible on Minimap!)
                for (mate in partyTeammates) {
                    val matePos = Offset(mate.posX * sx, mate.posY * sy)
                    if (mate.isPartyMember) {
                        drawCircle(color = Color.White, radius = 4.2f, center = matePos)
                        drawCircle(color = LakeTurquoise, radius = 3.0f, center = matePos)
                    } else {
                        drawCircle(color = Color.White, radius = 3.6f, center = matePos)
                        drawCircle(color = Color(0xFF4BE08A), radius = 2.5f, center = matePos)
                    }
                }

                // Player directional arrow
                val px = state.playerX * sx
                val py = state.playerY * sy
                val angle = atan2(state.facingY, state.facingX)
                val tip = Offset(px + cos(angle) * 5.8f, py + sin(angle) * 5.8f)
                val left = Offset(px + cos(angle + 2.35f) * 4.4f, py + sin(angle + 2.35f) * 4.4f)
                val right = Offset(px + cos(angle - 2.35f) * 4.4f, py + sin(angle - 2.35f) * 4.4f)
                val arrow = Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(left.x, left.y)
                    lineTo(right.x, right.y)
                    close()
                }
                drawPath(path = arrow, color = Color.White)
                drawPath(path = arrow, color = SovereignGold, style = Stroke(width = 1.2f))
            }

            // Bottom label badge so player knows they can tap to expand
            Surface(
                shape = RoundedCornerShape(topStart = 8.dp),
                color = DeepForestBg.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = "Buka Peta Dunia",
                        tint = SovereignGold,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "PETA",
                        style = MaterialTheme.typography.labelSmall,
                        color = SovereignGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun RaidBossHudBar(
    raid: BossRaidSession,
    telegraphProgress: Float,
    canSurrender: Boolean = true,
    onSurrender: () -> Unit = {},
    onOpenRaidPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bossDef = CombatCatalog.raidBossById[raid.bossId]
    val accent = if (bossDef != null) Color(bossDef.glowHex) else SovereignGold
    val warningActive = telegraphProgress > 0.2f

    Surface(
        onClick = onOpenRaidPanel,
        shape = RoundedCornerShape(14.dp),
        color = DeepForestBg.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (warningActive) 2.dp else 1.2.dp,
            color = if (warningActive) CrimsonAlert else accent.copy(alpha = 0.85f)
        ),
        shadowElevation = 8.dp,
        modifier = modifier
            .width(268.dp)
            .testTag("hud_raid_boss_bar")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = CrimsonAlert,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = raid.bossName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "T${raid.tier} • ${raid.participantUids.size}P",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (canSurrender) {
                        Surface(
                            onClick = onSurrender,
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonAlert.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, Color(0xFFFFCDD2))
                        ) {
                            Text(
                                text = "Menyerah",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            LinearProgressIndicator(
                progress = { raid.hpFraction },
                color = CrimsonAlert,
                trackColor = ForestPanelSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "HP ${raid.currentHp} / ${raid.maxHp}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentText
                )
                if (warningActive) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = SovereignGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "AWAS MAGMA!",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "Kawah Naga",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
        }
    }
}
