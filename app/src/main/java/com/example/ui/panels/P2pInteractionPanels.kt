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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterTiers
import com.example.data.DirectTradeSession
import com.example.data.GameCatalog
import com.example.data.IncomingP2pPrompt
import com.example.data.P2pPromptKind
import com.example.data.PartyMemberInfo
import com.example.data.PlayerSave
import com.example.data.PrivateChatMessage
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrystalViolet
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun RemotePlayerProfileCard(
    player: PartyMemberInfo,
    isFriend: Boolean,
    isInSameLiveParty: Boolean,
    hasUnreadDm: Boolean,
    onAddFriend: () -> Unit,
    onRequestTrade: () -> Unit,
    onOpenPrivateChat: () -> Unit,
    onInviteParty: () -> Unit,
    onClose: () -> Unit
) {
    val tierDef = CharacterTiers.byTier(player.equippedTier)
    val weaponDef = player.weaponId.takeIf { it.isNotBlank() }?.let { GameCatalog.itemById[it] }
    val weaponIcon = weaponDef?.let { itemIconRes(it.id) }
    val accentColor = if (player.isPartyMember || isInSameLiveParty) LakeTurquoise else SovereignGold

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DeepForestBg.copy(alpha = 0.95f),
        border = BorderStroke(1.8.dp, accentColor.copy(alpha = 0.9f)),
        shadowElevation = 12.dp,
        modifier = Modifier.width(316.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header: Avatar Tier + Name + Level + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(tierDef.accentHex).copy(alpha = 0.24f),
                        border = BorderStroke(1.6.dp, Color(tierDef.accentHex)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "T${tierDef.tier}",
                                color = Color(tierDef.accentHex),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = player.displayName,
                                color = ParchmentText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = accentColor.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = "Lv.${player.level}",
                                    color = accentColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        val subLabel = buildString {
                            if (player.title.isNotBlank()) append("«${player.title}» • ")
                            if (isInSameLiveParty || player.isPartyMember) append("★ Satu Party")
                            else if (isFriend) append("✓ Teman")
                            else append("Online")
                            append(" • ${player.zone}")
                        }
                        Text(
                            text = subLabel,
                            color = if (player.title.isNotBlank()) SovereignGold else MutedSageText,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = ForestPanelSurface.copy(alpha = 0.9f),
                    modifier = Modifier.size(26.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("✕", color = ParchmentText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Equipped weapon & tier summary
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = ForestPanelSurface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, ForestBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (weaponIcon != null) {
                        Image(
                            painter = painterResource(id = weaponIcon),
                            contentDescription = weaponDef.name,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = SovereignGold,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Text(
                        text = weaponDef?.name ?: "Tanpa Senjata",
                        color = ParchmentText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = tierDef.name.substringAfter("• ").trim(),
                        color = Color(tierDef.accentHex),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Row 1: Tambah Teman + Trade
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ProfileActionChip(
                    label = if (isFriend) "✓ Teman" else "➕ Tambah Teman",
                    bgColor = if (isFriend) Color(0xFF1F3D2F) else Color(0xFF285943),
                    borderColor = Color(0xFF4CC97E),
                    onClick = onAddFriend,
                    modifier = Modifier.weight(1f)
                )
                ProfileActionChip(
                    label = "🤝 Trade",
                    bgColor = Color(0xFF4F3A19),
                    borderColor = SovereignGold,
                    onClick = onRequestTrade,
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Chat Pribadi + Party
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ProfileActionChip(
                    label = if (hasUnreadDm) "💬 Chat Pribadi •" else "💬 Chat Pribadi",
                    bgColor = Color(0xFF332752),
                    borderColor = Color(0xFFB388FF),
                    onClick = onOpenPrivateChat,
                    modifier = Modifier.weight(1f)
                )
                ProfileActionChip(
                    label = if (isInSameLiveParty) "★ Satu Party" else "⚔️ Ajak Party",
                    bgColor = Color(0xFF1A3E54),
                    borderColor = Color(0xFF4CC9F0),
                    onClick = onInviteParty,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileActionChip(
    label: String,
    bgColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.78f)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IncomingP2pPromptPopup(
    prompt: IncomingP2pPrompt,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val (title, body, accent) = when (prompt.kind) {
        P2pPromptKind.TRADE -> Triple(
            "🤝 Permintaan Trade",
            "Pemain ${prompt.fromName} (Lv.${prompt.fromLevel}) ingin melakukan Trade dengan Anda.",
            SovereignGold
        )
        P2pPromptKind.PARTY -> Triple(
            "⚔️ Undangan Party",
            "Pemain ${prompt.fromName} (Lv.${prompt.fromLevel}) ingin mengajak Anda bergabung ke Party.",
            Color(0xFF4CC9F0)
        )
        P2pPromptKind.FRIEND -> Triple(
            "➕ Permintaan Teman",
            "Pemain ${prompt.fromName} (Lv.${prompt.fromLevel}) ingin menambahkan Anda sebagai Teman.",
            MeadowEmerald
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DeepForestBg.copy(alpha = 0.97f),
            border = BorderStroke(2.dp, accent),
            shadowElevation = 16.dp,
            modifier = Modifier.width(340.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    color = accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = body,
                    color = ParchmentText,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )
                if (prompt.kind == P2pPromptKind.PARTY) {
                    Text(
                        text = "EXP & drop item dari Monster, Bos Raid, Tambang, Tebang Pohon & Mancing akan dibagikan ke seluruh anggota Party!",
                        color = LakeTurquoise,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
                ) {
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF237A4B)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("✓ Setuju", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Button(
                        onClick = onDecline,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert.copy(alpha = 0.9f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("✕ Tolak", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun DirectTradeDialog(
    session: DirectTradeSession,
    save: PlayerSave,
    onUpdateOffer: (Long, Map<String, Int>) -> Unit,
    onToggleReady: () -> Unit,
    onCancel: () -> Unit
) {
    var goldInput by remember(session.tradeId) { mutableStateOf(session.myOffer.gold.toString()) }
    LaunchedEffect(session.myOffer.gold) {
        if (goldInput.toLongOrNull() != session.myOffer.gold) {
            goldInput = session.myOffer.gold.toString()
        }
    }

    val inventoryEntries = remember(save.inventory) {
        save.inventory.entries
            .filter { it.value > 0L && GameCatalog.itemById.containsKey(it.key) }
            .sortedBy { GameCatalog.itemById[it.key]?.name ?: it.key }
    }

    fun setOfferGold(newGold: Long) {
        val clamped = newGold.coerceIn(0L, save.gold)
        goldInput = clamped.toString()
        onUpdateOffer(clamped, session.myOffer.items)
    }

    fun adjustOfferItem(itemId: String, delta: Int) {
        val maxOwned = save.countOf(itemId)
        val cur = session.myOffer.items[itemId] ?: 0
        val next = (cur + delta).coerceIn(0, maxOwned)
        val nextMap = session.myOffer.items.toMutableMap()
        if (next <= 0) nextMap.remove(itemId) else nextMap[itemId] = next
        onUpdateOffer(session.myOffer.gold, nextMap)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DeepForestBg.copy(alpha = 0.98f),
            border = BorderStroke(2.dp, SovereignGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🤝 Trade Langsung • ${session.partnerName}",
                        color = SovereignGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        onClick = onCancel,
                        shape = RoundedCornerShape(8.dp),
                        color = CrimsonAlert.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = "✕ Batal",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // 2-column body
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Left column: My offer + bag picker
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ForestPanelSurface.copy(alpha = 0.72f),
                        border = BorderStroke(
                            1.4.dp,
                            if (session.myReady) MeadowEmerald else ForestBorder
                        ),
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.padding(9.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tawaran Kamu (Koin: ${save.gold}G)",
                                    color = ParchmentText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (session.myReady) "✓ SIAP" else "Mengatur...",
                                    color = if (session.myReady) MeadowEmerald else SovereignGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            // Gold offer row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                OutlinedTextField(
                                    value = goldInput,
                                    onValueChange = { txt ->
                                        val digits = txt.filter { it.isDigit() }.take(8)
                                        goldInput = digits
                                        setOfferGold(digits.toLongOrNull() ?: 0L)
                                    },
                                    singleLine = true,
                                    label = { Text("Koin", fontSize = 10.sp) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = SovereignGold,
                                        unfocusedTextColor = SovereignGold,
                                        focusedBorderColor = SovereignGold,
                                        unfocusedBorderColor = ForestBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                )
                                listOf("+100" to 100L, "+500" to 500L, "0" to -1L).forEach { (lbl, amt) ->
                                    Surface(
                                        onClick = {
                                            if (amt < 0L) setOfferGold(0L) else setOfferGold(session.myOffer.gold + amt)
                                        },
                                        shape = RoundedCornerShape(7.dp),
                                        color = DeepForestBg,
                                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = lbl,
                                            color = SovereignGold,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }

                            // Inventory picker list
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(inventoryEntries, key = { it.key }) { (itemId, ownedQty) ->
                                    val def = GameCatalog.itemById[itemId] ?: return@items
                                    val offered = session.myOffer.items[itemId] ?: 0
                                    val iconRes = itemIconRes(itemId)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (offered > 0) Color(0xFF1F4231) else DeepForestBg.copy(alpha = 0.72f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (offered > 0) MeadowEmerald else ForestBorder.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (iconRes != null) {
                                                Image(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = def.name,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = def.name,
                                                    color = ParchmentText,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Tas: $ownedQty • Tawar: $offered",
                                                    color = if (offered > 0) MeadowEmerald else MutedSageText,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            if (offered > 0) {
                                                TradeQtyButton("-", Color(0xFF5A2525)) { adjustOfferItem(itemId, -1) }
                                            }
                                            TradeQtyButton("+1", Color(0xFF235A3B)) { adjustOfferItem(itemId, 1) }
                                            if (ownedQty >= 5) {
                                                TradeQtyButton("+5", Color(0xFF204D58)) { adjustOfferItem(itemId, 5) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Right column: Partner's live offer
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ForestPanelSurface.copy(alpha = 0.72f),
                        border = BorderStroke(
                            1.4.dp,
                            if (session.partnerReady) MeadowEmerald else ForestBorder
                        ),
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.padding(9.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tawaran ${session.partnerName}",
                                    color = ParchmentText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (session.partnerReady) "✓ SIAP" else "Menunggu...",
                                    color = if (session.partnerReady) MeadowEmerald else MutedSageText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DeepForestBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🪙 Koin: ${session.partnerOffer.gold} G",
                                    color = SovereignGold,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }

                            val partnerItems = session.partnerOffer.items.entries.toList()
                            if (partnerItems.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Belum ada item yang ditawarkan.",
                                        color = MutedSageText,
                                        fontSize = 11.5.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(partnerItems, key = { it.key }) { (itemId, qty) ->
                                        val def = GameCatalog.itemById[itemId]
                                        val iconRes = itemIconRes(itemId)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = DeepForestBg.copy(alpha = 0.82f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                if (iconRes != null) {
                                                    Image(
                                                        painter = painterResource(id = iconRes),
                                                        contentDescription = def?.name ?: itemId,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Text(
                                                    text = def?.name ?: itemId,
                                                    color = ParchmentText,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "×$qty",
                                                    color = SovereignGold,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom confirm bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (session.myReady && !session.partnerReady) {
                            "Menunggu ${session.partnerName} menekan Setuju..."
                        } else if (!session.myReady && session.partnerReady) {
                            "${session.partnerName} sudah siap! Tekan Setuju untuk menukar."
                        } else {
                            "Atur koin & item lalu tekan ✓ Setuju di kedua sisi."
                        },
                        color = MutedSageText,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onToggleReady,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (session.myReady) Color(0xFF6B5A1E) else Color(0xFF237A4B)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (session.myReady) "Batalkan Siap" else "✓ Setuju Trade",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TradeQtyButton(label: String, bg: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PrivateChatDialog(
    selfUid: String,
    partnerName: String,
    messages: List<PrivateChatMessage>,
    onSend: (String) -> Unit,
    onClose: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DeepForestBg.copy(alpha = 0.97f),
            border = BorderStroke(1.8.dp, Color(0xFFB388FF)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .width(420.dp)
                .heightIn(min = 210.dp, max = 320.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💬 Chat Pribadi • $partnerName",
                        color = CrystalViolet,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        onClick = onClose,
                        shape = CircleShape,
                        color = ForestPanelSurface,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("✕", color = ParchmentText, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Mulai obrolan pribadi dengan $partnerName...",
                            color = MutedSageText,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(messages) { msg ->
                            val isMine = msg.fromUid == selfUid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isMine) Color(0xFF285943) else ForestPanelSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isMine) MeadowEmerald.copy(alpha = 0.6f) else ForestBorder
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                        Text(
                                            text = if (isMine) "Kamu" else msg.fromName,
                                            color = if (isMine) Color(0xFFFFF3B0) else LakeTurquoise,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = msg.text,
                                            color = if (isMine) Color.White else ParchmentText,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(180) },
                        singleLine = true,
                        placeholder = { Text("Tulis pesan pribadi...", fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ParchmentText,
                            unfocusedTextColor = ParchmentText,
                            focusedBorderColor = Color(0xFFB388FF),
                            unfocusedBorderColor = ForestBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    )
                    Button(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onSend(draft)
                                draft = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A45B5)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text("Kirim", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
