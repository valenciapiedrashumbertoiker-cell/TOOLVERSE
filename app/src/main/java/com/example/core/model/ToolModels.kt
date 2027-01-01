package com.example.core.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.i18n.AppLanguage

enum class ToolCategory(
    val id: String,
    val titleEn: String,
    val titleEs: String,
    val descriptionEn: String,
    val descriptionEs: String,
    val icon: ImageVector,
) {
    CREATOR(
        id = "creator",
        titleEn = "Creator Tools",
        titleEs = "Creadores",
        descriptionEn = "Analyze channels, titles, thumbnails, and growth math.",
        descriptionEs = "Analiza canales, títulos, miniaturas y proyecciones.",
        icon = Icons.Rounded.PlayCircle,
    ),
    AI(
        id = "ai",
        titleEn = "AI Tools",
        titleEs = "Herramientas IA",
        descriptionEn = "Prompt workspaces ready for secure Gemini API setup.",
        descriptionEs = "Espacios listos para conectar Gemini API de forma segura.",
        icon = Icons.Rounded.AutoAwesome,
    ),
    INTERNET(
        id = "internet",
        titleEn = "Internet Data",
        titleEs = "Datos de Internet",
        descriptionEn = "DNS lookups, domain checks, and trend integrations.",
        descriptionEs = "Consultas DNS, dominios y paneles de tendencias.",
        icon = Icons.Rounded.Public,
    ),
    UTILITIES(
        id = "utilities",
        titleEn = "Web Utilities",
        titleEs = "Utilidades Web",
        descriptionEn = "Fast everyday converters, QR, images, JSON, and security.",
        descriptionEs = "Conversores, QR, imágenes, JSON y contraseñas al instante.",
        icon = Icons.Rounded.Handyman,
    ),
    SOCIAL(
        id = "social",
        titleEn = "Social Tools",
        titleEs = "Redes Sociales",
        descriptionEn = "Engagement math, bios, limits, hashtags, and bio links.",
        descriptionEs = "Engagement, bios, límites, hashtags y enlaces.",
        icon = Icons.Rounded.Groups,
    );

    fun title(lang: AppLanguage): String = if (lang == AppLanguage.ES) titleEs else titleEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.ES) descriptionEs else descriptionEn

    companion object {
        fun fromId(id: String?): ToolCategory? = entries.firstOrNull { it.id == id }
    }
}

enum class ToolBadge(val labelEn: String, val labelEs: String) {
    FREE("FREE", "GRATIS"),
    NEW("NEW", "NUEVO"),
    POPULAR("POPULAR", "POPULAR"),
    BETA("BETA", "BETA"),
    DEMO("DEMO", "DEMO"),
    SETUP("SETUP", "CONFIG");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ES) labelEs else labelEn
}

enum class CatalogSortMode(val labelEn: String, val labelEs: String) {
    POPULAR("Popular", "Populares"),
    NEWEST("Newest", "Novedades"),
    NAME("A–Z", "A–Z");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ES) labelEs else labelEn
}

data class ToolDefinition(
    val id: String,
    val category: ToolCategory,
    val icon: ImageVector,
    val nameEn: String,
    val nameEs: String,
    val shortDescEn: String,
    val shortDescEs: String,
    val badges: List<ToolBadge>,
    val isTrending: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val popularityOrder: Int = 50,
    val newestOrder: Int = 50,
    val relatedIds: List<String> = emptyList(),
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.ES) nameEs else nameEn
    fun description(lang: AppLanguage): String = if (lang == AppLanguage.ES) shortDescEs else shortDescEn
}

enum class NavDestination(
    val route: String,
    val labelEn: String,
    val labelEs: String,
) {
    HOME("home", "Home", "Inicio"),
    EXPLORE("explore", "Explore Tools", "Explorar"),
    CREATOR("category/creator", "Creator Tools", "Creadores"),
    AI("category/ai", "AI Tools", "Herramientas IA"),
    INTERNET("category/internet", "Internet Data", "Datos de Internet"),
    UTILITIES("category/utilities", "Web Utilities", "Utilidades Web"),
    SOCIAL("category/social", "Social Tools", "Redes Sociales"),
    FAVORITES("favorites", "Favorites", "Favoritos"),
    RECENT("recent", "Recently Used", "Recientes"),
    SETTINGS("settings", "Settings", "Ajustes");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ES) labelEs else labelEn
}
