package com.example.viewlist.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Movie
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                            .background(Brush.linearGradient(listOf(AccentIndigo, AccentPrimary))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Movie,
                            contentDescription = null,
                            tint     = Color.White.copy(alpha = 0.35f),
                            modifier = Modifier.size(80.dp),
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
                    DetailChip(label = entry.category, color = AccentPrimary)
                    val (statusLabel, statusColor) = if (entry.status == "viewed")
                        "Переглянуто" to AccentEmerald
                    else
                        "Заплановано" to AccentIndigo
                    DetailChip(label = statusLabel, color = statusColor)
                }

                // Rating (viewed only, rating > 0)
                if (entry.status == "viewed" && entry.rating > 0f) {
                    Spacer(modifier = Modifier.height(20.dp))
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
                            .padding(16.dp),
                    ) {
                        Text(
                            text  = entry.impression,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun DetailChip(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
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
    Text(
        text       = text.uppercase(),
        style      = MaterialTheme.typography.labelSmall,
        color      = TextMuted,
        fontWeight = FontWeight.SemiBold,
    )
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
                rating >= i - 0.75f -> Icons.Filled.StarHalf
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
