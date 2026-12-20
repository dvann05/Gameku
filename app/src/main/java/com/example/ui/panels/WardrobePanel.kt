package com.example.ui.panels

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CharacterTiers
import com.example.data.PlayerSave
import com.example.ui.game.GameSpriteAtlas
import com.example.ui.game.drawSprite
import com.example.ui.game.rememberGameSpriteAtlas
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun AnimatedTierCharacterPreview(
    tier: Int,
    fightMode: Boolean,
    atlas: GameSpriteAtlas,
    modifier: Modifier = Modifier
) {
    val tierDef = CharacterTiers.byTier(tier)
    val frames = remember(tier) { atlas.getTierCharacterFrames(tier) }

    val infiniteTransition = rememberInfiniteTransition(label = "tier_char_preview")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 62.83f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "tier_anim_t"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val footY = size.height * 0.82f

        // Radiant royal pedestal glow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    tierDef.accentColor.copy(alpha = 0.42f),
                    tierDef.accentColor.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(cx, footY),
                radius = size.minDimension * 0.44f
            ),
            topLeft = Offset(cx - size.width * 0.40f, footY - 22f),
            size = Size(size.width * 0.80f, 44f)
        )
        drawOval(
            color = SovereignGold.copy(alpha = 0.55f),
            topLeft = Offset(cx - size.width * 0.30f, footY - 12f),
            size = Size(size.width * 0.60f, 24f),
            style = Stroke(width = 2.5f)
        )

        val frameIdx = ((animTime * if (fightMode) 7.2f else 6.0f).toInt()) and 3
        val bmp = if (fightMode) {
            val comboPhase = ((animTime * 0.9f).toInt()) % 5
            when (comboPhase) {
                0, 1 -> frames.attackRight[frameIdx]
                2 -> frames.attackDown[frameIdx]
                3 -> frames.spin
                else -> frames.attackLeft[frameIdx]
            }
        } else {
            val cycle = ((animTime * 0.55f).toInt()) % 4
            when (cycle) {
                0 -> frames.down[frameIdx]
                1 -> frames.right[frameIdx]
                2 -> frames.up[frameIdx]
                else -> frames.left[frameIdx]
            }
        }

        val walkBob = if (!fightMode) kotlin.math.abs(kotlin.math.sin(animTime * 6.0f)) * 2.5f else 0f
        val targetH = (size.height * 0.84f).coerceIn(112f, 230f)
        drawSprite(
            bitmap = bmp,
            cx = cx,
            bottomY = footY + 6f - walkBob,
            targetHeight = targetH
        )
    }
}

