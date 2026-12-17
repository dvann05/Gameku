package com.example.ui.panels

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BossRaidSession
import com.example.data.CombatCatalog
import com.example.data.MapLandmarkDef
import com.example.data.PartyMemberInfo
import com.example.game.GameWorldUiState
import com.example.game.WorldBounds
import com.example.game.WorldLayout
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun WorldMapPanel(
    state: GameWorldUiState,
    activeRaid: BossRaidSession?,
    partyTeammates: List<PartyMemberInfo>,
    onSetWaypoint: (MapLandmarkDef) -> Unit,
    onClearWaypoint: () -> Unit,
    onFastTravel: (MapLandmarkDef) -> Unit,
    onClose: () -> Unit
) {
    var selectedLandmark by remember {
        mutableStateOf(CombatCatalog.landmarks.firstOrNull { it.id == "goblin_wilds" } ?: CombatCatalog.landmarks.first())
    }
    var filterTab by remember { mutableIntStateOf(0) } // 0=Semua, 1=Desa & Sumber, 2=Hunt & Raid

    val filteredLandmarks = remember(filterTab) {
        when (filterTab) {
            1 -> CombatCatalog.landmarks.filter { it.category == "SAFE" || it.category == "RESOURCE" }
            2 -> CombatCatalog.landmarks.filter { it.category == "HUNT" || it.category == "RAID" }
            else -> CombatCatalog.landmarks
        }
    }

    val mapLabelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#FFF7F2E4")
            textAlign = Paint.Align.CENTER
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(4f, 0f, 1.5f, android.graphics.Color.argb(230, 8, 14, 10))
        }
    }

    PanelModalFrame(
        title = "Peta Dunia Lembah Agung",
        subtitle = "Ketuk lokasi di peta atau daftar kanan untuk pasang penanda arah & teleport cepat",
        icon = Icons.Filled.Map,
        gold = state.save.gold,
        onClose = onClose
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Interactive Full World Map Canvas + Legend
            Column(
                modifier = Modifier
                    .weight(1.22f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepForestBg,
                    border = BorderStroke(1.3.dp, SovereignGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { tapOffset ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val worldX = (tapOffset.x / w) * WorldBounds.WIDTH
                                    val worldY = (tapOffset.y / h) * WorldBounds.HEIGHT
                                    val nearest = CombatCatalog.landmarks.minByOrNull { lm ->
                                        hypot(lm.worldX - worldX, lm.worldY - worldY)
                                    }
                                    if (nearest != null) {
                                        selectedLandmark = nearest
                                    }
                                }
                            }
                    ) {
                        val sx = size.width / WorldBounds.WIDTH
                        val sy = size.height / WorldBounds.HEIGHT

                        // 1. Biomes
                        drawRoundRect(
                            color = Color(0xFF427D4C),
                            size = size,
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        // Forest
                        drawRect(Color(0xFF235C36), Offset.Zero, Size(820f * sx, 480f * sy))
                        // Quarry
                        drawRect(Color(0xFF6B7785), Offset(1460f * sx, 0f), Size(720f * sx, 540f * sy))
                        // Farm
                        drawRect(Color(0xFF8C6B3F), Offset(220f * sx, 480f * sy), Size(540f * sx, 340f * sy))
                        // Pasture
                        drawRect(Color(0xFF6EA350), Offset(220f * sx, 890f * sy), Size(560f * sx, 380f * sy))
                        // Rimba Goblin (x 2180..3600, y 0..1200)
                        drawRect(Color(0xFF1E5240), Offset(2180f * sx, 0f), Size(1420f * sx, 1200f * sy))
                        // Reruntuhan Golem (x 0..1900, y 1380..2400)
                        drawRect(Color(0xFF6E6254), Offset(0f, 1380f * sy), Size(1900f * sx, 1020f * sy))
                        // Kawah Naga (x 1900..3600, y 1200..2400)
                        drawRect(Color(0xFF522326), Offset(1900f * sx, 1200f * sy), Size(1700f * sx, 1200f * sy))
                        // Lake (drawn on top matching WorldCanvas)
                        drawOval(Color(0xFF28A4C4), Offset(1530f * sx, 850f * sy), Size(640f * sx, 480f * sy))

                        // Connecting roads
                        val roadColor = Color(0xFFD1B78A).copy(alpha = 0.55f)
                        drawLine(roadColor, Offset(1020f * sx, 480f * sy), Offset(1020f * sx, 1840f * sy), strokeWidth = 5f)
                        drawLine(roadColor, Offset(480f * sx, 760f * sy), Offset(2680f * sx, 580f * sy), strokeWidth = 5f)
                        drawLine(roadColor, Offset(2650f * sx, 580f * sy), Offset(2650f * sx, 1820f * sy), strokeWidth = 5f)
                        drawLine(roadColor, Offset(1020f * sx, 1840f * sy), Offset(2650f * sx, 1820f * sy), strokeWidth = 5f)

                        // Raid Arena circle
                        val arenaCenter = Offset(WorldBounds.RAID_ARENA_X * sx, WorldBounds.RAID_ARENA_Y * sy)
                        drawCircle(
                            color = Color(0xFFFF6E40).copy(alpha = 0.65f),
                            radius = WorldBounds.RAID_ARENA_RADIUS * sx,
                            center = arenaCenter,
                            style = Stroke(width = 2.5f)
                        )

                        // Active Waypoint Route
                        state.waypoint?.let { wp ->
                            drawLine(
                                color = Color(wp.colorHex),
                                start = Offset(state.playerX * sx, state.playerY * sy),
                                end = Offset(wp.worldX * sx, wp.worldY * sy),
                                strokeWidth = 3f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                            )
                        }

                        // Monsters
                        for (m in state.monsters) {
                            if (!m.isAlive) continue
                            drawCircle(
                                color = Color(0xFFFF5252),
                                radius = 3.5f,
                                center = Offset(m.x * sx, m.y * sy)
                            )
                        }

                        // Landmarks
                        for (lm in CombatCatalog.landmarks) {
                            val pt = Offset(lm.worldX * sx, lm.worldY * sy)
                            val isSelected = lm.id == selectedLandmark.id
                            if (isSelected) {
                                drawCircle(
                                    color = SovereignGold.copy(alpha = 0.35f),
                                    radius = 16f,
                                    center = pt
                                )
                                drawCircle(
                                    color = SovereignGold,
                                    radius = 12f,
                                    center = pt,
                                    style = Stroke(width = 2.4f)
                                )
                            }
                            drawCircle(color = DeepForestBg, radius = 7.5f, center = pt)
                            drawCircle(color = Color(lm.colorHex), radius = 5.8f, center = pt)
                            val shortTitle = lm.name
                                .replace("Kawasan ", "")
                                .replace("Lahan ", "")
                                .replace("Padang ", "")
                                .replace(" (Raid Bos)", "")
                            drawContext.canvas.nativeCanvas.drawText(
                                shortTitle,
                                pt.x,
                                pt.y - 11f,
                                mapLabelPaint
                            )
                        }

                        // Active Raid Boss Marker
                        if (activeRaid != null && activeRaid.status == "ACTIVE" && activeRaid.currentHp > 0L) {
                            drawCircle(color = CrimsonAlert, radius = 9.5f, center = arenaCenter)
                            drawCircle(color = SovereignGold, radius = 5f, center = arenaCenter)
                        }

                        // Party Teammates
                        for (mate in partyTeammates) {
                            val mp = Offset(mate.posX * sx, mate.posY * sy)
                            drawCircle(color = Color.White, radius = 6.5f, center = mp)
                            drawCircle(color = LakeTurquoise, radius = 4.6f, center = mp)
                        }

                        // Player Position Marker
                        val pPt = Offset(state.playerX * sx, state.playerY * sy)
                        drawCircle(color = Color.White.copy(alpha = 0.35f), radius = 14f, center = pPt)
                        drawCircle(color = Color.White, radius = 7.5f, center = pPt)
                        drawCircle(color = SovereignGold, radius = 5.2f, center = pPt)
                    }
                }

                // Legend Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MapLegendDot(SovereignGold, "Kamu")
                    MapLegendDot(LakeTurquoise, "Party")
                    MapLegendDot(CrimsonAlert, "Monster/Bos")
                    Spacer(modifier = Modifier.weight(1f))
                    if (state.waypoint != null) {
                        OutlinedButton(
                            onClick = onClearWaypoint,
                            border = BorderStroke(1.dp, CrimsonAlert),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus Penanda", color = CrimsonAlert, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Right: Selected Landmark Action Card + Scrollable Directory
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Selected Landmark Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(1.3.dp, Color(selectedLandmark.colorHex).copy(alpha = 0.85f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val distMeters = (WorldLayout.distance(
                            state.playerX, state.playerY,
                            selectedLandmark.worldX, selectedLandmark.worldY
                        ) / 14f).roundToInt()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = selectedLandmark.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${distMeters}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = LakeTurquoise
                            )
                        }
                        Text(
                            text = selectedLandmark.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentText,
                            maxLines = 2
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSetWaypoint(selectedLandmark) },
                                border = BorderStroke(1.dp, SovereignGold),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_set_waypoint_button")
                            ) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Penanda", color = SovereignGold, maxLines = 1)
                            }
                            Button(
                                onClick = { onFastTravel(selectedLandmark) },
                                colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("map_fast_travel_button")
                            ) {
                                Icon(Icons.Filled.FlightTakeoff, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Teleport", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }

                // Filter Tabs
                PanelTabRow(
                    tabs = listOf("Semua", "Desa", "Hunt & Raid"),
                    selectedIndex = filterTab,
                    onSelect = { filterTab = it }
                )

                // Landmark Directory
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredLandmarks, key = { it.id }) { lm ->
                        val isSelected = lm.id == selectedLandmark.id
                        val distM = (WorldLayout.distance(state.playerX, state.playerY, lm.worldX, lm.worldY) / 14f).roundToInt()
                        Surface(
                            onClick = { selectedLandmark = lm },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(lm.colorHex).copy(alpha = 0.20f) else ForestCardSurface,
                            border = BorderStroke(1.dp, if (isSelected) Color(lm.colorHex) else ForestBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(Color(lm.colorHex), CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = lm.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ParchmentText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = lm.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSageText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = "${distM}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (lm.category == "RAID") CrimsonAlert else MutedSageText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = ParchmentText)
    }
}
