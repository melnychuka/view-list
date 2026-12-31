@file:Suppress("UNUSED_VALUE")
package com.example.viewlist.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewlist.R
import com.example.viewlist.data.model.EntryWithGenres
import com.example.viewlist.ui.components.CardFigures
import com.example.viewlist.ui.components.CategoryEmblem
import com.example.viewlist.ui.components.EntryCard
import com.example.viewlist.ui.components.MagicCircle
import com.example.viewlist.ui.components.OrnamentDivider
import com.example.viewlist.ui.components.drawCrescent
import com.example.viewlist.ui.components.drawPetal
import com.example.viewlist.ui.components.drawSparkle
import com.example.viewlist.ui.components.drawStar
import com.example.viewlist.ui.components.drawWindSwirl
import com.example.viewlist.ui.theme.AccentEmerald
import com.example.viewlist.ui.theme.AccentIndigo
import com.example.viewlist.ui.theme.AccentPrimary
import com.example.viewlist.ui.theme.AirCyan
import com.example.viewlist.ui.theme.Background
import com.example.viewlist.ui.theme.DeleteRed
import com.example.viewlist.ui.theme.Gold
import com.example.viewlist.ui.theme.MoonCream
import com.example.viewlist.ui.theme.SakuraPetal
import com.example.viewlist.ui.theme.StarAmber
import com.example.viewlist.ui.theme.StarSilver
import com.example.viewlist.ui.theme.Surface
import com.example.viewlist.ui.theme.TextMuted
import com.example.viewlist.ui.theme.TextPrimary
import com.example.viewlist.ui.theme.TextSecondary
import com.example.viewlist.ui.theme.categoryColor
import com.example.viewlist.viewmodel.MainViewModel
import com.example.viewlist.viewmodel.UpdateState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

// Gradient colours used only in the header
private val HeaderTop    = Color(0xFF1C0F32)
private val HeaderBottom = Color(0xFF0B0F24)

private enum class SortOrder(val label: String, val defaultAsc: Boolean) {
    DATE_WATCHED("Дата перегляду", false),
    DATE_ADDED("Дата додавання",   false),
    RATING("Рейтинг",              false),
    TITLE("Назва",                 true),
}

private data class SortState(val order: SortOrder, val ascending: Boolean) {
    fun encode(): String = "${order.name}:${if (ascending) "asc" else "desc"}"
}

private fun sortOptions(tabIndex: Int): List<SortOrder> =
    if (tabIndex == 0) listOf(SortOrder.DATE_WATCHED, SortOrder.DATE_ADDED, SortOrder.RATING, SortOrder.TITLE)
    else listOf(SortOrder.DATE_ADDED, SortOrder.TITLE)

private fun defaultSort(tabIndex: Int): SortState {
    val order = if (tabIndex == 0) SortOrder.DATE_WATCHED else SortOrder.DATE_ADDED
    return SortState(order, order.defaultAsc)
}

/** Decodes "TITLE:asc"; anything unknown or not offered on this tab falls back to the default. */
private fun decodeSort(raw: String?, tabIndex: Int): SortState {
    val parts = raw?.split(':') ?: return defaultSort(tabIndex)
    val order = SortOrder.entries.firstOrNull { it.name == parts.getOrNull(0) }
    if (order == null || order !in sortOptions(tabIndex)) return defaultSort(tabIndex)
    return SortState(order, parts.getOrNull(1) == "asc")
}

/** Case-insensitive, and treats the various apostrophes (ʼ ’ ` ') as the same character. */
private fun normalizeForSearch(text: String): String =
    text.lowercase(Locale.forLanguageTag("uk-UA"))
        .replace('’', '\'').replace('ʼ', '\'').replace('`', '\'').replace('‘', '\'')
        .trim()

