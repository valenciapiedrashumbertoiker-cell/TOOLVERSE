package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.tr
import com.example.core.model.NavDestination
import com.example.core.model.ToolCategory
import com.example.core.model.ToolRegistry
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolDetailScaffold
import com.example.ui.components.ToolverseLogo
import com.example.ui.screens.main.CategoryScreen
import com.example.ui.screens.main.ExploreToolsScreen
import com.example.ui.screens.main.FavoritesScreen
import com.example.ui.screens.main.HomeScreen
import com.example.ui.screens.main.RecentlyUsedScreen
import com.example.ui.screens.main.SettingsScreen
import com.example.ui.screens.tools.AiToolUnconfiguredScreen
import com.example.ui.screens.tools.Base64ConverterTool
import com.example.ui.screens.tools.ChannelAnalyzerTool
import com.example.ui.screens.tools.ChannelComparatorTool
import com.example.ui.screens.tools.ColorConverterTool
import com.example.ui.screens.tools.CreatorGrowthCalculatorTool
import com.example.ui.screens.tools.CurrencyConverterTool
import com.example.ui.screens.tools.DomainCheckerTool
import com.example.ui.screens.tools.EngagementRateCalculatorTool
import com.example.ui.screens.tools.HashtagResearchTool
import com.example.ui.screens.tools.ImageCompressorTool
import com.example.ui.screens.tools.ImageConverterTool
import com.example.ui.screens.tools.InternetStatisticsTool
import com.example.ui.screens.tools.JsonFormatterTool
import com.example.ui.screens.tools.PasswordGeneratorTool
import com.example.ui.screens.tools.PercentageCalculatorTool
import com.example.ui.screens.tools.PostCharacterCounterTool
import com.example.ui.screens.tools.QrGeneratorTool
import com.example.ui.screens.tools.SocialBioGeneratorTool
import com.example.ui.screens.tools.SocialLinkOrganizerTool
import com.example.ui.screens.tools.SocialProfileAnalyzerTool
import com.example.ui.screens.tools.TextCaseConverterTool
import com.example.ui.screens.tools.ThumbnailCheckerTool
import com.example.ui.screens.tools.TrendExplorerTool
import com.example.ui.screens.tools.TrendingSearchesTool
import com.example.ui.screens.tools.UnitConverterTool
import com.example.ui.screens.tools.VideoAnalyzerTool
import com.example.ui.screens.tools.VideoTitleAnalyzerTool
import com.example.ui.screens.tools.WebsiteInfoTool
import com.example.ui.screens.tools.WordCounterTool
import com.example.ui.theme.ToolverseThemeExtras
import com.example.ui.viewmodel.ToolverseViewModel
import kotlinx.coroutines.launch

