package com.yanlab.app.presentation.study.paper

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.common.wallpaper.WallpaperBackground
import com.yanlab.app.presentation.common.wallpaper.WallpaperViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaperScreen(
    viewModel: PaperViewModel = hiltViewModel(),
    wallpaperViewModel: WallpaperViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val wallpaperResId by wallpaperViewModel.wallpaperResId.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val catalogDisciplines = remember(uiState.selectedCatalog) {
        JournalCatalogData.disciplinesFor(uiState.selectedCatalog)
    }
    val filteredDisciplines = remember(uiState.selectedCatalog, uiState.searchQuery) {
        filterDisciplines(catalogDisciplines, uiState.searchQuery)
    }

    val selectedDiscipline = filteredDisciplines.firstOrNull { it.id == uiState.activeDisciplineId }

    LaunchedEffect(filteredDisciplines, uiState.activeDisciplineId) {
        if (uiState.activeDisciplineId != null && selectedDiscipline == null) {
            viewModel.clearSelection()
        }
    }

    WallpaperBackground(wallpaperResId = wallpaperResId, overlayAlpha = 0.45f) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("论文我超爱") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                state = lazyListState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    PaperHeaderSection(
                        uiState = uiState,
                        totalCount = filteredDisciplines.sumOf { it.totalCount },
                        disciplines = filteredDisciplines,
                        onCatalogSelected = viewModel::onCatalogSelected,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onDisciplineClick = { id -> viewModel.onDisciplineSelected(id) }
                    )
                }

                when {
                    filteredDisciplines.isEmpty() -> {
                    item {
                        EmptyResult(uiState.searchQuery)
                    }
                }
                    selectedDiscipline == null -> {
                        item {
                            SelectDisciplinePlaceholder()
                        }
                    }
                    else -> {
                        item {
                            DisciplineHeader(
                                discipline = selectedDiscipline,
                                isActive = true
                            )
                        }
                        items(
                            items = selectedDiscipline.levels,
                            key = { selectedDiscipline.id + it.tier.name }
                        ) { level ->
                            JournalLevelCard(
                                disciplineName = selectedDiscipline.shortLabel,
                                level = level,
                                onCopy = { url ->
                                    clipboardManager.setText(AnnotatedString(url))
                                    scope.launch { snackbarHostState.showSnackbar("链接已复制") }
                                },
                                onOpen = { url -> openBrowser(context, url, snackbarHostState, scope) }
                            )
                        }
                        item {
                            PaperTipCard()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaperHeaderSection(
    uiState: PaperUiState,
    totalCount: Int,
    disciplines: List<JournalDiscipline>,
    onCatalogSelected: (JournalCatalogType) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDisciplineClick: (String?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "CCF 精选期刊", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                val subtitle = if (uiState.selectedCatalog == JournalCatalogType.INTERNATIONAL) {
                    "覆盖 ${disciplines.size} 个学科，共 $totalCount 本国际 A/B 类期刊"
                } else {
                    "收录 ${disciplines.size} 个中文推荐刊，助力国内投稿"
                }
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CatalogToggleChip(
                label = "国际期刊",
                selected = uiState.selectedCatalog == JournalCatalogType.INTERNATIONAL,
                onClick = { onCatalogSelected(JournalCatalogType.INTERNATIONAL) }
            )
            CatalogToggleChip(
                label = "中文期刊",
                selected = uiState.selectedCatalog == JournalCatalogType.CHINESE,
                onClick = { onCatalogSelected(JournalCatalogType.CHINESE) }
            )
        }

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("搜索期刊简称、全称或出版社") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "清除搜索")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )

        if (disciplines.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(disciplines, key = { it.id }) { discipline ->
                    FilterChip(
                        selected = uiState.activeDisciplineId == discipline.id,
                        onClick = {
                            if (uiState.activeDisciplineId == discipline.id) {
                                onDisciplineClick(null)
                            } else {
                                onDisciplineClick(discipline.id)
                            }
                        },
                        label = { Text(discipline.shortLabel) }
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun CatalogToggleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun DisciplineHeader(discipline: JournalDiscipline, isActive: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (isActive) 0.85f else 0.65f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = discipline.emoji, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = discipline.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                val aCount = discipline.levels.firstOrNull { it.tier == JournalTier.A }?.entries?.size ?: 0
                val bCount = discipline.levels.firstOrNull { it.tier == JournalTier.B }?.entries?.size ?: 0
                val extra = discipline.levels.firstOrNull { it.tier == JournalTier.RECOMMENDED }?.entries?.size ?: 0
                val summary = buildString {
                    if (aCount > 0) append("A类 $aCount ")
                    if (bCount > 0) append("· B类 $bCount ")
                    if (extra > 0) append("· 推荐 $extra")
                }.trim().trimStart('·')
                if (summary.isNotBlank()) {
                    Text(text = summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun JournalLevelCard(
    disciplineName: String,
    level: JournalLevel,
    onCopy: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = when (level.tier) {
                        JournalTier.A -> MaterialTheme.colorScheme.primaryContainer
                        JournalTier.B -> MaterialTheme.colorScheme.secondaryContainer
                        JournalTier.RECOMMENDED -> MaterialTheme.colorScheme.tertiaryContainer
                    }
                ) {
                    Text(
                        text = level.title,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        color = when (level.tier) {
                            JournalTier.A -> MaterialTheme.colorScheme.onPrimaryContainer
                            JournalTier.B -> MaterialTheme.colorScheme.onSecondaryContainer
                            JournalTier.RECOMMENDED -> MaterialTheme.colorScheme.onTertiaryContainer
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "${level.entries.size} 本", style = MaterialTheme.typography.bodyMedium)
            }

            level.entries.forEach { entry ->
                JournalEntryCard(disciplineName = disciplineName, level = level.tier, entry = entry, onCopy = onCopy, onOpen = onOpen)
            }
        }
    }
}

@Composable
private fun JournalEntryCard(
    disciplineName: String,
    level: JournalTier,
    entry: JournalEntry,
    onCopy: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.95f)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.shortName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${disciplineName} · ${level.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = entry.fullName, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(text = entry.publisher, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onCopy(entry.url) }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "复制链接", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("复制链接")
                }
                TextButton(onClick = { onOpen(entry.url) }) {
                    Icon(Icons.Default.OpenInNew, contentDescription = "浏览器打开", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("浏览器打开")
                }
            }
        }
    }
}

@Composable
private fun PaperTipCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "💡", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "为了获得更佳体验，请复制链接并在浏览器中打开。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun SelectDisciplinePlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🗂️", style = MaterialTheme.typography.displaySmall)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "请选择上方目录以查看期刊详情",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyResult(keyword: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "😿", style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "没有找到 \"$keyword\" 相关期刊", style = MaterialTheme.typography.bodyLarge)
        Text(text = "换个关键词试试吧~", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun filterDisciplines(
    disciplines: List<JournalDiscipline>,
    query: String
): List<JournalDiscipline> {
    if (query.isBlank()) return disciplines
    val keyword = query.trim().lowercase()
    return disciplines.mapNotNull { discipline ->
        val filteredLevels = discipline.levels.mapNotNull { level ->
            val entries = level.entries.filter { entry ->
                listOf(entry.shortName, entry.fullName, entry.publisher).any { field ->
                    field.lowercase().contains(keyword)
                }
            }
            if (entries.isEmpty()) null else level.copy(entries = entries)
        }
        if (filteredLevels.isEmpty()) null else discipline.copy(levels = filteredLevels)
    }
}

private fun openBrowser(
    context: Context,
    url: String,
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }.onFailure {
        scope.launch { snackbarHostState.showSnackbar("无法打开链接，请检查浏览器设置") }
    }
}
