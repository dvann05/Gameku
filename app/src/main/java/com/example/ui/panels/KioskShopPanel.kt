package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.GameItemDef
import com.example.data.ItemCategory
import com.example.data.PlayerSave
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

enum class KioskKind(val title: String, val subtitle: String, val category: ItemCategory) {
    WEAPONS(
        title = "Kios Senjata & Pedang ∞",
        subtitle = "30 Pedang Legendaris • Stok Unlimited • Otomatis dipakai karakter!",
        category = ItemCategory.WEAPON
    ),
    SEEDS(
        title = "Kios Benih Sayur & Buah ∞",
        subtitle = "32 Jenis Benih Segar • Stok Unlimited • Otomatis dibawa ke ladang!",
        category = ItemCategory.SEED
    ),
    MAGIC(
        title = "Kios Ramuan & Sihir ∞",
        subtitle = "Ramuan Pemulih HP & Energi • Stok Unlimited untuk berburu & Raid!",
        category = ItemCategory.CONSUMABLE
    )
}

@Composable
fun KioskShopPanel(
    kind: KioskKind,
    save: PlayerSave,
    onBuyItem: (String, Int) -> Unit,
    onClose: () -> Unit
) {
    val shopItems = remember(kind) {
        GameCatalog.items.filter { it.category == kind.category && it.buyPrice != null }
    }
    PanelModalFrame(
        title = kind.title,
        subtitle = kind.subtitle,
        icon = Icons.Filled.Storefront,
        gold = save.gold,
        onClose = onClose
    ) {
        ShopItemGridContent(
            items = shopItems,
            save = save,
            isSeedShop = kind == KioskKind.SEEDS,
            onBuyItem = onBuyItem
        )
    }
}

@Composable
fun ShopItemGridContent(
    items: List<GameItemDef>,
    save: PlayerSave,
    isSeedShop: Boolean,
    onBuyItem: (String, Int) -> Unit
) {
    var selectedId by remember(items) { mutableStateOf(items.firstOrNull()?.id) }
    val selected = items.firstOrNull { it.id == selectedId } ?: items.firstOrNull()

    Column(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 86.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(items, key = { it.id }) { item ->
                val price = item.buyPrice ?: 0
                val isSelected = item.id == selected?.id
                val owned = save.countOf(item.id)
                val iconRes = itemIconRes(item.id)
                val wFx = GameCatalog.weaponEffectById[item.id]

                Surface(
                    onClick = { selectedId = item.id },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) DeepForestBg else Color(0xFFF6E9CC),
                    border = BorderStroke(
                        width = if (isSelected) 2.2.dp else 1.2.dp,
                        color = if (isSelected) SovereignGold else if (wFx != null) Color(wFx.quality.colorHex) else ForestBorder
                    ),
                    shadowElevation = if (isSelected) 4.dp else 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(item.color.copy(alpha = 0.20f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconRes != null) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            if (wFx != null) {
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = Color(wFx.quality.colorHex),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(2.dp)
                                ) {
                                    Text(
                                        text = wFx.quality.label.take(3).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "∞",
                                style = MaterialTheme.typography.labelSmall,
                                color = MeadowEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 3.dp, top = 1.dp)
                            )
                            if (owned > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ParchmentText.copy(alpha = 0.88f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                ) {
                                    Text(
                                        text = "×$owned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFE599),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${price}G",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (selected != null) {
            val price = selected.buyPrice ?: 0
            val owned = save.countOf(selected.id)
            val iconRes = itemIconRes(selected.id)
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepForestBg,
                border = BorderStroke(1.8.dp, SovereignGold),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(selected.color.copy(alpha = 0.24f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconRes != null) {
                            Image(
                                painter = painterResource(id = iconRes),
                                contentDescription = selected.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                    val selWfx = GameCatalog.weaponEffectById[selected.id]
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selWfx != null) "${selected.name} [${selWfx.quality.label}] • Tas: $owned" else "${selected.name}  •  Di Tas: $owned",
                            style = MaterialTheme.typography.titleSmall,
                            color = ParchmentText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (selWfx != null) "Efek ${selWfx.effectType.label}: ${selWfx.summary} • +${selected.powerValue / 4} ATK" else selected.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selWfx != null) Color(selWfx.quality.colorHex) else MutedSageText,
                            fontWeight = if (selWfx != null) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { onBuyItem(selected.id, 1) },
                            enabled = save.gold >= price,
                            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Beli 1 (${price}G)")
                        }
                        val bulkQty = if (isSeedShop) 10 else 5
                        OutlinedButton(
                            onClick = { onBuyItem(selected.id, bulkQty) },
                            enabled = save.gold >= price * bulkQty,
                            border = BorderStroke(1.dp, SovereignGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("${bulkQty}x", color = SovereignGold)
                        }
                    }
                }
            }
        }
    }
}
