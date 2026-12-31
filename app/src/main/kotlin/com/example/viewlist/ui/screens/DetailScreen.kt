package com.example.viewlist.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.geometry.Offset
import com.example.viewlist.ui.components.CategoryEmblem
import com.example.viewlist.ui.components.MagicCircle
import com.example.viewlist.ui.components.OrnamentDivider
import com.example.viewlist.ui.components.drawAirEmblem
import com.example.viewlist.ui.components.drawSparkle
import com.example.viewlist.ui.components.drawWindSwirl
import com.example.viewlist.ui.theme.AirCyan
import com.example.viewlist.ui.theme.Gold
import com.example.viewlist.ui.theme.MoonCream
import com.example.viewlist.ui.theme.Saffron
import com.example.viewlist.ui.theme.categoryColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.viewlist.data.model.EntryWithGenres
import com.example.viewlist.ui.theme.AccentEmerald
import com.example.viewlist.ui.theme.PhilosopherFamily
import com.example.viewlist.ui.theme.AccentIndigo
import com.example.viewlist.ui.theme.AccentPrimary
import com.example.viewlist.ui.theme.Background
import com.example.viewlist.ui.theme.CardBg
import com.example.viewlist.ui.theme.StarAmber
import com.example.viewlist.ui.theme.Surface
import com.example.viewlist.ui.theme.TextMuted
import com.example.viewlist.ui.theme.TextPrimary
import com.example.viewlist.ui.theme.TextSecondary
import com.example.viewlist.viewmodel.MainViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    entryId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    vm: MainViewModel = viewModel(),
) {
    var item by remember { mutableStateOf<EntryWithGenres?>(null) }

    LaunchedEffect(entryId) {
        item = vm.findWithGenresById(entryId)
        // Deleted from the edit screen → nothing to show here, go back to the list
        if (item == null) onBack()
    }

    val entry  = item?.entry  ?: return
    val genres = item?.genres ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text     = entry.title,
                        style    = MaterialTheme.typography.titleLarge,
                        color    = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = TextSecondary,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "Редагувати",
                            tint = AccentPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
            )
        },
        containerColor = Background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
        // Aang's air emblem and gusts, very faint, behind the content
        Canvas(modifier = Modifier.fillMaxSize()) {
            val d = density
            drawAirEmblem(Offset(size.width * 0.86f, size.height * 0.80f), 120f * d, AirCyan, alpha = 0.06f, rotation = 20f)
            drawWindSwirl(Offset(size.width * 0.18f, size.height * 0.93f), 14f * d, 70f * d, Saffron, 0.10f, 2f * d)
            drawWindSwirl(Offset(size.width * 0.62f, size.height * 0.62f), 9f * d, 50f * d, AirCyan, 0.08f, 1.6f * d)
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // ── Hero image ───────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
            ) {
                if (entry.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model              = if (entry.imageUrl.startsWith("/")) File(entry.imageUrl) else entry.imageUrl,
                        contentDescription = null,
                        contentScale       = ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier         = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(Color(0xFF2D1B4A), categoryColor(entry.category).copy(alpha = 0.45f)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        MagicCircle(modifier = Modifier.size(150.dp))
                        CategoryEmblem(
                            category = entry.category,
                            color    = MoonCream,
                            alpha    = 0.55f,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
                // Bottom fade into background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .align(Alignment.BottomStart)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Background))
                        ),
                )
            }

            // ── Content ──────────────────────────────────────────────────────────
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                // Title
                Text(
                    text       = entry.title,
                    style      = MaterialTheme.typography.headlineMedium,
                    color      = TextPrimary,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Category + status chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailChip(label = entry.category, color = categoryColor(entry.category), emblem = entry.category)
                    val (statusLabel, statusColor) = if (entry.status == "viewed")
                        "Переглянуто" to AccentEmerald
                    else
                        "Заплановано" to AccentIndigo
                    DetailChip(label = statusLabel, color = statusColor)
                }

                Spacer(modifier = Modifier.height(14.dp))
                OrnamentDivider(alpha = 0.35f)

                // Rating (viewed only, rating > 0)
                if (entry.status == "viewed" && entry.rating > 0f) {
                    Spacer(modifier = Modifier.height(10.dp))
                    StarRow(rating = entry.rating)
                }

                // Watch date
                if (entry.status == "viewed" && entry.watchedAt > 0L) {
                    Spacer(modifier = Modifier.height(14.dp))
                    val dateStr = remember(entry.watchedAt) {
                        SimpleDateFormat("dd MMMM yyyy", Locale("uk")).format(Date(entry.watchedAt))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Filled.CalendarToday,
                            contentDescription = null,
                            tint     = TextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text  = dateStr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }

                // Genres
                if (genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    DetailSectionLabel("Жанри")
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp),
                    ) {
                        genres.forEach { genre ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AccentPrimary.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text  = genre.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AccentPrimary,
                                )
                            }
                        }
                    }
                }

                // Impression / notes
                if (entry.impression.isNotBlank()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    DetailSectionLabel(
                        if (entry.status == "viewed") "Враження" else "Нотатки"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardBg)
                            .border(1.dp, Gold.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
                    ) {
                        // Decorative opening quote
                        Text(
                            text     = "“",
                            style    = MaterialTheme.typography.displaySmall,
                            color    = Gold.copy(alpha = 0.35f),
                            modifier = Modifier.align(Alignment.TopStart).offset(x = (-4).dp, y = (-10).dp),
                        )
                        Text(
                            text     = entry.impression,
                            style    = MaterialTheme.typography.bodyMedium,
                            color    = TextPrimary.copy(alpha = 0.85f),
                            modifier = Modifier.padding(start = 18.dp, top = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        } // Box
    }
}

@Composable
private fun DetailChip(label: String, color: Color, emblem: String? = null) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.30f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (emblem != null) {
            CategoryEmblem(category = emblem, color = color, modifier = Modifier.size(11.dp))
        }
        Text(
            text       = label,
            style      = MaterialTheme.typography.labelSmall,
            color      = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun DetailSectionLabel(text: String) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawSparkle(center, size.minDimension / 2f, Gold, 0.85f)
        }
        Text(
            text       = text.uppercase(),
            style      = MaterialTheme.typography.labelSmall,
            color      = Gold.copy(alpha = 0.8f),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun StarRow(rating: Float) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (i in 1..5) {
            val icon = when {
                rating >= i - 0.25f -> Icons.Filled.Star
                rating >= i - 0.75f -> Icons.AutoMirrored.Filled.StarHalf
                else                -> Icons.Filled.StarBorder
            }
            Icon(
                imageVector        = icon,
                contentDescription = null,
                tint               = StarAmber,
                modifier           = Modifier.size(28.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text       = "%.1f / 5.0".format(rating),
            style      = MaterialTheme.typography.titleMedium,
            color      = StarAmber,
            fontWeight = FontWeight.Bold,
        )
    }
}
