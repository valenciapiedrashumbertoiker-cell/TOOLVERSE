package com.example.ui.screens.main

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.tr
import com.example.core.model.CatalogSortMode
import com.example.core.model.ToolBadge
import com.example.core.model.ToolCategory
import com.example.core.model.ToolDefinition
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ToolCard
import com.example.ui.theme.ToolverseThemeExtras

@Composable
fun ExploreToolsScreen(
    tools: List<ToolDefinition>,
    searchQuery: String,
    selectedCategory: ToolCategory?,
    selectedBadge: ToolBadge?,
    sortMode: CatalogSortMode,
    favoriteIds: Set<String>,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (ToolCategory?) -> Unit,
    onBadgeChange: (ToolBadge?) -> Unit,
    onSortChange: (CatalogSortMode) -> Unit,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (ToolDefinition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val extras = ToolverseThemeExtras.colors
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Explore Tools", "Explorar Herramientas"),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${tools.size} ${tr("tools shown", "herramientas mostradas")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("explore_search_input"),
                        placeholder = {
                            Text(tr("Filter catalog…", "Filtrar catálogo…"))
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, null, tint = primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, tr("Clear", "Limpiar"))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extras.card,
                            unfocusedContainerColor = extras.card,
                            focusedBorderColor = primary,
                            unfocusedBorderColor = extras.border,
                        ),
                    )

                    // Category chips
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null,
                                onClick = { onCategoryChange(null) },
                                label = { Text(tr("All", "Todas")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = extras.mintSoft,
                                    selectedLabelColor = primary,
                                ),
                            )
                        }
                        items(ToolCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { onCategoryChange(if (selectedCategory == cat) null else cat) },
                                label = { Text(cat.title(lang)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = extras.mintSoft,
                                    selectedLabelColor = primary,
                                ),
                            )
                        }
                    }

                    // Status badges + sort row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            items(listOf(ToolBadge.FREE, ToolBadge.POPULAR, ToolBadge.NEW, ToolBadge.DEMO, ToolBadge.SETUP)) { badge ->
                                FilterChip(
                                    selected = selectedBadge == badge,
                                    onClick = { onBadgeChange(if (selectedBadge == badge) null else badge) },
                                    label = { Text(badge.label(lang), style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = extras.mintSoft,
                                        selectedLabelColor = primary,
                                    ),
                                )
                            }
                        }
                    }

                    // Sort modes
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CatalogSortMode.entries) { mode ->
                            FilterChip(
                                selected = sortMode == mode,
                                onClick = { onSortChange(mode) },
                                label = { Text("${tr("Sort:", "Orden:")} ${mode.label(lang)}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = extras.cardElevated,
                                    selectedLabelColor = primary,
                                ),
                            )
                        }
                    }
                }
            }

            if (tools.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.SearchOff,
                        title = tr("No tools match", "Sin coincidencias"),
                        message = tr(
                            "Try clearing filters or searching a broader keyword.",
                            "Prueba limpiando filtros o usando una palabra más general.",
                        ),
                        actionLabel = tr("Reset filters", "Restablecer filtros"),
                        onAction = {
                            onSearchChange("")
                            onCategoryChange(null)
                            onBadgeChange(null)
                        },
                    )
                }
            } else {
                items(tools, key = { it.id }) { tool ->
                    ToolCard(
                        tool = tool,
                        isFavorite = tool.id in favoriteIds,
                        onOpen = { onOpenTool(tool.id) },
                        onToggleFavorite = { onToggleFavorite(tool) },
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
