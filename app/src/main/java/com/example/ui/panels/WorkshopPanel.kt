package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CraftRecipe
import com.example.data.GameCatalog
import com.example.data.PlayerSave
import com.example.game.WorkshopJob
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import kotlinx.coroutines.delay

private fun formatWorkshopDuration(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return when {
        h > 0 -> "${h}j ${m}m"
        m > 0 && s > 0 -> "$m mnt $s dtk"
        m > 0 -> "$m mnt"
        else -> "$s dtk"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkshopPanel(
    structureId: String,
    save: PlayerSave,
    activeJobs: List<WorkshopJob>,
    canPickup: Boolean,
    onProcess: (recipeId: String, times: Int) -> Unit,
    onPickupStructure: () -> Unit,
    onClose: () -> Unit
) {
    val isStone = structureId == "stone_workshop"
    val title = if (isStone) "Pondok Tukang Batu" else "Pondok Tukang Kayu"
    val subtitle = if (isStone) {
        "Olah Batu Granit, Bijih Besi, Bijih Emas & Bijih Kristal"
    } else {
        "Olah kayu bioma menjadi bahan bangunan & material bernilai"
    }
    val recipes: List<CraftRecipe> = if (isStone) {
        GameCatalog.stoneWorkshopRecipes
    } else {
        GameCatalog.woodWorkshopRecipes
    }
    val headerIconRes = if (isStone) R.drawable.ico_stone_workshop else R.drawable.ico_wood_workshop
    val workshopJobs = activeJobs.filter { it.workshopId == structureId }

    // Per-recipe selected batch quantity (player can freely adjust with - / + without limit!)
    val selectedQtyMap = remember(structureId) { mutableStateMapOf<String, Int>() }

    // Live clock for smooth countdown timers (idle when no jobs running to save battery/CPU)
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(workshopJobs.isNotEmpty()) {
        if (workshopJobs.isEmpty()) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(500L)
        }
    }

    PanelModalFrame(
        title = title,
        subtitle = subtitle,
        icon = Icons.Default.Build,
        gold = save.gold,
        onClose = onClose
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            // 1. Compact top workshop banner (scrolls naturally so it never blocks the recipe grid)
            item(key = "workshop_banner") {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(1.dp, ForestBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = headerIconRes),
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DeepForestBg.copy(alpha = 0.6f))
                                .padding(3.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isStone) "Tukang Batu & Peleburan Aktif" else "Tukang Kayu & Penggergajian Aktif",
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isStone) {
                                    "5 Granit → Balok • 6 Bijih Besi → Besi • 7 Bijih Emas → Emas • 8 Kristal → Permata"
                                } else {
                                    "Atur jumlah olahan dengan - / + secara bebas; tukang mengolah otomatis."
                                },
                                color = MutedSageText,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (canPickup) {
                            OutlinedButton(
                                onClick = onPickupStructure,
                                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Pindah", color = SovereignGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 2. Compact horizontal strip for active processing jobs (never covers the recipe grid)
            if (workshopJobs.isNotEmpty()) {
                item(key = "workshop_active_jobs") {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DeepForestBg.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Sedang Diolah Tukang (${workshopJobs.size}) • geser ke samping",
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(workshopJobs, key = { "${it.outputItemId}_${it.finishAtMs}" }) { job ->
                                    val outName = GameCatalog.itemById[job.outputItemId]?.name ?: job.outputItemId
                                    val outIcon = itemIconRes(job.outputItemId)
                                    val remMs = (job.finishAtMs - nowMs).coerceAtLeast(0L)
                                    val remSec = ((remMs + 999L) / 1000L).toInt()
                                    val totalMs = (job.totalSec.coerceAtLeast(1) * 1000L).toFloat()
                                    val progress = (1f - remMs / totalMs).coerceIn(0f, 1f)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ForestCardSurface.copy(alpha = 0.92f),
                                        border = BorderStroke(0.8.dp, ForestBorder),
                                        modifier = Modifier.width(136.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (outIcon != null) {
                                                    Image(
                                                        painter = painterResource(id = outIcon),
                                                        contentDescription = outName,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "${job.outputQty}x $outName",
                                                    color = ParchmentText,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = if (remSec <= 0) "✓" else formatWorkshopDuration(remSec),
                                                    color = MeadowEmerald,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp,
                                                    maxLines = 1
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { progress },
                                                color = MeadowEmerald,
                                                trackColor = ForestBorder.copy(alpha = 0.55f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(3.5.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. 2-Column Recipe Grid (items to craft)
            items(recipes.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowRecipes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowRecipes.forEach { recipe ->
                        val outDef = GameCatalog.itemById[recipe.outputItemId]
                        val outName = outDef?.name ?: recipe.outputItemId
                        val outIcon = itemIconRes(recipe.outputItemId)
                        val ownedOut = save.countOf(recipe.outputItemId)
                        val unitSec = recipe.cookSeconds.coerceAtLeast(30)

                        val maxCraftable = recipe.ingredients.entries.minOfOrNull { (reqId, reqQty) ->
                            if (reqQty <= 0) 0 else (save.countOf(reqId) / reqQty.toLong()).toInt()
                        } ?: 0
                        val rawQty = selectedQtyMap[recipe.id] ?: 1
                        val selectedQty = rawQty.coerceAtLeast(1)
                        val canCraftSelected = maxCraftable >= selectedQty
                        val totalDurationSec = unitSec * selectedQty
                        val totalOutputQty = recipe.outputQty * selectedQty

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ForestCardSurface,
                            border = BorderStroke(
                                1.2.dp,
                                if (canCraftSelected) MeadowEmerald.copy(alpha = 0.65f) else ForestBorder
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DeepForestBg.copy(alpha = 0.72f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (outIcon != null) {
                                            Image(
                                                painter = painterResource(id = outIcon),
                                                contentDescription = outName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .padding(2.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${totalOutputQty}x $outName",
                                            color = ParchmentText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Milik: $ownedOut • ${formatWorkshopDuration(unitSec)}",
                                                color = MutedSageText,
                                                fontSize = 9.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (outDef != null && outDef.sellPrice > 0) {
                                                Text(
                                                    text = "• ${outDef.sellPrice}G",
                                                    color = SovereignGold,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                // Ingredients row (scales live with selectedQty!)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    recipe.ingredients.forEach { (reqId, reqQty) ->
                                        val reqDef = GameCatalog.itemById[reqId]
                                        val reqName = reqDef?.name ?: reqId
                                        val reqIcon = itemIconRes(reqId)
                                        val have = save.countOf(reqId)
                                        val needTotal = reqQty.toLong() * selectedQty.toLong()
                                        val enough = have >= needTotal
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (enough) {
                                                MeadowEmerald.copy(alpha = 0.16f)
                                            } else {
                                                CrimsonAlert.copy(alpha = 0.14f)
                                            },
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (enough) MeadowEmerald.copy(alpha = 0.55f) else CrimsonAlert.copy(alpha = 0.45f)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (reqIcon != null) {
                                                    Image(
                                                        painter = painterResource(id = reqIcon),
                                                        contentDescription = reqName,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "$reqName: $have/$needTotal",
                                                    color = if (enough) ParchmentText else Color(0xFFFFB4A8),
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                // Quantity stepper (- / jumlah / + / Max) + Process button with live duration
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedQtyMap[recipe.id] = (selectedQty - 1).coerceAtLeast(1)
                                        },
                                        enabled = selectedQty > 1,
                                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("-", color = SovereignGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = DeepForestBg.copy(alpha = 0.8f),
                                        border = BorderStroke(1.dp, ForestBorder),
                                        modifier = Modifier
                                            .height(28.dp)
                                            .widthIn(min = 32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 5.dp)) {
                                            Text(
                                                text = "${selectedQty}x",
                                                color = ParchmentText,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            val limit = maxCraftable.coerceAtLeast(1)
                                            selectedQtyMap[recipe.id] = (selectedQty + 1).coerceAtMost(limit)
                                        },
                                        enabled = selectedQty < maxCraftable,
                                        border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Text("+", color = SovereignGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    }

                                    if (maxCraftable > 1) {
                                        OutlinedButton(
                                            onClick = { selectedQtyMap[recipe.id] = maxCraftable },
                                            border = BorderStroke(1.dp, MeadowEmerald.copy(alpha = 0.7f)),
                                            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Max", color = MeadowEmerald, fontWeight = FontWeight.Bold, fontSize = 9.5.sp)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            onProcess(recipe.id, selectedQty)
                                            selectedQtyMap[recipe.id] = 1
                                        },
                                        enabled = canCraftSelected,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MeadowEmerald,
                                            contentColor = DeepForestBg,
                                            disabledContainerColor = ForestBorder.copy(alpha = 0.5f),
                                            disabledContentColor = MutedSageText
                                        ),
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(28.dp)
                                    ) {
                                        Text(
                                            text = if (canCraftSelected) {
                                                "Olah (${formatWorkshopDuration(totalDurationSec)})"
                                            } else {
                                                "Kurang"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (rowRecipes.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
