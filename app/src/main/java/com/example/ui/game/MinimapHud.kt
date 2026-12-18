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
                    val sx = size.width / EstateBounds.WIDTH
                    val sy = size.height / EstateBounds.HEIGHT
                    drawRoundRect(
                        color = Color(0xFF47854F),
                        size = size,
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Placed Pasture Pens
                    for (pen in state.save.pasturePens) {
                        drawRect(
                            color = Color(0xFF8BD86A),
                            topLeft = Offset((pen.x - EstateBounds.PEN_HALF_W) * sx, (pen.y - EstateBounds.PEN_HALF_H) * sy),
                            size = Size(EstateBounds.PEN_HALF_W * 2f * sx, EstateBounds.PEN_HALF_H * 2f * sy)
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
                        topLeft = Offset(EstateBounds.EXIT_GATE_X * sx - 8f, EstateBounds.EXIT_GATE_Y * sy - 2f),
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

                // 1. Base valley biome
                drawRoundRect(
                    color = Color(0xFF3E7848),
                    size = size,
                    cornerRadius = CornerRadius(10f, 10f)
                )

                // Forest (NW)
                drawRect(
                    color = Color(0xFF235935),
                    topLeft = Offset(0f, 0f),
                    size = Size(820f * sx, 480f * sy)
                )
                // Quarry (N-Center)
                drawRect(
                    color = Color(0xFF6B7785),
                    topLeft = Offset(1460f * sx, 0f),
                    size = Size(720f * sx, 540f * sy)
                )

                // Expanded Biome 1: Rimba Goblin (East: x 2180..3600, y 0..1200)
                drawRect(
                    color = Color(0xFF1D4D3D),
                    topLeft = Offset(2180f * sx, 0f),
                    size = Size(1420f * sx, 1200f * sy)
                )
                // Expanded Biome 2: Reruntuhan Golem (South-West: x 0..1900, y 1380..2400)
                drawRect(
                    color = Color(0xFF6E6254),
                    topLeft = Offset(0f, 1380f * sy),
                    size = Size(1900f * sx, 1020f * sy)
                )
                // Expanded Biome 3: Kawah Naga (South-East Raid Zone: x 1900..3600, y 1200..2400)
                drawRect(
                    color = Color(0xFF4D2326),
                    topLeft = Offset(1900f * sx, 1200f * sy),
                    size = Size(1700f * sx, 1200f * sy)
                )

                // Lake (drawn on top matching WorldCanvas)
                drawOval(
                    color = Color(0xFF28A4C4),
                    topLeft = Offset(1530f * sx, 850f * sy),
                    size = Size(640f * sx, 480f * sy)
                )

                // Raid Arena Ring
                val arenaCenter = Offset(WorldBounds.RAID_ARENA_X * sx, WorldBounds.RAID_ARENA_Y * sy)
                drawCircle(
                    color = Color(0xFFFF6E40).copy(alpha = 0.55f),
                    radius = WorldBounds.RAID_ARENA_RADIUS * sx,
                    center = arenaCenter,
                    style = Stroke(width = 1.6f)
                )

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

                // Active Raid Boss (Pulsing bright crimson/gold beacon)
                if (activeRaid != null && activeRaid.status == "ACTIVE" && activeRaid.currentHp > 0L) {
                    val pulse = 0.5f + 0.5f * sin(state.worldTime * 6f)
                    drawCircle(
                        color = Color(0xFFFF453A).copy(alpha = 0.35f + pulse * 0.35f),
                        radius = 5.5f + pulse * 3f,
                        center = arenaCenter
                    )
                    drawCircle(
                        color = SovereignGold,
                        radius = 3.6f,
                        center = arenaCenter
                    )
                }

                // Party Teammates (Cyan dots with white ring)
                for (mate in partyTeammates) {
                    val matePos = Offset(mate.posX * sx, mate.posY * sy)
                    drawCircle(color = Color.White, radius = 3.5f, center = matePos)
                    drawCircle(color = LakeTurquoise, radius = 2.4f, center = matePos)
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
                Text(
                    text = "T${raid.tier} • ${raid.participantUids.size}P",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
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
