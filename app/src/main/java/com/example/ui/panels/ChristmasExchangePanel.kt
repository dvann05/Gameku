package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChristmasEvent
import com.example.data.PlayerSave
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun ChristmasExchangePanel(
    save: PlayerSave,
    onExchange: (String) -> Unit,
    onClose: () -> Unit
) {
    val giftCount = save.countOf(ChristmasEvent.GIFT_ITEM_ID)
    PanelModalFrame(
        title = "Tukar Kado Natal — Sinterklas",
        subtitle = "Event Natal Berlaku s/d 2 Januari 2027 • Hadiah Permanen!",
        icon = Icons.Filled.Storefront,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Santa greeting header card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF2B1418),
                border = BorderStroke(1.2.dp, Color(0xFFE53935).copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF3E161B), Color(0xFF1A2E22))
                            )
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.spr_npc_santa),
                        contentDescription = "Sinterklas",
                        modifier = Modifier.size(66.dp),
                        contentScale = ContentScale.Fit
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ho ho ho! Selamat Natal, ${save.displayName}!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SovereignGold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Burulah Goblin Pencuri Kado di seluruh map (1 Kado/kill). Tukar 500 Kado Natal dengan senjata eksklusif permanen sebelum 3 Januari 2027!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF5EFE6)
                        )
                    }
                }
            }

            // Player's current Kado Natal balance
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ForestCardSurface,
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ico_christmas_gift),
                            contentDescription = "Kado Natal",
                            modifier = Modifier.size(34.dp),
                            contentScale = ContentScale.Fit
                        )
                        Column {
                            Text(
                                text = "Kado Natal Dimiliki",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSageText
                            )
                            Text(
                                text = "$giftCount Kado",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = SovereignGold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF3E1B1B)
                    ) {
                        Text(
                            text = "Berakhir 3 Jan 2027",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFCDD2)
                        )
                    }
                }
            }

            // Exchange reward cards (500 Kado each)
            for (offer in ChristmasEvent.exchangeOffers) {
                val ownedCount = save.countOf(offer.rewardItemId)
                val canAfford = giftCount >= offer.costGifts
                val progress = (giftCount.toFloat() / offer.costGifts.toFloat()).coerceIn(0f, 1f)
                val iconRes = itemIconRes(offer.rewardItemId) ?: R.drawable.ico_christmas_gift

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(
                        1.2.dp,
                        if (canAfford) SovereignGold else ForestBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1B242B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = offer.title,
                                    modifier = Modifier.size(50.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = offer.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ParchmentText
                                    )
                                    if (ownedCount > 0) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MeadowEmerald.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = "Dimiliki ×$ownedCount",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MeadowEmerald
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = offer.classTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF80D8FF)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = offer.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSageText
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (canAfford) MeadowEmerald else SovereignGold,
                            trackColor = Color(0xFF1D2824)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Syarat: ${giftCount.coerceAtMost(offer.costGifts)} / ${offer.costGifts} Kado Natal",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (canAfford) MeadowEmerald else ParchmentText
                            )
                            Button(
                                onClick = { onExchange(offer.rewardItemId) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canAfford) CrimsonAlert else Color(0xFF3A4441),
                                    contentColor = Color.White,
                                    disabledContainerColor = Color(0xFF2B3532),
                                    disabledContentColor = MutedSageText
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ico_christmas_gift),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tukar ${offer.costGifts} Kado",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Catatan: Mulai 3 Januari 2027, seluruh dekorasi Natal, Goblin Pencuri Kado, NPC Sinterklas, dan sisa Kado Natal akan hilang otomatis. Senjata hadiah yang sudah berhasil ditukar TIDAK akan hilang dan dapat digunakan selamanya!",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSageText
            )
        }
    }
}
