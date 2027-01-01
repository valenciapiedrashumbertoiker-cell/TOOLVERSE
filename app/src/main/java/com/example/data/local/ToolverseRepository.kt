package com.example.data.local

import com.example.core.i18n.AppLanguage
import com.example.core.model.ToolDefinition
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction layer for user favorites, tool usage history, saved social links, and preferences.
 * Currently backed by local Room + DataStore storage; designed so a cloud backend can be added
 * later without rewriting ViewModels or screens.
 */
class ToolverseRepository(
    private val database: ToolverseDatabase,
    private val prefsRepo: PreferencesRepository,
) {
    private val favoriteDao = database.favoriteDao()
    private val recentDao = database.recentToolDao()
    private val linkDao = database.socialLinkDao()

    val favorites: Flow<List<FavoriteEntity>> = favoriteDao.observeAll()
    val recentTools: Flow<List<RecentToolEntity>> = recentDao.observeRecent()
    val socialLinks: Flow<List<SocialLinkEntity>> = linkDao.observeAll()
    val preferences: Flow<UserPreferences> = prefsRepo.preferencesFlow

    suspend fun toggleFavorite(tool: ToolDefinition, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favoriteDao.deleteById(tool.id)
        } else {
            favoriteDao.insert(FavoriteEntity(toolId = tool.id, categoryId = tool.category.id))
        }
    }

    suspend fun recordToolUse(tool: ToolDefinition) {
        val existing = recentDao.getById(tool.id)
        val count = (existing?.useCount ?: 0) + 1
        recentDao.upsert(
            RecentToolEntity(
                toolId = tool.id,
                categoryId = tool.category.id,
                lastUsedAt = System.currentTimeMillis(),
                useCount = count,
            )
        )
    }

    suspend fun clearRecentHistory() = recentDao.clearAll()

    suspend fun saveSocialLink(
        id: Long = 0,
        title: String,
        platform: String,
        url: String,
        sortOrder: Int = 0,
    ) {
        val now = System.currentTimeMillis()
        linkDao.insert(
            SocialLinkEntity(
                id = id,
                title = title.trim(),
                platform = platform.trim(),
                url = url.trim(),
                sortOrder = sortOrder,
                createdAt = if (id == 0L) now else now,
                updatedAt = now,
            )
        )
    }

    suspend fun deleteSocialLink(id: Long) = linkDao.deleteById(id)

    suspend fun swapLinkOrder(first: SocialLinkEntity, second: SocialLinkEntity) {
        linkDao.updateOrder(first.id, second.sortOrder)
        linkDao.updateOrder(second.id, first.sortOrder)
    }

    suspend fun setLanguage(language: AppLanguage) = prefsRepo.setLanguage(language)
    suspend fun setDarkTheme(enabled: Boolean) = prefsRepo.setDarkTheme(enabled)
    suspend fun setNotificationsEnabled(enabled: Boolean) = prefsRepo.setNotificationsEnabled(enabled)
    suspend fun setDisplayName(name: String) = prefsRepo.setDisplayName(name)
}
