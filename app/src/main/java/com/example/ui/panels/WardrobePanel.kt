package com.example.ui.panels

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CharacterAppearance
import com.example.data.CosmeticCatalog
import com.example.data.CosmeticItemDef
import com.example.data.CosmeticSlot
import com.example.data.PlayerSave
import com.example.ui.game.drawHeroCharacter
import com.example.ui.theme.CrystalViolet
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun WardrobePanel(
    save: PlayerSave,
    onSelectSkin: (String) -> Unit,
    onSelectHairStyle: (String) -> Unit,
    onSelectHairColor: (String) -> Unit,
    onEquipOrBuyCosmetic: (String) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(1) } // 0=Wajah, 1=Kostum, 2=Kepala, 3=Jubah, 4=Aura
    var previewAppearance by remember(save.appearance) { mutableStateOf(save.appearance) }
    var previewFacingIdx by remember { mutableIntStateOf(0) } // 0=front, 1=right, 2=left

    val infiniteTransition = rememberInfiniteTransition(label = "wardrobe_preview")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 62.83f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "preview_time"
    )

    val cosmeticBonusTotal = remember(save.ownedCosmetics) {
        save.ownedCosmetics.distinct().sumOf { CosmeticCatalog.byId[it]?.powerBonus ?: 0 }
    }

    PanelModalFrame(
        title = "Butik & Kostum Karakter",
        subtitle = "Ubah penampilan, coba kostum mewah & raih bonus Kekuasaan (+$cosmeticBonusTotal)",
        icon = Icons.Filled.Checkroom,
        gold = save.gold,
        onClose = onClose
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LEFT PANE: Luxury Live Animated Character Stage
            Surface(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(18.dp),
                color = DeepForestBg,
                border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SovereignGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(13.dp))
                                Text(
                                    text = if (previewAppearance == save.appearance) "Dipakai" else "Pratinjau",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SovereignGold
                                )
                            }
                        }

                        Surface(
                            onClick = { previewFacingIdx = (previewFacingIdx + 1) % 3 },
                            shape = CircleShape,
                            color = ForestCardSurface,
                            border = BorderStroke(1.dp, ForestBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("wardrobe_rotate_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Refresh,
                                    contentDescription = "Putar Arah Karakter",
                                    tint = ParchmentText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Animated Canvas Pedestal
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height * 0.56f

                            // Spotlight glow behind character
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        SovereignGold.copy(alpha = 0.24f),
                                        MeadowEmerald.copy(alpha = 0.12f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy - 18f),
                                    radius = size.minDimension * 0.52f
                                ),
                                radius = size.minDimension * 0.52f,
                                center = Offset(cx, cy - 18f)
                            )

                            // Velvet marble pedestal
                            drawOval(
                                color = Color(0xFF1F382B),
                                topLeft = Offset(cx - 72f, cy + 36f),
                                size = Size(144f, 40f)
                            )
                            drawOval(
                                color = SovereignGold.copy(alpha = 0.7f),
                                topLeft = Offset(cx - 72f, cy + 36f),
                                size = Size(144f, 40f),
                                style = Stroke(width = 3f)
                            )

                            val fx = when (previewFacingIdx) {
                                1 -> 1f
                                2 -> -1f
                                else -> 0f
                            }
                            val fy = if (previewFacingIdx == 0) 1f else 0.1f

                            drawHeroCharacter(
                                cx = cx,
                                cy = cy + 6f,
                                appearance = previewAppearance,
                                facingX = fx,
                                facingY = fy,
                                walkPhase = animTime * 1.4f,
                                moving = false,
                                swingTimer = 0f,
                                worldTime = animTime,
                                scale = (size.minDimension / 115f).coerceIn(1.7f, 2.75f),
                                showShadow = false
                            )
                        }
                    }

                    // Name & Reset Preview Footer
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = save.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = save.sovereignTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (previewAppearance != save.appearance) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = { previewAppearance = save.appearance },
                                border = BorderStroke(1.dp, MutedSageText),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Reset Pratinjau", style = MaterialTheme.typography.labelSmall, color = ParchmentText)
                            }
                        }
                    }
                }
            }

            // RIGHT PANE: Category Tabs & Luxury Catalogue
            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight()
            ) {
                PanelTabRow(
                    tabs = listOf("Wajah", "Kostum", "Kepala", "Jubah", "Aura"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (selectedTab == 0) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        item {
                            Text("Warna Kulit", style = MaterialTheme.typography.titleSmall, color = SovereignGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CosmeticCatalog.skinTones.forEach { tone ->
                                    val selected = save.appearance.skinId == tone.id
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(tone.color)
                                                .border(
                                                    width = if (selected) 3.dp else 1.5.dp,
                                                    color = if (selected) SovereignGold else ForestBorder,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onSelectSkin(tone.id)
                                                    previewAppearance = previewAppearance.copy(skinId = tone.id)
                                                }
                                                .testTag("skin_${tone.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = DeepForestBg, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(tone.name, style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                    }
                                }
                            }
                        }

                        item {
                            Text("Gaya Rambut", style = MaterialTheme.typography.titleSmall, color = SovereignGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CosmeticCatalog.hairStyles.forEach { style ->
                                    val selected = save.appearance.hairStyle == style.id
                                    Surface(
                                        onClick = {
                                            onSelectHairStyle(style.id)
                                            previewAppearance = previewAppearance.copy(hairStyle = style.id)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) SovereignGold else ForestCardSurface,
                                        border = BorderStroke(1.dp, if (selected) SovereignGold else ForestBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("hair_style_${style.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = style.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) DeepForestBg else ParchmentText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("Warna Rambut", style = MaterialTheme.typography.titleSmall, color = SovereignGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CosmeticCatalog.hairColors.forEach { hc ->
                                    val selected = save.appearance.hairColor == hc.id
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(hc.color)
                                                .border(
                                                    width = if (selected) 3.dp else 1.5.dp,
                                                    color = if (selected) SovereignGold else ForestBorder,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    onSelectHairColor(hc.id)
                                                    previewAppearance = previewAppearance.copy(hairColor = hc.id)
                                                }
                                                .testTag("hair_color_${hc.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = if (hc.id == "hair_ebony" || hc.id == "hair_chestnut") ParchmentText else DeepForestBg,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(hc.name, style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val slot = when (selectedTab) {
                        1 -> CosmeticSlot.OUTFIT
                        2 -> CosmeticSlot.HAT
                        3 -> CosmeticSlot.CAPE
                        else -> CosmeticSlot.AURA
                    }
                    val slotItems = remember(slot) { CosmeticCatalog.cosmeticsForSlot(slot) }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(slotItems, key = { it.id }) { item ->
                            val equipped = isCosmeticEquipped(save.appearance, item)
                            val owned = save.ownsCosmetic(item.id)
                            val previewing = isCosmeticEquipped(previewAppearance, item)

                            CosmeticItemRow(
                                item = item,
                                equipped = equipped,
                                owned = owned,
                                previewing = previewing,
                                canAfford = save.gold >= item.goldPrice,
                                onPreview = {
                                    previewAppearance = applyCosmeticToAppearance(previewAppearance, item)
                                },
                                onAction = {
                                    onEquipOrBuyCosmetic(item.id)
                                    if (owned || save.gold >= item.goldPrice) {
                                        previewAppearance = applyCosmeticToAppearance(save.appearance, item)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CosmeticItemRow(
    item: CosmeticItemDef,
    equipped: Boolean,
    owned: Boolean,
    previewing: Boolean,
    canAfford: Boolean,
    onPreview: () -> Unit,
    onAction: () -> Unit
) {
    val rarityColor = when (item.rarity) {
        "Legendaris" -> SovereignGold
        "Epik" -> CrystalViolet
        "Langka" -> LakeTurquoise
        else -> MutedSageText
    }
    Surface(
        onClick = onPreview,
        shape = RoundedCornerShape(14.dp),
        color = if (equipped) MeadowEmerald.copy(alpha = 0.14f) else ForestCardSurface,
        border = BorderStroke(
            width = if (equipped || previewing) 1.5.dp else 1.dp,
            color = when {
                equipped -> MeadowEmerald
                previewing -> SovereignGold
                else -> ForestBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Dual-tone luxury swatch badge
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(item.primaryColor, item.accentColor))
                        )
                        .border(1.5.dp, ParchmentText.copy(alpha = 0.6f), CircleShape)
                )

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = ParchmentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = rarityColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = item.rarity,
                                style = MaterialTheme.typography.labelSmall,
                                color = rarityColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (item.powerBonus > 0) "${item.description} (+${item.powerBonus} Kekuasaan)" else item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSageText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                equipped -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MeadowEmerald.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, MeadowEmerald),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Dipakai", color = MeadowEmerald, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                owned -> {
                    OutlinedButton(
                        onClick = onAction,
                        border = BorderStroke(1.dp, SovereignGold),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("equip_cosmetic_${item.id}")
                    ) {
                        Text("Pakai", color = SovereignGold, fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    Button(
                        onClick = onAction,
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("buy_cosmetic_${item.id}")
                    ) {
                        Text("${item.goldPrice}G", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun isCosmeticEquipped(app: CharacterAppearance, item: CosmeticItemDef): Boolean = when (item.slot) {
    CosmeticSlot.OUTFIT -> app.outfitId == item.id
    CosmeticSlot.HAT -> app.hatId == item.id
    CosmeticSlot.CAPE -> app.capeId == item.id
    CosmeticSlot.AURA -> app.auraId == item.id
}

private fun applyCosmeticToAppearance(app: CharacterAppearance, item: CosmeticItemDef): CharacterAppearance =
    when (item.slot) {
        CosmeticSlot.OUTFIT -> app.copy(outfitId = item.id)
        CosmeticSlot.HAT -> app.copy(hatId = item.id)
        CosmeticSlot.CAPE -> app.copy(capeId = item.id)
        CosmeticSlot.AURA -> app.copy(auraId = item.id)
    }
