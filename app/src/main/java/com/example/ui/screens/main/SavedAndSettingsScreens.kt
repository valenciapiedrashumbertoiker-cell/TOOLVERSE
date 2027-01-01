package com.example.ui.screens.main

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.tr
import com.example.core.model.ToolCategory
import com.example.core.model.ToolDefinition
import com.example.core.model.ToolRegistry
import com.example.data.local.RecentToolEntity
import com.example.data.local.UserPreferences
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolCard
import com.example.ui.components.ToolSectionCard
import com.example.ui.components.ToolverseLogo
import com.example.ui.theme.ToolverseThemeExtras

@Composable
fun CategoryScreen(
    category: ToolCategory,
    favoriteIds: Set<String>,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (ToolDefinition) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val extras = ToolverseThemeExtras.colors
    val primary = MaterialTheme.colorScheme.primary
    val tools = remember(category) { ToolRegistry.byCategory(category) }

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
                ToolSectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extras.mintSoft)
                                .border(1.dp, primary.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(category.icon, null, tint = primary, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.title(lang),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${tools.size} ${tr("tools available", "herramientas disponibles")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = primary,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = category.description(lang),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (category == ToolCategory.AI) {
                item {
                    HonestStatusBanner(
                        tone = NoticeTone.SETUP,
                        title = tr("AI API Configuration Required", "Configuración de API IA requerida"),
                        body = tr(
                            "These 5 prompt workspaces are ready for Gemini API integration via a secure backend. No fake AI outputs are generated.",
                            "Estos 5 espacios están listos para conectar Gemini API desde un backend seguro. No se simulan respuestas falsas.",
                        ),
                    )
                }
            }

            items(tools, key = { it.id }) { tool ->
                ToolCard(
                    tool = tool,
                    isFavorite = tool.id in favoriteIds,
                    onOpen = { onOpenTool(tool.id) },
                    onToggleFavorite = { onToggleFavorite(tool) },
                )
            }
        }
    }
}

@Composable
fun FavoritesScreen(
    favoriteIds: Set<String>,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (ToolDefinition) -> Unit,
    onGoExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val favorites = remember(favoriteIds) {
        ToolRegistry.allTools.filter { it.id in favoriteIds }
    }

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
                Text(
                    text = tr("Favorites", "Favoritos"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr(
                        "Saved locally for quick access across sessions.",
                        "Guardados en este dispositivo para acceso rápido.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (favorites.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = tr("No favorites yet", "Aún no tienes favoritos"),
                        message = tr(
                            "Tap the bookmark icon on any tool to keep it right here.",
                            "Pulsa el icono de marcador en cualquier herramienta para guardarla aquí.",
                        ),
                        actionLabel = tr("Explore Tools", "Explorar Herramientas"),
                        onAction = onGoExplore,
                    )
                }
            } else {
                items(favorites, key = { it.id }) { tool ->
                    ToolCard(
                        tool = tool,
                        isFavorite = true,
                        onOpen = { onOpenTool(tool.id) },
                        onToggleFavorite = { onToggleFavorite(tool) },
                    )
                }
            }
        }
    }
}

