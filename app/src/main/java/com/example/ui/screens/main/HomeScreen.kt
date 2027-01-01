package com.example.ui.screens.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.tr
import com.example.core.model.ToolCategory
import com.example.core.model.ToolDefinition
import com.example.core.model.ToolRegistry
import com.example.data.local.RecentToolEntity
import com.example.ui.components.CategoryOverviewCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ToolCard
import com.example.ui.theme.ToolverseThemeExtras

@Composable
fun HomeScreen(
    favoriteIds: Set<String>,
    recentEntities: List<RecentToolEntity>,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (ToolDefinition) -> Unit,
    onOpenCategory: (ToolCategory) -> Unit,
    onOpenExplore: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val extras = ToolverseThemeExtras.colors
    val primary = MaterialTheme.colorScheme.primary
    var searchQuery by remember { mutableStateOf("") }

    val suggestions by remember(searchQuery, lang) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) emptyList()
            else ToolRegistry.allTools.filter {
                it.nameEn.lowercase().contains(q) ||
                    it.nameEs.lowercase().contains(q) ||
                    it.shortDescEn.lowercase().contains(q) ||
                    it.shortDescEs.lowercase().contains(q) ||
                    it.category.titleEn.lowercase().contains(q) ||
                    it.category.titleEs.lowercase().contains(q)
            }.take(6)
        }
    }

    val favoriteTools = remember(favoriteIds) {
        ToolRegistry.allTools.filter { it.id in favoriteIds }.take(6)
    }
    val recentTools = remember(recentEntities) {
        recentEntities.mapNotNull { ToolRegistry.findById(it.toolId) }.take(6)
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_banner)
    } else null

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
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // Hero Welcome Banner + Integrated Big Search Bar
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(extras.bgSecondary),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_banner,
                            contentDescription = tr("TOOLVERSE atmospheric banner", "Banner visual de TOOLVERSE"),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xE80B100E),
                                            Color(0xB80B100E),
                                            Color(0x330B100E),
                                        )
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Surface(
                                color = Color(0x339AF0C5),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color(0x669AF0C5)),
                            ) {
                                Text(
                                    text = "${ToolRegistry.allTools.size} ${tr("TOOLS · 5 WORLDS", "HERRAMIENTAS · 5 MUNDOS")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF9AF0C5),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = tr("Welcome to your universe.", "Bienvenido a tu universo."),
                                style = MaterialTheme.typography.displayMedium,
                                color = Color(0xFFF5F7F5),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = tr(
                                    "Discover powerful tools for everything you do online.",
                                    "Descubre herramientas potentes para todo lo que haces en Internet.",
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFD0DDD6),
                                maxLines = 2,
                            )
                        }
                    }

                    // Prominent Main Search Bar with Typeahead Suggestions
                    Column {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input"),
                            placeholder = {
                                Text(
                                    tr(
                                        "Search tools by name, category, or task…",
                                        "Buscar por nombre, categoría o tarea…",
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = primary,
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = tr("Clear search", "Limpiar búsqueda"),
                                        )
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

                        AnimatedVisibility(visible = searchQuery.isNotBlank()) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                color = extras.cardElevated,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, extras.borderStrong),
                            ) {
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    if (suggestions.isEmpty()) {
                                        Text(
                                            text = tr(
                                                "No matching tools. Try 'QR', 'JSON', 'image', or 'title'.",
                                                "Sin resultados. Prueba 'QR', 'JSON', 'imagen' o 'título'.",
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(16.dp),
                                        )
                                    } else {
                                        suggestions.forEach { tool ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        searchQuery = ""
                                                        onOpenTool(tool.id)
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Icon(
                                                    imageVector = tool.icon,
                                                    contentDescription = null,
                                                    tint = primary,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = tool.name(lang),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    Text(
                                                        text = tool.category.title(lang),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    val q = searchQuery
                                                    searchQuery = ""
                                                    onOpenExplore(q)
                                                }
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = tr("View all results in Catalog", "Ver todos en el Catálogo"),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = primary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Categories Grid (5 Worlds)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = tr("Categories", "Categorías"),
                        actionLabel = tr("Explore all", "Explorar todo"),
                        onAction = { onOpenExplore("") },
                    )
                    val cats = ToolCategory.entries
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        cats.chunked(2).forEach { rowCats ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowCats.forEach { cat ->
                                    CategoryOverviewCard(
                                        category = cat,
                                        count = ToolRegistry.countByCategory(cat),
                                        onClick = { onOpenCategory(cat) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowCats.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Quick Access (Favorites)
            if (favoriteTools.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = tr("Quick Access", "Acceso rápido"))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(favoriteTools, key = { it.id }) { tool ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onOpenTool(tool.id) },
                                    color = extras.card,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, extras.border),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.Bookmark, null, tint = primary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = tool.name(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Trending Tools
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = tr("Trending Tools", "Herramientas populares"),
                        actionLabel = tr("See catalog", "Ver catálogo"),
                        onAction = { onOpenExplore("") },
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ToolRegistry.trendingTools, key = { it.id }) { tool ->
                            ToolCard(
                                tool = tool,
                                isFavorite = tool.id in favoriteIds,
                                onOpen = { onOpenTool(tool.id) },
                                onToggleFavorite = { onToggleFavorite(tool) },
                                compact = true,
                                modifier = Modifier.width(276.dp),
                            )
                        }
                    }
                }
            }

            // Recently Added
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(title = tr("Recently Added", "Incorporadas recientemente"))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(ToolRegistry.recentlyAddedTools, key = { it.id }) { tool ->
                            ToolCard(
                                tool = tool,
                                isFavorite = tool.id in favoriteIds,
                                onOpen = { onOpenTool(tool.id) },
                                onToggleFavorite = { onToggleFavorite(tool) },
                                compact = true,
                                modifier = Modifier.width(276.dp),
                            )
                        }
                    }
                }
            }

            // Recently Used
            if (recentTools.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = tr("Recently Used", "Utilizadas recientemente"))
                        recentTools.forEach { tool ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenTool(tool.id) },
                                color = extras.card,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, extras.border),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(extras.cardElevated),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(tool.icon, null, tint = primary, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tool.name(lang),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = tool.category.title(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