private fun EntryWithGenres.matches(query: String): Boolean =
    query.isEmpty() ||
        normalizeForSearch(entry.title).contains(query) ||
        genres.any { normalizeForSearch(it.name).contains(query) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddEntry: (initialStatus: String) -> Unit,
    onViewEntry: (id: Long) -> Unit,
    onEditEntry: (id: Long) -> Unit,
    vm: MainViewModel = viewModel(),
) {
    // rememberSaveable: tab, filters, sort and search survive opening a card and coming back
    var selectedTab  by rememberSaveable { mutableIntStateOf(0) }
    var viewedCat    by rememberSaveable { mutableStateOf<String?>(null) }
    var plannedCat   by rememberSaveable { mutableStateOf<String?>(null) }
    var viewedSort   by rememberSaveable { mutableStateOf(defaultSort(0).encode()) }
    var plannedSort  by rememberSaveable { mutableStateOf(defaultSort(1).encode()) }
    var prefsLoaded  by rememberSaveable { mutableStateOf(false) }
    var searchOpen   by rememberSaveable { mutableStateOf(false) }
    var query        by rememberSaveable { mutableStateOf("") }

    val viewed  by vm.viewed.collectAsStateWithLifecycle()
    val planned by vm.planned.collectAsStateWithLifecycle()

    val context           = LocalContext.current
    val scope             = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var menuExpanded      by remember { mutableStateOf(false) }
    var expandedItemId    by remember { mutableStateOf<Long?>(null) }
    var deleteTarget      by remember { mutableStateOf<EntryWithGenres?>(null) }
    val updateState       by vm.updateState.collectAsStateWithLifecycle()

    val selectedCategory = if (selectedTab == 0) viewedCat else plannedCat
    val sortState        = decodeSort(if (selectedTab == 0) viewedSort else plannedSort, selectedTab)

    LaunchedEffect(Unit) {
        if (!prefsLoaded) {
            val (vc, pc) = vm.loadCategoryFilters()
            val (vs, ps) = vm.loadSortPrefs()
            viewedCat  = vc
            plannedCat = pc
            vs?.let { viewedSort = decodeSort(it, 0).encode() }
            ps?.let { plannedSort = decodeSort(it, 1).encode() }
            prefsLoaded = true
        }
        withContext(Dispatchers.IO) { CardFigures.preload(context) }
    }

    fun setCategory(category: String?) {
        if (selectedTab == 0) viewedCat = category else plannedCat = category
        vm.saveCategoryFilter(selectedTab, category)
    }

    fun setSort(state: SortState) {
        if (selectedTab == 0) viewedSort = state.encode() else plannedSort = state.encode()
        vm.saveSortPref(selectedTab, state.encode())
    }

    fun closeSearch() {
        searchOpen = false
        query = ""
    }

    BackHandler(enabled = searchOpen) { closeSearch() }

    // ── Search → category → sort ─────────────────────────────────────────
    val normalizedQuery = remember(query) { normalizeForSearch(query) }
    val viewedMatches   = remember(viewed, normalizedQuery) { viewed.filter { it.matches(normalizedQuery) } }
    val plannedMatches  = remember(planned, normalizedQuery) { planned.filter { it.matches(normalizedQuery) } }
    val entries         = if (selectedTab == 0) viewedMatches else plannedMatches
    val otherMatches    = if (selectedTab == 0) plannedMatches else viewedMatches

    // Ukrainian alphabetical order (Ґ after Г, Є after Е, І/Ї after И), not raw code points
    val collator = remember { Collator.getInstance(Locale.forLanguageTag("uk-UA")) }
    val filteredEntries = remember(entries, selectedCategory, sortState) {
        val base = if (selectedCategory == null) entries
                   else entries.filter { it.entry.category == selectedCategory }
        val primary: Comparator<EntryWithGenres> = when (sortState.order) {
            SortOrder.DATE_WATCHED -> compareBy { it.entry.watchedAt }
            SortOrder.DATE_ADDED   -> compareBy { it.entry.createdAt }
            SortOrder.RATING       -> compareBy { it.entry.rating }
            SortOrder.TITLE        -> Comparator { a, b -> collator.compare(a.entry.title, b.entry.title) }
        }
        // Ties (same rating, same day…) always show the newest additions first
        base.sortedWith(
            (if (sortState.ascending) primary else primary.reversed())
                .thenByDescending { it.entry.createdAt }
        )
    }

    // New sort / filter / tab / query → start from the top. Returning from a card keeps the
    // saved scroll position, because the key is unchanged then.
    val listState   = rememberLazyListState()
    val listKey     = "$selectedTab|${sortState.encode()}|$selectedCategory|$normalizedQuery"
    var lastListKey by rememberSaveable { mutableStateOf(listKey) }
    LaunchedEffect(listKey) {
        if (listKey != lastListKey) {
            lastListKey = listKey
            listState.scrollToItem(0)
        }
    }

    // Backups: the user picks where to save / what to open; the file is streamed, never held in memory
    var backupBusy by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        backupBusy = "Створюю резервну копію…"
        vm.exportBackup(
            uri     = uri,
            onDone  = { r ->
                backupBusy = null
                scope.launch { snackbarHostState.showSnackbar("Збережено записів: ${r.entries}, зображень: ${r.images}") }
            },
            onError = { msg ->
                backupBusy = null
                scope.launch { snackbarHostState.showSnackbar("Помилка експорту: $msg") }
            },
        )
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        backupBusy = "Відновлюю записи…"
        vm.importBackup(
            uri      = uri,
            onResult = { imp, skip ->
                backupBusy = null
                scope.launch { snackbarHostState.showSnackbar("Імпортовано: $imp, пропущено: $skip") }
            },
            onError  = { msg ->
                backupBusy = null
                scope.launch { snackbarHostState.showSnackbar("Помилка імпорту: $msg") }
            },
        )
    }

    Scaffold(
        snackbarHost        = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick        = { onAddEntry(if (selectedTab == 0) "viewed" else "planned") },
                containerColor = AccentPrimary,
                contentColor   = Background,
                icon           = { Icon(Icons.Filled.Add, contentDescription = null) },
                text           = {
                    Text(
                        if (selectedTab == 0) "Додати перегляд" else "До планів",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        },
        containerColor = Background,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Sailor Moon — lower-left corner decoration
            Image(
                painter            = painterResource(R.drawable.bg_corner_sailormoon),
                contentDescription = null,
                contentScale       = ContentScale.Fit,
                alpha              = 0.13f,
                modifier           = Modifier
                    .height(220.dp)
                    .align(Alignment.BottomStart),
            )
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {

            // ══════════════════════════════════════════════
            //  Magical header
            // ══════════════════════════════════════════════
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(HeaderTop, HeaderBottom))
                    ),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // ── Night sky: stars, Sailor Moon's crescent, sakura petals, Aang's wind ──
                    Canvas(modifier = Modifier.matchParentSize()) { drawHeaderSky() }

                    // ── Title row ────────────────────────────
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 4.dp, top = 20.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Image(
                                    painter      = painterResource(R.drawable.wand),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillWidth,
                                    alignment    = Alignment.CenterStart,
                                    alpha        = 0.28f,
                                    modifier     = Modifier.fillMaxWidth(),
                                )
                                Text(
                                    text  = "Мій списочок",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        shadow = Shadow(
                                            color      = AccentPrimary.copy(alpha = 0.55f),
                                            offset     = Offset.Zero,
                                            blurRadius = 18f,
                                        ),
                                    ),
                                    color = AccentPrimary,
                                    modifier = Modifier.align(Alignment.CenterStart),
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text  = "Твій особистий медіащоденник",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        IconButton(onClick = { if (searchOpen) closeSearch() else searchOpen = true }) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Пошук",
                                tint = if (searchOpen) Gold else StarSilver,
                            )
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "Меню",
                                    tint = StarSilver,
                                )
                            }
                            DropdownMenu(
                                expanded          = menuExpanded,
                                onDismissRequest  = { menuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text    = { Text("Експорт даних") },
                                    onClick = {
                                        menuExpanded = false
                                        val date = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
                                        exportLauncher.launch("my_listochok_backup_$date.zip")
                                    },
                                )
                                DropdownMenuItem(
                                    text    = { Text("Імпорт даних") },
                                    onClick = {
                                        menuExpanded = false
                                        importLauncher.launch(
                                            arrayOf("application/zip", "application/x-zip-compressed", "application/json", "application/octet-stream")
                                        )
                                    },
                                )
                                DropdownMenuItem(
                                    text    = { Text("Перевірити оновлення") },
                                    onClick = {
                                        menuExpanded = false
                                        vm.checkForUpdate()
                                    },
                                )
                            }
                        }
                    }
                }

                // ── Search field ─────────────────────────
                AnimatedVisibility(
                    visible = searchOpen,
                    enter   = expandVertically() + fadeIn(),
                    exit    = shrinkVertically() + fadeOut(),
                ) {
                    SearchField(
                        query         = query,
                        onQueryChange = { query = it },
                        onClose       = { closeSearch() },
                        modifier      = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    )
                }

                OrnamentDivider(alpha = 0.40f)
            }
            // ══════════════════════════════════════════════

            // Tab pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Surface)
                    .padding(4.dp),
            ) {
                TabPill(
                    label       = "Переглянуто",
                    count       = viewedMatches.size,
                    selected    = selectedTab == 0,
                    activeColor = AccentEmerald,
                    modifier    = Modifier.weight(1f),
                    onClick     = { selectedTab = 0 },
                )
                TabPill(
                    label       = "Заплановано",
                    count       = plannedMatches.size,
                    selected    = selectedTab == 1,
                    activeColor = AccentIndigo,
                    modifier    = Modifier.weight(1f),
                    onClick     = { selectedTab = 1 },
                )
            }

            // Category filter chips + sort button in same row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LazyRow(
                    contentPadding        = PaddingValues(start = 16.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier              = Modifier.weight(1f),
                ) {
                    items(CATEGORIES) { cat ->
                        CategoryFilterChip(
                            label    = cat,
                            emblem   = cat,
                            count    = entries.count { it.entry.category == cat },
                            color    = categoryColor(cat),
                            selected = selectedCategory == cat,
                            onClick  = { setCategory(if (selectedCategory == cat) null else cat) },
                        )
                    }
                    item {
                        CategoryFilterChip(
                            label    = "Всі",
                            emblem   = null,
                            count    = entries.size,
                            color    = Gold,
                            selected = selectedCategory == null,
                            onClick  = { setCategory(null) },
                        )
                    }
                }
                SortControl(
                    state    = sortState,
                    tabIndex = selectedTab,
                    onSelect = { setSort(it) },
                    modifier = Modifier.padding(end = 12.dp),
                )
            }

            if (!prefsLoaded) {
                // Saved filter/sort not read yet — draw nothing rather than a list in the wrong order
                Spacer(modifier = Modifier.fillMaxSize())
            } else if (filteredEntries.isEmpty()) {
                val otherTabName = if (selectedTab == 0) "Заплановано" else "Переглянуто"
                EmptyState(
                    headline = when {
                        normalizedQuery.isNotEmpty() -> "Нічого не знайдено за «${query.trim()}»"
                        selectedCategory != null     -> "Немає «$selectedCategory» у списку"
                        selectedTab == 0             -> "Ще немає переглядів"
                        else                         -> "Список планів порожній"
                    },
                    subtitle = when {
                        normalizedQuery.isNotEmpty() && selectedCategory != null && entries.isNotEmpty() ->
                            "Є збіги в інших категоріях — обери «Всі»"
                        normalizedQuery.isNotEmpty() && otherMatches.isNotEmpty() ->
                            "Але є ${otherMatches.size} у вкладці «$otherTabName»"
                        normalizedQuery.isNotEmpty() -> "Шукаю за назвою та жанрами"
                        selectedCategory != null     -> "Спробуй обрати іншу категорію або «Всі»"
                        selectedTab == 0             -> "Натисни кнопку, щоб додати перший перегляд"
                        else                         -> "Натисни кнопку, щоб почати список"
                    },
                    action = when {
                        normalizedQuery.isNotEmpty() && selectedCategory != null && entries.isNotEmpty() ->
                            "Показати всі" to { setCategory(null) }
                        normalizedQuery.isNotEmpty() && otherMatches.isNotEmpty() ->
                            "Перейти" to { selectedTab = 1 - selectedTab }
                        else -> null
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(
                    state           = listState,
                    modifier        = Modifier.fillMaxSize(),
                    contentPadding  = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredEntries, key = { it.entry.id }) { item ->
                        Box {
                            val card: @Composable () -> Unit = {
                                EntryCard(
                                    item        = item,
                                    onClick     = { onViewEntry(item.entry.id) },
                                    onLongClick = { expandedItemId = item.entry.id },
                                    modifier    = Modifier.fillMaxWidth(),
                                )
                            }
                            if (selectedTab == 1) {
                                SwipeToWatched(onSwipe = { vm.moveToWatched(item.entry) }) { card() }
                            } else {
                                card()
                            }
                            DropdownMenu(
                                expanded         = expandedItemId == item.entry.id,
                                onDismissRequest = { expandedItemId = null },
                            ) {
                                DropdownMenuItem(
                                    text        = { Text("Редагувати") },
                                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                                    onClick     = {
                                        expandedItemId = null
                                        onEditEntry(item.entry.id)
                                    },
                                )
                                DropdownMenuItem(
                                    text        = { Text("Видалити", color = DeleteRed) },
                                    leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null, tint = DeleteRed) },
                                    onClick     = {
                                        expandedItemId = null
                                        deleteTarget   = item
                                    },
                                )
                            }
                        }
                    }
                }
            }
            } // Column
        } // Box
    }

    backupBusy?.let { message ->
        AlertDialog(
            onDismissRequest = {},
            containerColor   = Surface,
            confirmButton    = {},
            text = {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = AccentPrimary)
                    Text(message, color = TextPrimary)
                }
            },
        )
    }

    UpdateDialog(
        state     = updateState,
        onDismiss = { vm.resetUpdateState() },
        onInstall = { url -> vm.downloadAndInstall(url) },
    )

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title            = { Text("Ви впевнені?", color = TextPrimary) },
            confirmButton    = {
                TextButton(onClick = {
                    vm.delete(target.entry)
                    deleteTarget = null
                }) {
                    Text("Так", color = DeleteRed)
                }
            },
            dismissButton    = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Скасувати")
                }
            },
        )
    }
}