@Composable
fun RecentlyUsedScreen(
    recentEntities: List<RecentToolEntity>,
    favoriteIds: Set<String>,
    onOpenTool: (String) -> Unit,
    onToggleFavorite: (ToolDefinition) -> Unit,
    onClearHistory: () -> Unit,
    onGoExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmClear by remember { mutableStateOf(false) }
    val itemsResolved = remember(recentEntities) {
        recentEntities.mapNotNull { rec ->
            ToolRegistry.findById(rec.toolId)?.let { tool -> tool to rec.useCount }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(tr("Clear recent history?", "¿Borrar historial reciente?")) },
            text = {
                Text(
                    tr(
                        "This removes your locally saved list of recently opened tools.",
                        "Se eliminará la lista local de herramientas abiertas recientemente.",
                    )
                )
            },
            confirmButton = {
                Button(onClick = {
                    confirmClear = false
                    onClearHistory()
                }) {
                    Text(tr("Clear", "Borrar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text(tr("Cancel", "Cancelar"))
                }
            },
        )
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Recently Used", "Utilizadas recientemente"),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = tr(
                                "Your latest tool sessions on this device.",
                                "Tus últimas sesiones en este dispositivo.",
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (itemsResolved.isNotEmpty()) {
                        OutlinedButton(onClick = { confirmClear = true }) {
                            Icon(Icons.Rounded.DeleteOutline, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Clear", "Borrar"))
                        }
                    }
                }
            }
            if (itemsResolved.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.History,
                        title = tr("No history yet", "Sin historial todavía"),
                        message = tr(
                            "Open any tool from the catalog and it will appear here automatically.",
                            "Abre cualquier herramienta y aparecerá aquí automáticamente.",
                        ),
                        actionLabel = tr("Browse Catalog", "Ver Catálogo"),
                        onAction = onGoExplore,
                    )
                }
            } else {
                items(itemsResolved, key = { it.first.id }) { (tool, count) ->
                    Column {
                        ToolCard(
                            tool = tool,
                            isFavorite = tool.id in favoriteIds,
                            onOpen = { onOpenTool(tool.id) },
                            onToggleFavorite = { onToggleFavorite(tool) },
                        )
                        Text(
                            text = "${tr("Opened", "Abierta")} $count ${if (count == 1) tr("time", "vez") else tr("times", "veces")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    favoriteCount: Int,
    recentCount: Int,
    savedLinksCount: Int,
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onDisplayNameSave: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extras = ToolverseThemeExtras.colors
    var nameDraft by remember(prefs.displayName) { mutableStateOf(prefs.displayName) }
    var showNameDialog by remember { mutableStateOf(false) }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(tr("Edit Profile Name", "Editar nombre")) },
            text = {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it.take(32) },
                    label = { Text(tr("Display name", "Nombre visible")) },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    onDisplayNameSave(nameDraft)
                    showNameDialog = false
                }) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text(tr("Cancel", "Cancelar"))
                }
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    text = tr("Settings", "Ajustes"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tr(
                        "Language, appearance, profile, and local storage status.",
                        "Idioma, apariencia, perfil y estado del almacenamiento local.",
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Profile card
            item {
                ToolSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(extras.mintSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Person, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$favoriteCount ${tr("favorites", "fav.")} · $recentCount ${tr("recent", "rec.")} · $savedLinksCount ${tr("links", "enlaces")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(onClick = { showNameDialog = true }) {
                            Text(tr("Edit", "Editar"))
                        }
                    }
                }
            }

            // Language Switch
            item {
                ToolSectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = tr("Language / Idioma", "Idioma / Language"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { index, langOpt ->
                            SegmentedButton(
                                selected = prefs.language == langOpt,
                                onClick = { onLanguageChange(langOpt) },
                                shape = SegmentedButtonDefaults.itemShape(index, AppLanguage.entries.size),
                                modifier = Modifier.testTag("settings_lang_${langOpt.code}"),
                            ) {
                                Text(if (langOpt == AppLanguage.EN) "English (EN)" else "Español (ES)")
                            }
                        }
                    }
                }
            }

            // Appearance & Notifications
            item {
                ToolSectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = tr("Dark Mode", "Modo Oscuro"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = tr("Signature obsidian & mint interface", "Interfaz oscura obsidiana y menta"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = prefs.darkTheme,
                            onCheckedChange = onDarkThemeChange,
                            modifier = Modifier.testTag("settings_dark_switch"),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(extras.border))
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Notifications, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = tr("System Notices", "Avisos del sistema"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = tr("Show badge count for integration notes", "Mostrar contador de avisos"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = prefs.notificationsEnabled,
                            onCheckedChange = onNotificationsChange,
                        )
                    }
                }
            }

            // Local Storage Architecture Notice
            item {
                HonestStatusBanner(
                    tone = NoticeTone.INFO,
                    title = tr("Local Storage Mode", "Modo de almacenamiento local"),
                    body = tr(
                        "Favorites, recent history, saved social links, and settings are stored privately on this device. Cloud sync with accounts was skipped and can be connected later via Firebase or Supabase.",
                        "Favoritos, historial, enlaces y ajustes se guardan localmente en este dispositivo. La sincronización en la nube se puede conectar más adelante con Firebase o Supabase.",
                    ),
                )
            }

            // Data actions
            item {
                Surface(
                    color = extras.card,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extras.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onClearHistory),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Storage, null, tint = extras.danger)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = tr("Clear Recently Used History", "Borrar historial reciente"),
                            style = MaterialTheme.typography.titleMedium,
                            color = extras.danger,
                        )
                    }
                }
            }

            // About TOOLVERSE
            item {
                ToolSectionCard {
                    ToolverseLogo(showSlogan = true)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = tr(
                            "TOOLVERSE unifies 34 digital utilities across Creator, AI-ready, Internet Data, Web Utilities, and Social categories. Real utilities run locally or via key-free public APIs; external API features are honestly marked.",
                            "TOOLVERSE reúne 34 herramientas digitales en 5 categorías: Creadores, IA preparada, Datos de Internet, Utilidades Web y Redes Sociales. Las utilidades reales funcionan localmente o con APIs públicas sin clave.",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "v1.0.0 · Android Native (Jetpack Compose)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
