package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.core.model.CatalogSortMode
import com.example.core.model.ToolBadge
import com.example.core.model.ToolCategory
import com.example.core.model.ToolDefinition
import com.example.core.model.ToolRegistry
import com.example.data.local.FavoriteEntity
import com.example.data.local.RecentToolEntity
import com.example.data.local.SocialLinkEntity
import com.example.data.local.ToolverseRepository
import com.example.data.local.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppNotice(
    val id: String,
    val titleEn: String,
    val titleEs: String,
    val bodyEn: String,
    val bodyEs: String,
    val isSetupInfo: Boolean = false,
)

class ToolverseViewModel(
    private val repository: ToolverseRepository,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val favoriteEntities: StateFlow<List<FavoriteEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<String>> = favoriteEntities
        .map { list -> list.map { it.toolId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val recentEntities: StateFlow<List<RecentToolEntity>> = repository.recentTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialLinks: StateFlow<List<SocialLinkEntity>> = repository.socialLinks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ToolCategory?>(null)
    val selectedCategory: StateFlow<ToolCategory?> = _selectedCategory.asStateFlow()

    private val _selectedBadge = MutableStateFlow<ToolBadge?>(null)
    val selectedBadge: StateFlow<ToolBadge?> = _selectedBadge.asStateFlow()

    private val _sortMode = MutableStateFlow(CatalogSortMode.POPULAR)
    val sortMode: StateFlow<CatalogSortMode> = _sortMode.asStateFlow()

    val notices: List<AppNotice> = listOf(
        AppNotice(
            id = "local_mode",
            titleEn = "Local Storage Active",
            titleEs = "Almacenamiento Local Activo",
            bodyEn = "Favorites, history, links, and preferences are saved privately on this device.",
            bodyEs = "Favoritos, historial, enlaces y ajustes se guardan en este dispositivo.",
            isSetupInfo = false,
        ),
        AppNotice(
            id = "ai_setup",
            titleEn = "AI Tools Ready for Setup",
            titleEs = "Herramientas IA listas para configurar",
            bodyEn = "The 5 AI workspaces run in unconfigured mode without fake outputs until Gemini API is connected.",
            bodyEs = "Los 5 espacios de IA esperan configuración segura de API sin respuestas simuladas.",
            isSetupInfo = true,
        ),
        AppNotice(
            id = "live_utilities",
            titleEn = "Live Public APIs Connected",
            titleEs = "APIs Públicas Activas",
            bodyEn = "Currency Converter (Frankfurter) and DNS Lookup (dns.google) use live key-free public endpoints.",
            bodyEs = "Conversor de monedas (Frankfurter) y consultas DNS (dns.google) funcionan en vivo sin claves.",
            isSetupInfo = false,
        ),
    )

    fun setSearchQuery(q: String) {
        _searchQuery.value = q
    }

    fun setCategoryFilter(category: ToolCategory?) {
        _selectedCategory.value = category
    }

    fun setBadgeFilter(badge: ToolBadge?) {
        _selectedBadge.value = badge
    }

    fun setSortMode(mode: CatalogSortMode) {
        _sortMode.value = mode
    }

    fun toggleFavorite(tool: ToolDefinition) {
        viewModelScope.launch {
            val isFav = tool.id in favoriteIds.value
            repository.toggleFavorite(tool, isFav)
        }
    }

    fun recordToolUse(tool: ToolDefinition) {
        viewModelScope.launch {
            repository.recordToolUse(tool)
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch {
            repository.clearRecentHistory()
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }

    fun toggleLanguage() {
        val next = if (preferences.value.language == AppLanguage.EN) AppLanguage.ES else AppLanguage.EN
        setLanguage(next)
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            repository.setDisplayName(name)
        }
    }

    fun addSocialLink(title: String, platform: String, url: String) {
        viewModelScope.launch {
            val maxOrder = socialLinks.value.maxOfOrNull { it.sortOrder } ?: -1
            repository.saveSocialLink(
                id = 0,
                title = title,
                platform = platform,
                url = url,
                sortOrder = maxOrder + 1,
            )
        }
    }

    fun updateSocialLink(existing: SocialLinkEntity, title: String, platform: String, url: String) {
        viewModelScope.launch {
            repository.saveSocialLink(
                id = existing.id,
                title = title,
                platform = platform,
                url = url,
                sortOrder = existing.sortOrder,
            )
        }
    }

    fun deleteSocialLink(id: Long) {
        viewModelScope.launch {
            repository.deleteSocialLink(id)
        }
    }

    fun moveLinkUp(index: Int) {
        val current = socialLinks.value
        if (index <= 0 || index >= current.size) return
        viewModelScope.launch {
            repository.swapLinkOrder(current[index], current[index - 1])
        }
    }

    fun moveLinkDown(index: Int) {
        val current = socialLinks.value
        if (index < 0 || index >= current.lastIndex) return
        viewModelScope.launch {
            repository.swapLinkOrder(current[index], current[index + 1])
        }
    }

    fun filteredTools(
        query: String,
        category: ToolCategory?,
        badge: ToolBadge?,
        sort: CatalogSortMode,
        language: AppLanguage,
    ): List<ToolDefinition> {
        val q = query.trim().lowercase()
        return ToolRegistry.allTools
            .asSequence()
            .filter { category == null || it.category == category }
            .filter { badge == null || badge in it.badges }
            .filter { tool ->
                if (q.isEmpty()) true
                else {
                    tool.nameEn.lowercase().contains(q) ||
                        tool.nameEs.lowercase().contains(q) ||
                        tool.shortDescEn.lowercase().contains(q) ||
                        tool.shortDescEs.lowercase().contains(q) ||
                        tool.category.titleEn.lowercase().contains(q) ||
                        tool.category.titleEs.lowercase().contains(q)
                }
            }
            .sortedWith(
                when (sort) {
                    CatalogSortMode.POPULAR -> compareBy { it.popularityOrder }
                    CatalogSortMode.NEWEST -> compareBy { it.newestOrder }
                    CatalogSortMode.NAME -> compareBy { it.name(language).lowercase() }
                }
            )
            .toList()
    }

    class Factory(private val repository: ToolverseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ToolverseViewModel(repository) as T
        }
    }
}
