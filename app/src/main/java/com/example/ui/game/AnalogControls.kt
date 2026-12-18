package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.game.FishingMinigameState
import com.example.game.NearbyTarget
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlin.math.hypot

@Composable
fun VirtualAnalogJoystick(
    onDirectionChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(144.dp)
            .testTag("virtual_analog_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.width * 0.36f

                    fun updateFrom(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadius && dist > 0f) {
                            Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                        } else {
                            delta
                        }
                        knobOffset = clamped
                        onDirectionChanged(
                            (clamped.x / maxRadius).coerceIn(-1f, 1f),
                            (clamped.y / maxRadius).coerceIn(-1f, 1f)
                        )
                    }

                    updateFrom(down.position)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        updateFrom(change.position)
                        change.consume()
                    }
                    active = false
                    knobOffset = Offset.Zero
                    onDirectionChanged(0f, 0f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = size.minDimension * 0.46f
            val innerR = size.minDimension * 0.19f

            // Translucent outer analog pad
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ForestPanelSurface.copy(alpha = 0.58f),
                        DeepForestBg.copy(alpha = 0.78f)
                    ),
                    center = center,
                    radius = outerR
                ),
                radius = outerR,
                center = center
            )
            drawCircle(
                color = if (active) SovereignGold.copy(alpha = 0.85f) else ForestBorder.copy(alpha = 0.75f),
                radius = outerR,
                center = center,
                style = Stroke(width = 3.5f)
            )
            // Subtle directional ticks (N/S/E/W)
            val tickColor = MutedSageText.copy(alpha = 0.45f)
            for (dir in listOf(Offset(0f, -1f), Offset(0f, 1f), Offset(-1f, 0f), Offset(1f, 0f))) {
                drawCircle(
                    color = tickColor,
                    radius = 4f,
                    center = Offset(center.x + dir.x * outerR * 0.74f, center.y + dir.y * outerR * 0.74f)
                )
            }

            // Thumbstick knob
            val knobCenter = center + knobOffset
            drawCircle(
                color = Color.Black.copy(alpha = 0.35f),
                radius = innerR + 3f,
                center = knobCenter + Offset(0f, 4f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (active) {
                        listOf(Color(0xFFFFE588), SovereignGold, Color(0xFFB3821D))
                    } else {
                        listOf(Color(0xFF4F7A61), Color(0xFF2B4838))
                    },
                    center = knobCenter - Offset(4f, 4f),
                    radius = innerR * 1.4f
                ),
                radius = innerR,
                center = knobCenter
            )
            drawCircle(
                color = ParchmentText.copy(alpha = 0.6f),
                radius = innerR,
                center = knobCenter,
                style = Stroke(width = 2.5f)
            )
        }
    }
}