private data class SidebarEntry(
    val destination: NavDestination,
    val icon: ImageVector,
    val badgeCount: Int? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolverseApp(viewModel: ToolverseViewModel) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val recentEntities by viewModel.recentEntities.collectAsStateWithLifecycle()
    val socialLinks by viewModel.socialLinks.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedBadge by viewModel.selectedBadge.collectAsStateWithLifecycle()
    val sortMode by viewModel.sortMode.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavDestination.HOME.route

    var showNotifications by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        scope.launch { drawerState.close() }
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(NavDestination.HOME.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val openTool: (String) -> Unit = { toolId ->
        scope.launch { drawerState.close() }
        navController.navigate("tool/$toolId") {
            launchSingleTop = true
        }
    }

    val sidebarItems = listOf(
        SidebarEntry(NavDestination.HOME, Icons.Rounded.Home),
        SidebarEntry(NavDestination.EXPLORE, Icons.Rounded.Explore, ToolRegistry.allTools.size),
        SidebarEntry(NavDestination.CREATOR, Icons.Rounded.PlayCircle, ToolRegistry.countByCategory(ToolCategory.CREATOR)),
        SidebarEntry(NavDestination.AI, Icons.Rounded.AutoAwesome, ToolRegistry.countByCategory(ToolCategory.AI)),
        SidebarEntry(NavDestination.INTERNET, Icons.Rounded.Public, ToolRegistry.countByCategory(ToolCategory.INTERNET)),
        SidebarEntry(NavDestination.UTILITIES, Icons.Rounded.Handyman, ToolRegistry.countByCategory(ToolCategory.UTILITIES)),
        SidebarEntry(NavDestination.SOCIAL, Icons.Rounded.Groups, ToolRegistry.countByCategory(ToolCategory.SOCIAL)),
        SidebarEntry(NavDestination.FAVORITES, Icons.Rounded.Bookmark, favoriteIds.size.takeIf { it > 0 }),
        SidebarEntry(NavDestination.RECENT, Icons.Rounded.History, recentEntities.size.takeIf { it > 0 }),
        SidebarEntry(NavDestination.SETTINGS, Icons.Rounded.Settings),
    )

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text(tr("TOOLVERSE Notices", "Avisos de TOOLVERSE")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val lang = LocalAppLanguage.current
                    viewModel.notices.forEach { n ->
                        HonestStatusBanner(
                            tone = if (n.isSetupInfo) NoticeTone.SETUP else NoticeTone.INFO,
                            title = if (lang == com.example.core.i18n.AppLanguage.ES) n.titleEs else n.titleEn,
                            body = if (lang == com.example.core.i18n.AppLanguage.ES) n.bodyEs else n.bodyEn,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text(tr("Close", "Cerrar"))
                }
            },
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { ToolverseLogo(showSlogan = true) },
            text = {
                Text(
                    tr(
                        "A modular universe of 34 digital tools across Creator, AI-ready, Internet Data, Web Utilities, and Social categories. Built natively for Android with dark mint-green design and full EN/ES support.",
                        "Un universo modular de 34 herramientas digitales en Creadores, IA preparada, Datos de Internet, Utilidades Web y Redes Sociales. Diseñado de forma nativa para Android en modo oscuro menta con soporte EN/ES.",
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text(tr("OK", "Entendido"))
                }
            },
        )
    }

    @Composable
    fun SidebarContent(isPermanent: Boolean) {
        val extras = ToolverseThemeExtras.colors
        val lang = LocalAppLanguage.current
        val primary = MaterialTheme.colorScheme.primary

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(extras.bgSecondary)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            ToolverseLogo(showSlogan = true, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                sidebarItems.forEach { entry ->
                    val selected = currentRoute == entry.destination.route
                    Surface(
                        color = if (selected) extras.mintSoft else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        border = if (selected) BorderStroke(1.dp, primary.copy(alpha = 0.25f)) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nav_item_${entry.destination.route.replace('/', '_')}")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { navigateTo(entry.destination.route) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = entry.icon,
                                contentDescription = null,
                                tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = entry.destination.label(lang),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (entry.badgeCount != null && entry.badgeCount > 0) {
                                Text(
                                    text = "${entry.badgeCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = extras.border, modifier = Modifier.padding(vertical = 8.dp))
            // Bottom profile / settings / about footer
            Surface(
                color = extras.card,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, extras.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { navigateTo(NavDestination.SETTINGS.route) },
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(extras.mintSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Person, null, tint = primary, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prefs.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = tr("Local Profile", "Perfil local"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                        if (!isPermanent) scope.launch { drawerState.close() }
                        showAbout = true
                    }
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = tr("About TOOLVERSE", "Acerca de TOOLVERSE"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    @Composable
    fun AppScaffold(showDrawerButton: Boolean, showBottomBar: Boolean) {
        val extras = ToolverseThemeExtras.colors
        val primary = MaterialTheme.colorScheme.primary
        val isToolDetail = currentRoute.startsWith("tool/")

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = extras.bgSecondary,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        if (showDrawerButton) {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.testTag("drawer_menu_button"),
                            ) {
                                Icon(Icons.Rounded.Menu, contentDescription = tr("Open menu", "Abrir menú"))
                            }
                        }
                    },
                    title = { ToolverseLogo() },
                    actions = {
                        // Search shortcut
                        IconButton(onClick = { navigateTo(NavDestination.EXPLORE.route) }) {
                            Icon(Icons.Rounded.Search, contentDescription = tr("Search tools", "Buscar herramientas"))
                        }
                        // Instant EN/ES switcher pill
                        Surface(
                            color = extras.mintSoft,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .testTag("topbar_lang_toggle")
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { viewModel.toggleLanguage() },
                        ) {
                            Text(
                                text = prefs.language.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                        // Notifications icon
                        IconButton(onClick = { showNotifications = true }) {
                            if (prefs.notificationsEnabled) {
                                BadgedBox(badge = { Badge(containerColor = primary) }) {
                                    Icon(Icons.Rounded.Notifications, tr("Notices", "Avisos"))
                                }
                            } else {
                                Icon(Icons.Rounded.Notifications, tr("Notices", "Avisos"))
                            }
                        }
                        // Avatar shortcut -> Settings
                        IconButton(onClick = { navigateTo(NavDestination.SETTINGS.route) }) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(extras.cardElevated)
                                    .border(1.dp, primary.copy(alpha = 0.45f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = prefs.displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primary,
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (showBottomBar && !isToolDetail) {
                    val quickTabs = listOf(
                        Triple(NavDestination.HOME, Icons.Rounded.Home, tr("Home", "Inicio")),
                        Triple(NavDestination.EXPLORE, Icons.Rounded.Explore, tr("Explore", "Explorar")),
                        Triple(NavDestination.FAVORITES, Icons.Rounded.Bookmark, tr("Saved", "Fav.")),
                        Triple(NavDestination.SETTINGS, Icons.Rounded.Settings, tr("Settings", "Ajustes")),
                    )
                    NavigationBar(
                        containerColor = extras.bgSecondary,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        quickTabs.forEach { (dest, icon, label) ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = primary,
                                    selectedTextColor = primary,
                                    indicatorColor = extras.mintSoft,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavDestination.HOME.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(NavDestination.HOME.route) {
                    HomeScreen(
                        favoriteIds = favoriteIds,
                        recentEntities = recentEntities,
                        onOpenTool = openTool,
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onOpenCategory = { cat -> navigateTo("category/${cat.id}") },
                        onOpenExplore = { q ->
                            viewModel.setSearchQuery(q)
                            navigateTo(NavDestination.EXPLORE.route)
                        },
                    )
                }
                composable(NavDestination.EXPLORE.route) {
                    val lang = LocalAppLanguage.current
                    val list = remember(searchQuery, selectedCategory, selectedBadge, sortMode, lang) {
                        viewModel.filteredTools(searchQuery, selectedCategory, selectedBadge, sortMode, lang)
                    }
                    ExploreToolsScreen(
                        tools = list,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        selectedBadge = selectedBadge,
                        sortMode = sortMode,
                        favoriteIds = favoriteIds,
                        onSearchChange = viewModel::setSearchQuery,
                        onCategoryChange = viewModel::setCategoryFilter,
                        onBadgeChange = viewModel::setBadgeFilter,
                        onSortChange = viewModel::setSortMode,
                        onOpenTool = openTool,
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                    )
                }
                ToolCategory.entries.forEach { category ->
                    composable("category/${category.id}") {
                        CategoryScreen(
                            category = category,
                            favoriteIds = favoriteIds,
                            onOpenTool = openTool,
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                        )
                    }
                }
                composable(NavDestination.FAVORITES.route) {
                    FavoritesScreen(
                        favoriteIds = favoriteIds,
                        onOpenTool = openTool,
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onGoExplore = { navigateTo(NavDestination.EXPLORE.route) },
                    )
                }
                composable(NavDestination.RECENT.route) {
                    RecentlyUsedScreen(
                        recentEntities = recentEntities,
                        favoriteIds = favoriteIds,
                        onOpenTool = openTool,
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onClearHistory = {
                            viewModel.clearRecentHistory()
                            showMessage("History cleared")
                        },
                        onGoExplore = { navigateTo(NavDestination.EXPLORE.route) },
                    )
                }
                composable(NavDestination.SETTINGS.route) {
                    SettingsScreen(
                        prefs = prefs,
                        favoriteCount = favoriteIds.size,
                        recentCount = recentEntities.size,
                        savedLinksCount = socialLinks.size,
                        onLanguageChange = viewModel::setLanguage,
                        onDarkThemeChange = viewModel::setDarkTheme,
                        onNotificationsChange = viewModel::setNotificationsEnabled,
                        onDisplayNameSave = {
                            viewModel.setDisplayName(it)
                            showMessage("Profile updated")
                        },
                        onClearHistory = {
                            viewModel.clearRecentHistory()
                            showMessage("History cleared")
                        },
                    )
                }
                composable(
                    route = "tool/{toolId}",
                    arguments = listOf(navArgument("toolId") { type = NavType.StringType }),
                ) { entry ->
                    val toolId = entry.arguments?.getString("toolId").orEmpty()
                    val tool = ToolRegistry.findById(toolId)
                    if (tool != null) {
                        ToolDetailScaffold(
                            tool = tool,
                            isFavorite = tool.id in favoriteIds,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = { viewModel.toggleFavorite(tool) },
                            onOpenTool = openTool,
                            onToolOpened = { viewModel.recordToolUse(tool) },
                        ) {
                            when (tool.id) {
                                // Creator (6)
                                "channel_analyzer" -> ChannelAnalyzerTool()
                                "video_analyzer" -> VideoAnalyzerTool()
                                "thumbnail_checker" -> ThumbnailCheckerTool()
                                "channel_comparator" -> ChannelComparatorTool()
                                "creator_growth_calc" -> CreatorGrowthCalculatorTool()
                                "video_title_analyzer" -> VideoTitleAnalyzerTool()
                                // AI (5) — Honest Unconfigured State
                                "ai_text_assistant",
                                "ai_idea_generator",
                                "ai_description_generator",
                                "ai_title_generator",
                                "ai_summarizer" -> AiToolUnconfiguredScreen(tool.id, showMessage)
                                // Internet Data (5)
                                "trend_explorer" -> TrendExplorerTool()
                                "website_info" -> WebsiteInfoTool()
                                "domain_checker" -> DomainCheckerTool()
                                "internet_statistics" -> InternetStatisticsTool()
                                "trending_searches" -> TrendingSearchesTool()
                                // Web Utilities (12)
                                "qr_generator" -> QrGeneratorTool(showMessage)
                                "word_counter" -> WordCounterTool(showMessage)
                                "image_compressor" -> ImageCompressorTool(showMessage)
                                "image_converter" -> ImageConverterTool(showMessage)
                                "unit_converter" -> UnitConverterTool()
                                "currency_converter" -> CurrencyConverterTool()
                                "percentage_calculator" -> PercentageCalculatorTool()
                                "text_case_converter" -> TextCaseConverterTool(showMessage)
                                "password_generator" -> PasswordGeneratorTool(showMessage)
                                "color_converter" -> ColorConverterTool(showMessage)
                                "json_formatter" -> JsonFormatterTool(showMessage)
                                "base64_converter" -> Base64ConverterTool(showMessage)
                                // Social (6)
                                "social_profile_analyzer" -> SocialProfileAnalyzerTool()
                                "hashtag_research" -> HashtagResearchTool(showMessage)
                                "engagement_rate_calc" -> EngagementRateCalculatorTool()
                                "social_bio_generator" -> SocialBioGeneratorTool(showMessage)
                                "post_char_counter" -> PostCharacterCounterTool()
                                "social_link_organizer" -> SocialLinkOrganizerTool(
                                    links = socialLinks,
                                    onAddLink = viewModel::addSocialLink,
                                    onDeleteLink = viewModel::deleteSocialLink,
                                    onMoveUp = viewModel::moveLinkUp,
                                    onMoveDown = viewModel::moveLinkDown,
                                    onShowMessage = showMessage,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp
        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(264.dp),
                        drawerContainerColor = ToolverseThemeExtras.colors.bgSecondary,
                    ) {
                        SidebarContent(isPermanent = true)
                    }
                },
            ) {
                AppScaffold(showDrawerButton = false, showBottomBar = false)
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(284.dp),
                        drawerContainerColor = ToolverseThemeExtras.colors.bgSecondary,
                    ) {
                        SidebarContent(isPermanent = false)
                    }
                },
            ) {
                AppScaffold(showDrawerButton = true, showBottomBar = true)
            }
        }
    }
}
