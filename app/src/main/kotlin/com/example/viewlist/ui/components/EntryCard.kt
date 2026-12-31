package com.example.viewlist.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.viewlist.data.model.EntryWithGenres
import com.example.viewlist.ui.theme.AccentEmerald
import com.example.viewlist.ui.theme.AccentIndigo
import com.example.viewlist.ui.theme.AccentPrimary
import com.example.viewlist.ui.theme.Background
import com.example.viewlist.ui.theme.Gold
import com.example.viewlist.ui.theme.BorderColor
import com.example.viewlist.ui.theme.CardBg
import com.example.viewlist.ui.theme.CardElevated
import com.example.viewlist.ui.theme.StarAmber
import com.example.viewlist.ui.theme.TextMuted
import com.example.viewlist.ui.theme.TextPrimary
import com.example.viewlist.ui.theme.TextSecondary
import com.example.viewlist.ui.theme.categoryColor
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun EntryCard(
    item: EntryWithGenres,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val entry        = item.entry
    val isPlanned    = entry.status == "planned"
    val statusColor  = if (!isPlanned) AccentEmerald else AccentIndigo
    val figuresReady by CardFigures.ready.collectAsStateWithLifecycle()
    var expanded     by remember { mutableStateOf(false) }

    // Whether the card has content that benefits from expansion
    val hasOverflow = entry.title.length > 40 ||
                      item.genres.size > 3    ||
                      entry.impression.isNotBlank()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border    = BorderStroke(1.dp, BorderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // Every card is at least one 2:3 poster tall (90 × 135 dp), so short entries
                // line up; only cards with more text (long title, notes) grow beyond it.
                .heightIn(min = 135.dp)
                .height(IntrinsicSize.Min)
                .drawWithCache {
                    val baseP = if (isPlanned) CardFigures.clow else CardFigures.sakura
                    val vbW   = if (isPlanned) CLOW_VB_W else SAKURA_VB_W
                    val vbH   = if (isPlanned) CLOW_VB_H else SAKURA_VB_H
                    val figurePath = if (figuresReady && baseP != null)
                        positionedFigurePath(baseP, size.width, size.height, vbW, vbH)
                    else null
                        val inset = 6.dp.toPx()
                    val contentLeft = (3 + 90).dp.toPx() + inset
                    onDrawBehind {
                        drawCardAccent(figurePath, isPlanned)
                        drawCornerFlourishes(
                            left = contentLeft, top = inset,
                            right = size.width - inset, bottom = size.height - inset,
                            color = Gold.copy(alpha = 0.42f),
                        )
                    }
                },
        ) {
            // Left status stripe
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(statusColor),
            )

            // Poster
            Box(
                modifier = Modifier
                    .width(90.dp)
                    .fillMaxHeight(),
            ) {
                if (entry.imageUrl.isNotBlank()) {
                    val model = if (entry.imageUrl.startsWith("/")) File(entry.imageUrl) else entry.imageUrl
                    AsyncImage(
                        model              = model,
                        contentDescription = null,
                        contentScale       = ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize().blur(18.dp),
                    )
                    // Dims the blurred fill (and stands in for it below Android 12, where blur is a no-op)
                    Box(modifier = Modifier.fillMaxSize().background(Background.copy(alpha = 0.35f)))
                    AsyncImage(
                        model              = model,
                        contentDescription = entry.title,
                        contentScale       = ContentScale.Fit,
                        modifier           = Modifier.fillMaxSize(),
                    )
                } else {
                    val tint = categoryColor(entry.category)
                    Box(
                        modifier         = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(listOf(CardElevated, tint.copy(alpha = 0.16f)))
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        CategoryEmblem(
                            category = entry.category,
                            color    = tint,
                            alpha    = 0.6f,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }

            // Content
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Column(
                modifier            = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
            ) {
                Text(
                    text     = entry.title,
                    style    = MaterialTheme.typography.titleMedium,
                    color    = TextPrimary,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    MiniChip(
                        text      = entry.category,
                        textColor = categoryColor(entry.category),
                        bgColor   = categoryColor(entry.category).copy(alpha = 0.12f),
                        emblem    = entry.category,
                    )
                    MiniChip(
                        text      = if (entry.status == "viewed") "Переглянуто" else "Заплановано",
                        textColor = statusColor,
                        bgColor   = statusColor.copy(alpha = 0.12f),
                    )
                }

                if (item.genres.isNotEmpty()) {
                    val visible  = if (expanded) item.genres else item.genres.take(3)
                    val overflow = item.genres.size - visible.size
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement   = Arrangement.spacedBy(4.dp),
                    ) {
                        visible.forEach { genre ->
                            MiniChip(
                                text      = genre.name,
                                textColor = AccentPrimary,
                                bgColor   = AccentPrimary.copy(alpha = 0.10f),
                            )
                        }
                        if (overflow > 0) {
                            MiniChip(
                                text      = "+$overflow",
                                textColor = TextSecondary,
                                bgColor   = TextSecondary.copy(alpha = 0.12f),
                            )
                        }
                    }
                }

                if (entry.status == "viewed" && entry.rating > 0f) {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        repeat(5) { i ->
                            val fill = (entry.rating - i).coerceIn(0f, 1f)
                            Icon(
                                imageVector = when {
                                    fill >= 0.75f -> Icons.Filled.Star
                                    fill >= 0.25f -> Icons.AutoMirrored.Filled.StarHalf
                                    else          -> Icons.Filled.StarBorder
                                },
                                contentDescription = null,
                                tint     = if (fill > 0f) StarAmber else TextMuted,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text  = "%.1f".format(entry.rating),
                            style = MaterialTheme.typography.labelSmall,
                            color = StarAmber,
                        )
                    }
                }

                if (entry.status == "viewed" && entry.watchedAt > 0L) {
                    val dateStr = remember(entry.watchedAt) {
                        SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(entry.watchedAt))
                    }
                    Text(
                        text  = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }

                if (entry.impression.isNotBlank()) {
                    Text(
                        text     = entry.impression,
                        style    = MaterialTheme.typography.bodySmall,
                        color    = TextSecondary,
                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                        overflow = TextOverflow.Ellipsis,
                        // leave room for the ▾ toggle in the corner
                        modifier = Modifier.padding(end = 26.dp),
                    )
                }
            }

            // Expand / collapse toggle — overlaid in the bottom-right corner so it doesn't add
            // a row of height; only shown when there's something to reveal
            if (hasOverflow) {
                Icon(
                    imageVector        = if (expanded) Icons.Filled.ExpandLess
                                         else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Згорнути" else "Розгорнути",
                    tint               = TextSecondary,
                    modifier           = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 8.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication        = null,
                            onClick           = { expanded = !expanded },
                        )
                        .padding(6.dp)
                        .size(18.dp),
                )
            }
            } // Box
        }
    }
}

@Composable
private fun MiniChip(text: String, textColor: Color, bgColor: Color, emblem: String? = null) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (emblem != null) {
            CategoryEmblem(category = emblem, color = textColor, modifier = Modifier.size(9.dp))
        }
        Text(
            text  = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
        )
    }
}