@Composable
fun CharacterCreationOverlay(
    suggestedName: String,
    onConfirm: (String) -> Unit
) {
    val atlas = rememberGameSpriteAtlas()
    var nameDraft by remember(suggestedName) {
        mutableStateOf(
            if (suggestedName.isBlank() || suggestedName == "Perintis" || suggestedName == "Perintis Lembah") "" else suggestedName
        )
    }
    var fightMode by remember { mutableStateOf(false) }
    val tier1 = CharacterTiers.byTier(1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF142419), Color(0xFF1F3326), Color(0xFF101C14))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 680.dp)
                .fillMaxHeight(0.88f),
            shape = RoundedCornerShape(24.dp),
            color = ForestPanelSurface,
            border = BorderStroke(2.5.dp, SovereignGold),
            shadowElevation = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Animated Tier 1 Character Preview Stage
                Surface(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight(),
                    shape = RoundedCornerShape(18.dp),
                    color = DeepForestBg,
                    border = BorderStroke(1.8.dp, SovereignGold.copy(alpha = 0.8f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = tier1.accentColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, tier1.accentColor)
                        ) {
                            Text(
                                text = "${tier1.name} (${tier1.levelRangeLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        AnimatedTierCharacterPreview(
                            tier = 1,
                            fightMode = fightMode,
                            atlas = atlas,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { fightMode = false },
                                border = BorderStroke(1.2.dp, if (!fightMode) SovereignGold else ForestBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Filled.DirectionsWalk, contentDescription = null, tint = if (!fightMode) SovereignGold else MutedSageText, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Jalan", style = MaterialTheme.typography.labelSmall, color = if (!fightMode) SovereignGold else MutedSageText)
                            }
                            OutlinedButton(
                                onClick = { fightMode = true },
                                border = BorderStroke(1.2.dp, if (fightMode) SovereignGold else ForestBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Filled.SportsMartialArts, contentDescription = null, tint = if (fightMode) SovereignGold else MutedSageText, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Tarung", style = MaterialTheme.typography.labelSmall, color = if (fightMode) SovereignGold else MutedSageText)
                            }
                        }
                    }
                }

                // RIGHT: Character Name Input & Mulai Button
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Selamat Datang di Lembah Agung",
                        style = MaterialTheme.typography.labelMedium,
                        color = SovereignGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Buat Karaktermu",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ParchmentText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Masukkan nama petualangmu. Kamu akan memulai dengan kostum Tier 1 dan membuka Tier 2–5 seiring kenaikan level!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSageText
                    )
                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { if (it.length <= 24) nameDraft = it },
                        label = { Text("Nama Karakter") },
                        placeholder = { Text("Contoh: Arya, KsatriaLembah...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (nameDraft.trim().length >= 2) onConfirm(nameDraft.trim())
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    Button(
                        onClick = { onConfirm(nameDraft.trim()) },
                        enabled = nameDraft.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SovereignGold,
                            contentColor = DeepForestBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "MULAI PETUALANGAN",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WardrobePanel(
    save: PlayerSave,
    onSelectTier: (Int) -> Unit,
    onSelectSkin: (String) -> Unit,
    onSelectHairStyle: (String) -> Unit,
    onSelectHairColor: (String) -> Unit,
    onEquipOrBuyCosmetic: (String) -> Unit,
    onClose: () -> Unit
) {
    val atlas = rememberGameSpriteAtlas()
    var previewTier by remember(save.appearance.equippedTier) { mutableIntStateOf(save.appearance.equippedTier.coerceIn(1, 5)) }
    var fightMode by remember { mutableStateOf(false) }

    val selectedTierDef = CharacterTiers.byTier(previewTier)
    val isUnlocked = CharacterTiers.isUnlocked(previewTier, save.level)
    val isEquipped = save.appearance.equippedTier == previewTier

    PanelModalFrame(
        title = "Kostum & Tier Karakter",
        subtitle = "Level ${save.level} • Pilih Tier yang sudah terbuka (Tier sebelumnya tetap bisa dipakai)",
        icon = Icons.Filled.Checkroom,
        gold = save.gold,
        onClose = onClose
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // LEFT PANE: Live Animated Character Preview + Stats + Equip Button
            Surface(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(16.dp),
                color = DeepForestBg,
                border = BorderStroke(1.6.dp, selectedTierDef.accentColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedTierDef.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedTierDef.levelRangeLabel}  •  +${selectedTierDef.bonusAtk} ATK  +${selectedTierDef.bonusHp} HP",
                            style = MaterialTheme.typography.labelSmall,
                            color = selectedTierDef.accentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    AnimatedTierCharacterPreview(
                        tier = previewTier,
                        fightMode = fightMode,
                        atlas = atlas,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = { fightMode = false },
                            border = BorderStroke(1.dp, if (!fightMode) SovereignGold else ForestBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Jalan", style = MaterialTheme.typography.labelSmall, color = if (!fightMode) SovereignGold else MutedSageText)
                        }
                        OutlinedButton(
                            onClick = { fightMode = true },
                            border = BorderStroke(1.dp, if (fightMode) SovereignGold else ForestBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Tarung", style = MaterialTheme.typography.labelSmall, color = if (fightMode) SovereignGold else MutedSageText)
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = { onSelectTier(previewTier) },
                        enabled = isUnlocked && !isEquipped,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEquipped) MeadowEmerald else SovereignGold,
                            contentColor = DeepForestBg,
                            disabledContainerColor = if (isEquipped) MeadowEmerald.copy(alpha = 0.7f) else ForestCardSurface,
                            disabledContentColor = if (isEquipped) DeepForestBg else MutedSageText
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                    ) {
                        Text(
                            text = when {
                                isEquipped -> "SEDANG DIPAKAI"
                                isUnlocked -> "PAKAI TIER $previewTier"
                                else -> "TERKUNCI (LV. ${selectedTierDef.minLevel})"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // RIGHT PANE: Grid of Tier 1 - Tier 5
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 6.dp),
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight()
            ) {
                items(CharacterTiers.all, key = { it.tier }) { tierDef ->
                    val unlocked = CharacterTiers.isUnlocked(tierDef.tier, save.level)
                    val equipped = save.appearance.equippedTier == tierDef.tier
                    val isSelected = previewTier == tierDef.tier
                    val thumb = remember(tierDef.tier) { atlas.getTierCharacterFrames(tierDef.tier).down[0] }

                    Surface(
                        onClick = { previewTier = tierDef.tier },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) DeepForestBg else ForestCardSurface,
                        border = BorderStroke(
                            width = if (isSelected || equipped) 2.dp else 1.2.dp,
                            color = when {
                                equipped -> MeadowEmerald
                                isSelected -> SovereignGold
                                unlocked -> tierDef.accentColor.copy(alpha = 0.7f)
                                else -> ForestBorder
                            }
                        ),
                        shadowElevation = if (isSelected) 4.dp else 1.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(tierDef.accentColor.copy(alpha = if (unlocked) 0.22f else 0.08f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = thumb,
                                    contentDescription = tierDef.name,
                                    contentScale = ContentScale.Fit,
                                    alpha = if (unlocked) 1f else 0.42f,
                                    modifier = Modifier.size(50.dp)
                                )
                                if (!unlocked) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xCC1A120B),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Lock, contentDescription = "Terkunci", tint = CrimsonAlert, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                } else if (equipped) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MeadowEmerald,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Filled.Check, contentDescription = "Dipakai", tint = DeepForestBg, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "Tier ${tierDef.tier}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tierDef.levelRangeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) tierDef.accentColor else MutedSageText,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (tierDef.bonusAtk > 0) "+${tierDef.bonusAtk} ATK • +${tierDef.bonusHp} HP" else "Dasar (Adil)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSageText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