/** Header decoration. Positions are fractions of the title area, which never changes size. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHeaderSky() {
    val w = size.width
    val h = size.height
    val d = density
    listOf(
        Triple(0.60f, 0.18f, 9f),
        Triple(0.90f, 0.12f, 7f),
        Triple(0.75f, 0.74f, 6f),
        Triple(0.55f, 0.80f, 4f),
        Triple(0.68f, 0.42f, 5f),
        Triple(0.76f, 0.58f, 4f),
        Triple(0.58f, 0.52f, 3f),
        Triple(0.88f, 0.84f, 5f),
    ).forEach { (xr, yr, r) ->
        drawStar(
            center      = Offset(w * xr, h * yr),
            outerRadius = r * d * 0.55f,
            color       = if (r >= 7f) StarAmber else StarSilver,
            alpha       = if (r >= 7f) 0.88f else 0.52f,
        )
    }
    // Sailor Moon's crescent
    drawCrescent(Offset(w * 0.50f, h * 0.22f), 7f * d, MoonCream, alpha = 0.85f)
    // Twinkles
    drawSparkle(Offset(w * 0.40f, h * 0.12f), 4.5f * d, MoonCream, 0.75f)
    drawSparkle(Offset(w * 0.66f, h * 0.90f), 3.5f * d, Gold, 0.65f)
    drawSparkle(Offset(w * 0.97f, h * 0.12f), 3f * d, MoonCream, 0.55f)
    // Sakura petals drifting off the wand
    drawPetal(Offset(w * 0.46f, h * 0.66f), 5f * d, 30f, SakuraPetal, 0.50f)
    drawPetal(Offset(w * 0.30f, h * 0.10f), 4f * d, -40f, SakuraPetal, 0.40f)
    drawPetal(Offset(w * 0.56f, h * 0.30f), 3.5f * d, 70f, SakuraPetal, 0.35f)
    drawPetal(Offset(w * 0.72f, h * 0.92f), 3f * d, 120f, SakuraPetal, 0.30f)
    // Aang's air currents
    drawWindSwirl(Offset(w * 0.82f, h * 0.80f), 5f * d, 24f * d, AirCyan, 0.35f, 1.4f * d)
    drawWindSwirl(Offset(w * 0.22f, h * 0.12f), 4f * d, 18f * d, AirCyan, 0.28f, 1.2f * d)
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager   = LocalFocusManager.current
    LaunchedEffect(Unit) {
        if (query.isEmpty()) runCatching { focusRequester.requestFocus() }
    }
    val shape = RoundedCornerShape(22.dp)
    BasicTextField(
        value           = query,
        onValueChange   = onQueryChange,
        singleLine      = true,
        textStyle       = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
        cursorBrush     = SolidColor(AccentPrimary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        modifier        = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        decorationBox   = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Background.copy(alpha = 0.55f))
                    .border(1.dp, Gold.copy(alpha = 0.35f), shape)
                    .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint     = Gold.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text  = "Назва або жанр…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    }
                    inner()
                }
                IconButton(
                    onClick  = { if (query.isNotEmpty()) onQueryChange("") else onClose() },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = if (query.isNotEmpty()) "Очистити пошук" else "Закрити пошук",
                        tint     = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
    )
}

@Composable
private fun TabPill(
    label: String,
    count: Int,
    selected: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (selected) activeColor.copy(alpha = 0.14f) else Color.Transparent)
            .border(1.dp, if (selected) activeColor.copy(alpha = 0.35f) else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text       = label,
                style      = MaterialTheme.typography.bodyMedium,
                color      = if (selected) activeColor else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
            if (count > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) activeColor.copy(alpha = 0.18f) else Background)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text  = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) activeColor else TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    headline: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: Pair<String, () -> Unit>? = null,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment  = Alignment.CenterHorizontally,
            verticalArrangement  = Arrangement.spacedBy(10.dp),
            modifier             = Modifier.padding(32.dp),
        ) {
            MagicCircle(modifier = Modifier.size(128.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text      = headline,
                style     = MaterialTheme.typography.titleMedium,
                color     = TextPrimary.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
            Text(
                text      = subtitle,
                style     = MaterialTheme.typography.bodySmall,
                color     = TextSecondary,
                textAlign = TextAlign.Center,
            )
            action?.let { (label, onClick) ->
                TextButton(onClick = onClick) {
                    Text(label, color = Gold, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SortControl(
    state: SortState,
    tabIndex: Int,
    onSelect: (SortState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isNonDefault = state != defaultSort(tabIndex)
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        IconButton(
            onClick  = { expanded = true },
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector        = Icons.AutoMirrored.Filled.Sort,
                contentDescription = "Сортування",
                tint               = if (isNonDefault) Gold else TextSecondary,
                modifier           = Modifier.size(18.dp),
            )
        }
        DropdownMenu(
            expanded         = expanded,
            onDismissRequest = { expanded = false },
        ) {
            sortOptions(tabIndex).forEach { order ->
                val isSelected = order == state.order
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically,
                        ) {
                            Text(
                                text       = order.label,
                                color      = if (isSelected) AccentPrimary else TextPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = if (state.ascending) Icons.Filled.ArrowUpward
                                                  else Icons.Filled.ArrowDownward,
                                    contentDescription = if (state.ascending) "За зростанням" else "За спаданням",
                                    tint     = AccentPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelect(
                            if (isSelected) state.copy(ascending = !state.ascending)
                            else SortState(order, order.defaultAsc)
                        )
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    label: String,
    emblem: String?,
    count: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg          = if (selected) color.copy(alpha = 0.14f) else Surface
    val borderColor = if (selected) color.copy(alpha = 0.50f) else Color.Transparent
    val textColor   = if (selected) color else TextSecondary

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CategoryEmblem(
            category = emblem,
            color    = color,
            alpha    = if (selected) 1f else 0.6f,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text       = label,
            style      = MaterialTheme.typography.labelMedium,
            color      = textColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (selected) color.copy(alpha = 0.18f) else Background)
                .padding(horizontal = 5.dp, vertical = 1.dp),
        ) {
            Text(
                text  = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) color else TextSecondary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToWatched(
    onSwipe: () -> Unit,
    content: @Composable () -> Unit,
) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) { onSwipe(); true } else false
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.4f },
    )
    SwipeToDismissBox(
        state                    = state,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent        = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(AccentEmerald),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Column(
                    horizontalAlignment  = Alignment.CenterHorizontally,
                    modifier             = Modifier.padding(end = 24.dp),
                    verticalArrangement  = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint     = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text  = "Переглянуто",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        },
        content = { content() },
    )
}

@Composable
private fun UpdateDialog(
    state: UpdateState,
    onDismiss: () -> Unit,
    onInstall: (apkUrl: String) -> Unit,
) {
    if (state is UpdateState.Idle) return

    val dismissable = state is UpdateState.Available ||
                      state is UpdateState.UpToDate  ||
                      state is UpdateState.Error

    AlertDialog(
        containerColor   = Surface,
        onDismissRequest = { if (dismissable) onDismiss() },
        title = {
            Text(
                text = when (state) {
                    is UpdateState.Checking    -> "Перевірка оновлень"
                    is UpdateState.Available   -> "Доступне оновлення"
                    is UpdateState.Downloading -> "Завантаження"
                    is UpdateState.UpToDate    -> "Версія актуальна"
                    is UpdateState.Error       -> "Помилка"
                    else                       -> ""
                },
                color      = TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        },
        text = {
            when (state) {
                is UpdateState.Checking -> {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier    = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color       = AccentPrimary,
                        )
                        Text("Зачекайте...", color = TextSecondary)
                    }
                }
                is UpdateState.Available -> {
                    Text("Нова версія: v${state.version}", color = TextSecondary)
                }
                is UpdateState.Downloading -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color    = AccentPrimary,
                        )
                        Text(
                            text  = "${(state.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                }
                is UpdateState.UpToDate -> {
                    Text("У вас встановлена остання версія", color = TextSecondary)
                }
                is UpdateState.Error -> {
                    Text(state.message, color = TextSecondary)
                }
                else -> {}
            }
        },
        confirmButton = {
            when (state) {
                is UpdateState.Available -> TextButton(
                    onClick = { onInstall(state.apkUrl) }
                ) {
                    Text("Встановити", color = AccentPrimary, fontWeight = FontWeight.SemiBold)
                }
                is UpdateState.UpToDate, is UpdateState.Error -> TextButton(
                    onClick = onDismiss
                ) {
                    Text("OK", color = AccentPrimary)
                }
                else -> {}
            }
        },
        dismissButton = {
            if (state is UpdateState.Available) {
                TextButton(onClick = onDismiss) {
                    Text("Пізніше", color = TextSecondary)
                }
            }
        },
    )
}