@Composable
fun ActionButtonsCluster(
    nearbyTarget: NearbyTarget?,
    fishing: FishingMinigameState,
    selectedSeedId: String,
    seedCount: Int,
    heldItemId: String?,
    hpPotionCount: Int,
    sprinting: Boolean,
    inCombatZone: Boolean,
    skillCooldown: Float,
    onPrimaryAction: () -> Unit,
    onSpecialSkill: () -> Unit,
    onSprintChanged: (Boolean) -> Unit,
    onCycleSeed: () -> Unit,
    onQuickEat: () -> Unit,
    onQuickHpPotion: () -> Unit,
    onClearHeldItem: () -> Unit,
    onRemoveFarmPlot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCombatTarget = nearbyTarget is NearbyTarget.Monster || nearbyTarget is NearbyTarget.RaidBoss
    val actionIcon: ImageVector = when {
        fishing.active -> Icons.Filled.Phishing
        nearbyTarget is NearbyTarget.Monster -> Icons.Filled.Whatshot
        nearbyTarget is NearbyTarget.RaidBoss -> Icons.Filled.LocalFireDepartment
        nearbyTarget is NearbyTarget.RaidAltar -> Icons.Filled.LocalFireDepartment
        nearbyTarget is NearbyTarget.TreeNode -> Icons.Filled.Forest
        nearbyTarget is NearbyTarget.MineNode -> Icons.Filled.Hardware
        nearbyTarget is NearbyTarget.FarmPlot -> Icons.Filled.Agriculture
        nearbyTarget is NearbyTarget.Animal -> Icons.Filled.Pets
        nearbyTarget is NearbyTarget.FishingPier -> Icons.Filled.Phishing
        nearbyTarget is NearbyTarget.HousePortal ||
            nearbyTarget is NearbyTarget.EstateGate ||
            nearbyTarget is NearbyTarget.EstateExitGate ||
            nearbyTarget is NearbyTarget.EstateHouse -> Icons.Filled.Castle
        nearbyTarget is NearbyTarget.EstateSteward -> Icons.Filled.Storefront
        nearbyTarget is NearbyTarget.PlaceEstateItem -> Icons.Filled.Agriculture
        nearbyTarget is NearbyTarget.Villager -> Icons.Filled.Forum
        nearbyTarget is NearbyTarget.TradeBoard ||
            nearbyTarget is NearbyTarget.WeaponStall ||
            nearbyTarget is NearbyTarget.SeedStall ||
            nearbyTarget is NearbyTarget.MagicStall -> Icons.Filled.Storefront
        nearbyTarget is NearbyTarget.QuestBoard -> Icons.Filled.Forum
        nearbyTarget is NearbyTarget.RankMonument -> Icons.Filled.EmojiEvents
        else -> Icons.Filled.TouchApp
    }

    val actionLabel = when {
        fishing.isWaitingForBite -> "Pancing"
        fishing.active -> "TARIK!"
        nearbyTarget != null -> nearbyTarget.actionVerb
        else -> "Aksi"
    }

    val seedName = remember(selectedSeedId) {
        GameCatalog.itemById[selectedSeedId]?.name?.replace("Benih ", "") ?: "Benih"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Context prompt chip above buttons when near an interactable
        AnimatedVisibility(
            visible = nearbyTarget != null && !fishing.active,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                color = DeepForestBg.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = nearbyTarget?.label ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = SovereignGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Delete placed Farm Plot button when standing near one in Wilayahku
            AnimatedVisibility(
                visible = nearbyTarget is NearbyTarget.FarmPlot && !fishing.active,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    onClick = onRemoveFarmPlot,
                    shape = CircleShape,
                    color = Color(0xFFC62828).copy(alpha = 0.94f),
                    border = BorderStroke(2.2.dp, Color(0xFFFFCDD2)),
                    modifier = Modifier
                        .size(62.dp)
                        .testTag("btn_remove_farm_plot")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Hapus Tanah",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Hapus",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            // Big Red "X" Cancel-Hold button right next to Action controls when carrying a seed/item!
            AnimatedVisibility(
                visible = heldItemId != null && !fishing.active,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    onClick = onClearHeldItem,
                    shape = CircleShape,
                    color = Color(0xFFD93838).copy(alpha = 0.94f),
                    border = BorderStroke(2.2.dp, Color(0xFFFFD5D5)),
                    modifier = Modifier
                        .size(66.dp)
                        .testTag("btn_cancel_held_item")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Simpan Barang",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "Simpan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Left sub-column: X (Seed) & B (Sprint hold)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // X: Jurus Aether Skill (in Combat Zones) or Switch Seed (in Safe Valley)
                val showSkill = inCombatZone || isCombatTarget
                val skillReady = skillCooldown <= 0f
                Surface(
                    onClick = if (showSkill) onSpecialSkill else onCycleSeed,
                    shape = CircleShape,
                    color = when {
                        showSkill && skillReady -> Color(0xFF4B2B85).copy(alpha = 0.92f)
                        showSkill -> ForestPanelSurface.copy(alpha = 0.72f)
                        else -> ForestPanelSurface.copy(alpha = 0.90f)
                    },
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            showSkill && skillReady -> Color(0xFFD6B5FF)
                            showSkill -> MutedSageText
                            else -> MeadowEmerald.copy(alpha = 0.75f)
                        }
                    ),
                    modifier = Modifier
                        .size(54.dp)
                        .testTag(if (showSkill) "action_skill_button" else "action_seed_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (showSkill) Icons.Filled.AutoAwesome else Icons.Filled.Eco,
                            contentDescription = if (showSkill) "Jurus Tebasan Aether" else "Ganti Benih",
                            tint = if (showSkill) {
                                if (skillReady) Color(0xFFF2C14E) else MutedSageText
                            } else MeadowEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (showSkill) {
                                if (skillReady) "Jurus" else "${skillCooldown.toInt() + 1}d"
                            } else "${seedName.take(4)} $seedCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentText,
                            maxLines = 1
                        )
                    }
                }

                // B: Hold to Sprint
                Surface(
                    shape = CircleShape,
                    color = if (sprinting) LakeTurquoise else ForestPanelSurface.copy(alpha = 0.90f),
                    border = BorderStroke(1.5.dp, LakeTurquoise),
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("action_sprint_button")
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                onSprintChanged(true)
                                waitForUpOrCancellation()
                                onSprintChanged(false)
                            }
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Tahan untuk Lari",
                            tint = if (sprinting) DeepForestBg else LakeTurquoise,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Lari",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sprinting) DeepForestBg else ParchmentText
                        )
                    }
                }
            }

            // Right main column: Y (Eat/Energy) above Giant A (Primary Context Action)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Row of Quick HP Potion (shows potion icon if in bag, empty circle if 0) + Quick Eat (STA only)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // HP Potion Button
                    Surface(
                        onClick = onQuickHpPotion,
                        shape = CircleShape,
                        color = if (hpPotionCount > 0) ForestPanelSurface.copy(alpha = 0.92f) else ForestPanelSurface.copy(alpha = 0.38f),
                        border = BorderStroke(
                            width = 1.8.dp,
                            color = if (hpPotionCount > 0) CrimsonAlert.copy(alpha = 0.90f) else CrimsonAlert.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("action_hp_potion_button")
                    ) {
                        if (hpPotionCount > 0) {
                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(id = R.drawable.ico_health_potion),
                                    contentDescription = "Minum Potion HP",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "×$hpPotionCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .background(CrimsonAlert.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }

                    // Y: Quick Eat for STA (Tenaga) Only
                    Surface(
                        onClick = onQuickEat,
                        shape = CircleShape,
                        color = ForestPanelSurface.copy(alpha = 0.90f),
                        border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("action_eat_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fastfood,
                                contentDescription = "Makan Pulihkan Tenaga",
                                tint = SovereignGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Makan",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentText
                            )
                        }
                    }
                }

                // A: Primary Tactile Action Button
                val highlighted = nearbyTarget != null || fishing.active
                val primaryContainer = when {
                    fishing.active -> LakeTurquoise
                    isCombatTarget -> CrimsonAlert
                    highlighted -> SovereignGold
                    else -> ForestPanelSurface.copy(alpha = 0.92f)
                }
                val primaryContent = when {
                    isCombatTarget -> ParchmentText
                    highlighted -> DeepForestBg
                    else -> ParchmentText
                }
                Surface(
                    onClick = onPrimaryAction,
                    shape = CircleShape,
                    color = primaryContainer,
                    border = BorderStroke(
                        width = 2.5.dp,
                        color = if (highlighted) ParchmentText else ForestBorder
                    ),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .size(82.dp)
                        .testTag("action_primary_button")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = actionIcon,
                            contentDescription = actionLabel,
                            tint = if (highlighted) primaryContent else MutedSageText,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = primaryContent,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FishingMinigameOverlay(
    fishing: FishingMinigameState,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fishName = GameCatalog.itemById[fishing.targetFishId]?.name ?: "Ikan"
    Surface(
        modifier = modifier.width(310.dp),
        shape = RoundedCornerShape(18.dp),
        color = DeepForestBg.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, LakeTurquoise)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Phishing, contentDescription = null, tint = LakeTurquoise, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Memancing: $fishName?",
                        style = MaterialTheme.typography.titleSmall,
                        color = ParchmentText
                    )
                }
                IconButton(onClick = onCancel) {
                    Icon(Icons.Filled.Close, contentDescription = "Batal Memancing", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = "IKAN MENYAMBAR! Tekan TARIK saat garis di zona hijau!",
                style = MaterialTheme.typography.bodySmall,
                color = MeadowEmerald,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                // Track
                drawRoundRect(
                    color = ForestPanelSurface,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(12f, 12f)
                )
                // Catch Zone (Green)
                val zStart = size.width * fishing.zoneStart
                val zWidth = size.width * fishing.zoneWidth
                drawRoundRect(
                    color = MeadowEmerald,
                    topLeft = Offset(zStart, 3f),
                    size = Size(zWidth, size.height - 6f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Moving Cursor (Gold)
                val cx = (size.width * fishing.cursorPos).coerceIn(6f, size.width - 6f)
                drawRoundRect(
                    color = SovereignGold,
                    topLeft = Offset(cx - 5f, 0f),
                    size = Size(10f, size.height),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
        }
    }
}
