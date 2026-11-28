package com.pjs.dogbox.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.navArgument
import com.pjs.dogbox.ui.components.rememberGlassBackdrop
import com.pjs.dogbox.BuildConfig
import com.pjs.dogbox.data.model.AppConfig
import com.pjs.dogbox.data.remote.fetchRemoteConfig
import com.pjs.dogbox.data.remote.parseUpdateInfo
import com.pjs.dogbox.data.repository.ApiSitesRepository
import com.pjs.dogbox.data.repository.AppRepository
import com.pjs.dogbox.ui.components.DisclaimerDialog
import com.pjs.dogbox.ui.components.UpdateBottomSheet
import com.pjs.dogbox.ui.components.navbar.GlassBottomBar
import com.pjs.dogbox.ui.components.navbar.NavBarEffect
import com.pjs.dogbox.ui.components.navbar.NavBarEntry
import com.pjs.dogbox.ui.components.navbar.floatingBarContentHeight
import com.pjs.dogbox.ui.components.topbar.AppGlassTopAppBar
import com.pjs.dogbox.ui.components.topbar.TopBarIconButton
import com.pjs.dogbox.ui.screens.DiscoverPage
import com.pjs.dogbox.ui.screens.DiscoverScreen
import com.pjs.dogbox.ui.screens.HomeScreen
import com.pjs.dogbox.ui.screens.HomeScreenState
import com.pjs.dogbox.ui.screens.ImageViewerScreen
import com.pjs.dogbox.ui.screens.MineScreen
import com.pjs.dogbox.ui.screens.about.LicenseScreen
import com.pjs.dogbox.ui.screens.discover.AnimeRankScreen
import com.pjs.dogbox.ui.screens.discover.AnimeRankScreenState
import com.pjs.dogbox.ui.screens.discover.BoxOfficeRealtimeScreen
import com.pjs.dogbox.ui.screens.discover.BoxOfficeTotalScreen
import com.pjs.dogbox.ui.screens.discover.BoxOfficeTotalScreenState
import com.pjs.dogbox.ui.screens.discover.HotNewsRankScreen
import com.pjs.dogbox.ui.screens.discover.InviteMasterScreen
import com.pjs.dogbox.ui.screens.discover.MediaAnalyzeImageGallery
import com.pjs.dogbox.ui.screens.discover.MediaAnalyzePreview
import com.pjs.dogbox.ui.screens.discover.MediaAnalyzeResultScreen
import com.pjs.dogbox.ui.screens.discover.MediaAnalyzeScreen
import com.pjs.dogbox.ui.screens.discover.MediaLinkTestScreen
import com.pjs.dogbox.ui.screens.discover.MovieRatingScreen
import com.pjs.dogbox.ui.screens.discover.MovieRatingScreenState
import com.pjs.dogbox.ui.screens.discover.MovieWorldScreen
import com.pjs.dogbox.ui.screens.discover.MovieWorldScreenState
import com.pjs.dogbox.ui.screens.discover.ProfileAvatarScreen
import com.pjs.dogbox.ui.screens.discover.ProfileAvatarScreenState
import com.pjs.dogbox.ui.screens.discover.ScrollingTextScreen
import com.pjs.dogbox.ui.screens.discover.TvLiveScreen
import com.pjs.dogbox.ui.screens.mine.AboutMeScreen
import com.pjs.dogbox.ui.screens.mine.CacheManageScreen
import com.pjs.dogbox.ui.screens.mine.LocalVideoPreview
import com.pjs.dogbox.ui.screens.mine.LocalVideosScreen
import com.pjs.dogbox.ui.screens.mine.SettingsScreen
import com.pjs.dogbox.ui.screens.mine.SponsorScreen
import com.pjs.dogbox.ui.screens.mine.WatchHistoryScreen
import com.pjs.dogbox.ui.screens.movie.MovieDetailScreen
import com.pjs.dogbox.ui.screens.movie.MovieDetailScreenState
import com.pjs.dogbox.ui.screens.movie.MovieSearchScreen
import com.pjs.dogbox.ui.screens.movie.MovieSearchScreenState
import com.pjs.dogbox.ui.screens.movie.extractHost
import com.pjs.dogbox.ui.screens.movie.extractPath
import com.pjs.dogbox.ui.screens.movie.extractPathWithQuery
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.Search
import top.yukonga.miuix.kmp.icon.glass.SettingsOutline
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold


@Composable
fun BaseScreen(
    onThemeChanged: (mode: Int, dynamic: Boolean, dynamicStyle: String, pureBlack: Boolean) -> Unit = { _, _, _, _ -> },
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val logs = remember { mutableStateListOf<String>() }
    val registry = remember { ScreenStateRegistry() }

    var showTipsDialog by remember { mutableStateOf(AppRepository.isFirstLaunch(context)) }

    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateVer by remember { mutableStateOf("1.0.0") }
    var updateNote by remember { mutableStateOf("修复了一些已知问题") }
    var updateDown by remember { mutableStateOf(AppConfig.GITHUB_PAGE) }

    LaunchedEffect(Unit) {
        if (!AppRepository.isAutoCheckUpdate(context)) return@LaunchedEffect
        if (AppRepository.isAutoCheckDoneThisLaunch()) return@LaunchedEffect
        val configJson = fetchRemoteConfig()
        val updateInfo = parseUpdateInfo(configJson)
        if (updateInfo != null) {
            if (updateInfo.code > BuildConfig.VERSION_CODE) {
                AppRepository.setCachedCheckFailed(false)
                AppRepository.setCachedUpToDate(false)
                AppRepository.setCachedUpdateInfo(
                    AppRepository.CachedUpdateInfo(
                        versionCode = updateInfo.code,
                        versionName = updateInfo.ver,
                        note = updateInfo.note,
                        downloadUrl = updateInfo.down,
                    )
                )
                updateVer = updateInfo.ver
                updateNote = updateInfo.note
                updateDown = updateInfo.down
                showUpdateDialog = true
            } else {
                AppRepository.setCachedUpdateInfo(null)
                AppRepository.setCachedCheckFailed(false)
                AppRepository.setCachedUpToDate(true)
            }
        } else {
            AppRepository.setCachedUpdateInfo(null)
            AppRepository.setCachedUpToDate(false)
            AppRepository.setCachedCheckFailed(true)
        }
        AppRepository.markAutoCheckDone()
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.MAIN,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        composable(AppRoutes.MAIN) { entry ->
            val homeState = rememberEntryState(registry, entry) { HomeScreenState() }
            MainScaffold(
                homeState = homeState,
                onThemeChanged = onThemeChanged,
                onSearchMovie = { navController.navigate(AppRoutes.search(it)) },
                onNavigateToDetail = { navController.navigate(AppRoutes.discoverDetail(it.name)) },
                onNavigateToHistory = { navController.navigate(AppRoutes.WATCH_HISTORY) },
                onNavigateToLocalVideos = { navController.navigate(AppRoutes.LOCAL_VIDEOS) },
                onNavigateToAboutMe = { navController.navigate(AppRoutes.ABOUT_ME) },
                onNavigateToSponsor = { navController.navigate(AppRoutes.SPONSOR) },
                onNavigateToSettings = { navController.navigate(AppRoutes.SETTINGS) },
                onViewImage = { url, referer, title ->
                    navController.navigate(AppRoutes.imageViewer(url, referer, title))
                },
            )
        }

        composable(
            route = AppRoutes.DISCOVER_DETAIL,
            arguments = listOf(navArgument("page") { type = NavType.StringType }),
        ) { entry ->
            val page = entry.arguments?.getString("page")?.let {
                runCatching { DiscoverPage.valueOf(it) }.getOrNull()
            }
            val onBack: () -> Unit = { navController.popBackStack() }
            val onSearchMovie: (String) -> Unit = { navController.navigate(AppRoutes.search(it)) }
            val onViewImage: (String, String, String) -> Unit = { url, referer, title ->
                navController.navigate(AppRoutes.imageViewer(url, referer, title))
            }
            when (page) {
                DiscoverPage.TV_LIVE -> TvLiveScreen(onBack = onBack)
                DiscoverPage.PROFILE_AVATAR -> {
                    val avatarState =
                        rememberEntryState(registry, entry) { ProfileAvatarScreenState() }
                    ProfileAvatarScreen(
                        onBack = onBack,
                        onViewImage = onViewImage,
                        state = avatarState,
                    )
                }

                DiscoverPage.HOT_NEWS_RANK -> HotNewsRankScreen(onBack = onBack)
                DiscoverPage.ANIME_RANK -> {
                    val animeState = rememberEntryState(registry, entry) { AnimeRankScreenState() }
                    AnimeRankScreen(
                        state = animeState,
                        onBack = onBack,
                        onSearchMovie = onSearchMovie,
                        onViewImage = onViewImage,
                    )
                }

                DiscoverPage.BOX_OFFICE_TOTAL -> {
                    val totalState =
                        rememberEntryState(registry, entry) { BoxOfficeTotalScreenState() }
                    BoxOfficeTotalScreen(
                        onBack = onBack,
                        onSearchMovie = onSearchMovie,
                        state = totalState,
                    )
                }

                DiscoverPage.BOX_OFFICE_REALTIME -> BoxOfficeRealtimeScreen(onBack = onBack)
                DiscoverPage.MOVIE_RATING -> {
                    val ratingState =
                        rememberEntryState(registry, entry) { MovieRatingScreenState() }
                    MovieRatingScreen(
                        state = ratingState,
                        onBack = onBack,
                        onSearchMovie = onSearchMovie,
                        onViewImage = onViewImage,
                    )
                }

                DiscoverPage.MOVIE_WORLD -> {
                    val worldState = rememberEntryState(registry, entry) { MovieWorldScreenState() }
                    MovieWorldScreen(
                        onBack = onBack,
                        onSearchMovie = onSearchMovie,
                        state = worldState,
                    )
                }

                DiscoverPage.MEDIA_PLAYER -> MediaLinkTestScreen(onBack = onBack)
                DiscoverPage.MEDIA_ANALYZE -> MediaAnalyzeScreen(
                    onBack = onBack,
                    onOpenResult = { type, urls, referer, title ->
                        navController.navigate(
                            AppRoutes.analyzeResult(type, urls, referer, title)
                        )
                    },
                )

                DiscoverPage.SCROLLING_TEXT -> ScrollingTextScreen(onBack = onBack)
                DiscoverPage.INVITE_MASTER -> InviteMasterScreen(
                    onBack = onBack,
                    logs = logs,
                )

                null -> {}
            }
        }

        composable(
            route = AppRoutes.SEARCH,
            arguments = listOf(navArgument("query") {
                type = NavType.StringType; defaultValue = ""
            }),
        ) { entry ->
            val query = entry.arguments?.getString("query") ?: ""
            val searchState = rememberEntryState(registry, entry) {
                MovieSearchScreenState(query, ApiSitesRepository.ensureLoaded(context))
            }
            val onViewImage: (String, String, String) -> Unit = { url, referer, title ->
                navController.navigate(AppRoutes.imageViewer(url, referer, title))
            }
            MovieSearchScreen(
                state = searchState,
                onBack = { navController.popBackStack() },
                onPlayVideo = { url ->
                    ApiSitesRepository.ensureLoaded(context)
                    val host = extractHost(url)
                    val key = AppConfig.sourceKey(host)
                    // API 详情链接 path 相同，仅 query(ids=) 能区分影片，需 path+query 定位历史
                    val detailPath =
                        if (ApiSitesRepository.isApiDetailUrl(url)) extractPathWithQuery(url) else extractPath(
                            url
                        )
                    val historyItem = AppRepository.getWatchHistory(context)
                        .find { it.id == detailPath && it.key == key }
                    val episodeUrl = historyItem?.let {
                        // API 选集存的是完整直链，原样使用；旧数据存 path，需拼 host
                        if (it.url.startsWith("http")) it.url
                        else "${AppConfig.hostForKey(it.key)}${it.url}"
                    }
                    navController.navigate(
                        AppRoutes.play(url, historyItem?.progress ?: 0L, episodeUrl)
                    )
                },
                onViewImage = onViewImage,
            )
        }

        composable(
            route = AppRoutes.PLAY,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("position") { type = NavType.LongType; defaultValue = 0L },
                navArgument("episode") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val url = entry.arguments?.getString("url") ?: ""
            val position = entry.arguments?.getLong("position") ?: 0L
            val episode = entry.arguments?.getString("episode")?.takeIf { it.isNotEmpty() }
            val detailState = rememberEntryState(registry, entry) {
                MovieDetailScreenState(context.applicationContext, url, position, episode)
            }
            MovieDetailScreen(
                state = detailState,
                videoUrl = url,
                onBack = { navController.popBackStack() },
                onViewImage = { imgUrl, referer, title ->
                    navController.navigate(AppRoutes.imageViewer(imgUrl, referer, title))
                },
            )
        }

        composable(AppRoutes.WATCH_HISTORY) {
            WatchHistoryScreen(
                onBack = { navController.popBackStack() },
                onPlayMovie = { item ->
                    ApiSitesRepository.ensureLoaded(context)
                    val origin = AppConfig.hostForKey(item.key)
                    // 兼容旧数据（存 path）与 API 数据（url 可能是完整直链）
                    val detailAbs = if (item.id.startsWith("http")) item.id else "$origin${item.id}"
                    val episodeAbs =
                        if (item.url.startsWith("http")) item.url else "$origin${item.url}"
                    navController.navigate(AppRoutes.play(detailAbs, item.progress, episodeAbs))
                },
            )
        }

        composable(AppRoutes.LOCAL_VIDEOS) {
            LocalVideosScreen(
                onBack = { navController.popBackStack() },
                onPlayVideo = { uri, title ->
                    navController.navigate(AppRoutes.localPlay(uri, title))
                },
            )
        }

        composable(
            route = AppRoutes.LOCAL_PLAY,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val uri = entry.arguments?.getString("url") ?: ""
            val title = entry.arguments?.getString("title") ?: ""
            LocalVideoPreview(
                videoUri = uri,
                title = title,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppRoutes.ANALYZE_PLAY,
            arguments = listOf(
                navArgument("urls") { type = NavType.StringType; defaultValue = "" },
                navArgument("index") { type = NavType.IntType; defaultValue = 0 },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
                navArgument("referer") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val urls = (entry.arguments?.getString("urls") ?: "")
                .split("\n")
                .filter { it.isNotBlank() }
            val index = (entry.arguments?.getInt("index") ?: 0)
                .coerceIn(0, (urls.size - 1).coerceAtLeast(0))
            val title = entry.arguments?.getString("title") ?: ""
            val referer = entry.arguments?.getString("referer") ?: ""
            if (urls.isNotEmpty()) {
                MediaAnalyzePreview(
                    videoUrls = urls,
                    initialIndex = index,
                    title = title,
                    referer = referer,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        composable(
            route = AppRoutes.ANALYZE_IMAGE_GALLERY,
            arguments = listOf(
                navArgument("urls") { type = NavType.StringType; defaultValue = "" },
                navArgument("index") { type = NavType.IntType; defaultValue = 0 },
                navArgument("referer") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val urls = (entry.arguments?.getString("urls") ?: "")
                .split("\n")
                .filter { it.isNotBlank() }
            val index = (entry.arguments?.getInt("index") ?: 0)
                .coerceIn(0, (urls.size - 1).coerceAtLeast(0))
            val referer = entry.arguments?.getString("referer") ?: ""
            val title = entry.arguments?.getString("title") ?: ""
            if (urls.isNotEmpty()) {
                MediaAnalyzeImageGallery(
                    imageUrls = urls,
                    initialIndex = index,
                    referer = referer,
                    title = title,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        composable(
            route = AppRoutes.ANALYZE_RESULT,
            arguments = listOf(
                navArgument("type") { type = NavType.StringType; defaultValue = "" },
                navArgument("urls") { type = NavType.StringType; defaultValue = "" },
                navArgument("referer") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val type = entry.arguments?.getString("type") ?: ""
            val urls = (entry.arguments?.getString("urls") ?: "")
                .split("\n")
                .filter { it.isNotBlank() }
            val referer = entry.arguments?.getString("referer") ?: ""
            val title = entry.arguments?.getString("title") ?: ""
            if (urls.isNotEmpty()) {
                MediaAnalyzeResultScreen(
                    type = type,
                    urls = urls,
                    referer = referer,
                    resultTitle = title,
                    onBack = { navController.popBackStack() },
                    onOpen = { index ->
                        if (type == "image") {
                            navController.navigate(
                                AppRoutes.analyzeImageGallery(urls, index, referer, title)
                            )
                        } else {
                            navController.navigate(
                                AppRoutes.analyzePlay(urls, index, title, referer)
                            )
                        }
                    },
                )
            }
        }

        composable(AppRoutes.ABOUT_ME) {
            AboutMeScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLicense = { navController.navigate(AppRoutes.LICENSE) },
            )
        }

        composable(AppRoutes.SPONSOR) {
            SponsorScreen(
                onBack = { navController.popBackStack() },
                onViewImage = { url, referer, title ->
                    navController.navigate(AppRoutes.imageViewer(url, referer, title))
                },
            )
        }

        composable(AppRoutes.LICENSE) {
            LicenseScreen(onBack = { navController.popBackStack() })
        }

        composable(AppRoutes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onThemeChanged = onThemeChanged,
                onNavigateToCacheManage = { navController.navigate(AppRoutes.CACHE_MANAGE) },
            )
        }

        composable(AppRoutes.CACHE_MANAGE) {
            CacheManageScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = AppRoutes.IMAGE_VIEWER,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType; defaultValue = "" },
                navArgument("referer") { type = NavType.StringType; defaultValue = "" },
                navArgument("title") { type = NavType.StringType; defaultValue = "" },
            ),
        ) { entry ->
            val url = entry.arguments?.getString("url") ?: ""
            val referer = entry.arguments?.getString("referer") ?: ""
            val title = entry.arguments?.getString("title") ?: ""
            ImageViewerScreen(
                url = url,
                referer = referer,
                title = title,
                onBack = { navController.popBackStack() },
            )
        }
    }

    DisclaimerDialog(
        isOpen = showTipsDialog,
        onDismiss = {
            showTipsDialog = false
            AppRepository.markTipsDialogShown(context)
        },
    )

    UpdateBottomSheet(
        isOpen = showUpdateDialog,
        onDismiss = { showUpdateDialog = false },
        latestVersion = updateVer,
        updateNote = updateNote,
        downloadUrl = updateDown,
    )
}

@Composable
private fun MainScaffold(
    homeState: HomeScreenState,
    onThemeChanged: (mode: Int, dynamic: Boolean, dynamicStyle: String, pureBlack: Boolean) -> Unit,
    onSearchMovie: (String) -> Unit,
    onNavigateToDetail: (DiscoverPage) -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToLocalVideos: () -> Unit,
    onNavigateToAboutMe: () -> Unit,
    onNavigateToSponsor: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onViewImage: (String, String, String) -> Unit = { _, _, _ -> },
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current

    val savedPageIndex by rememberSaveable { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(
        initialPage = savedPageIndex,
        pageCount = { AppDestinations.entries.size },
    )
    val mainPagerState = rememberMainPagerState(pagerState)
    val currentPageIndex = mainPagerState.selectedPage
    val currentDestination = AppDestinations.entries[currentPageIndex]

    LaunchedEffect(pagerState.currentPage) {
        mainPagerState.syncPage()
    }

    AppRepository.loadNavBarSettings(context)
    val navBarSettings by AppRepository.navBarSettings.collectAsStateWithLifecycle()
    val isFloating = navBarSettings.floating
    // 轻透磨砂 / 柔光玻璃依赖运行时着色器，Android 13 以下自动降级为默认材质
    val glassSupported = isRuntimeShaderSupported()
    val advancedMaterial = AppRepository.getAdvancedMaterial(context) && glassSupported
    val navEffect = if (glassSupported && isFloating) {
        NavBarEffect.fromIndex(navBarSettings.effect)
    } else {
        NavBarEffect.NONE
    }
    // 背板只记录自身绘制的内容，若页面没画背景就会模糊到透明黑，
    // 所以先铺一层不透明表面色再记录页面内容。
    // 背板同时服务两处玻璃：顶栏玻璃按钮（高级材质开启时）与悬浮玻璃底栏；
    // 停靠式默认导航栏下方没有内容（背板被底栏 padding 截断，不延伸到栏后），
    // 玻璃效果取不到栏后画面，会把内容底边糊成一层半透明色膜盖在内容上，
    // 因此停靠栏固定为纯色 + 分割线，不套玻璃。
    // 默认材质不采样背景，也就不必录制背板。
    val needBackdrop = advancedMaterial || (isFloating && navEffect != NavBarEffect.NONE)
    val backdrop = rememberGlassBackdrop(needBackdrop)
    // 主页顶栏按钮的玻璃材质由滚动状态驱动（miuix 标准随滚渐显）：
    // scrollBehavior == null 时 GlassTopAppBar 会判定「已滚动」，导致按钮未滚动也常显突兀。
    val scrollBehavior = MiuixScrollBehavior()
    // 切换主 tab 时重置滚动累计，避免上一 tab 的滚动状态使按钮保持浮现
    LaunchedEffect(currentPageIndex) {
        scrollBehavior.state.contentOffset = 0f
    }
    val navBarEntries = remember {
        AppDestinations.entries.map { NavBarEntry(it.label, it.icon, it.selectedIcon) }
    }
    // 悬浮底栏浮在内容之上，页面需要预留出等高的滚动空间（仿 iOS 栏体更高）
    val contentBottomPadding = if (isFloating) {
        floatingBarContentHeight(navEffect, backdrop != null)
    } else {
        0.dp
    }

    MiuixScaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppGlassTopAppBar(
                title = currentDestination.label,
                onBack = null,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                // 主页 tab：筛选头常驻、小标题常显；按钮玻璃材质随内容滚动浮现（miuix 标准）
                expandable = false,
                actions = {
                    TopBarIconButton(
                        onClick = { onSearchMovie("") },
                        icon = MiuixIcons.Glass.Search,
                        contentDescription = "搜索",
                    )
                    TopBarIconButton(
                        onClick = { onNavigateToSettings() },
                        icon = MiuixIcons.Glass.SettingsOutline,
                        contentDescription = "设置",
                    )
                },
            )
        },
        bottomBar = {
            if (!isFloating) {
                // 停靠式默认导航栏固定纯色，分割线可由设置隐藏。
                // 背板不延伸到停靠栏身后，这里套玻璃的话 blur 录制区外扩
                // 只能抓到内容底边，绘制时会把内容底部盖上一层模糊的半透明色膜。
                NavigationBar(
                    color = MiuixTheme.colorScheme.surface,
                    showDivider = !navBarSettings.hideDivider,
                ) {
                    AppDestinations.entries.forEachIndexed { index, dest ->
                        NavigationBarItem(
                            selected = dest == currentDestination,
                            onClick = { mainPagerState.selectPage(index) },
                            icon = if (dest == currentDestination) dest.selectedIcon else dest.icon,
                            label = dest.label,
                        )
                    }
                }
            }
        },
    ) { padding ->
        // 背板录制紧跟 fillMaxSize，位于任何 inset / padding 之前，
        // 否则横竖屏切换或安全区变化时顶栏模糊带会被裁窄并偏移。
        // 外层不消费 top：由各页面把 top 挪进滚动容器 contentPadding，内容真正穿过玻璃顶栏。
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                    .padding(
                        start = padding.calculateStartPadding(layoutDirection),
                        end = padding.calculateEndPadding(layoutDirection),
                        bottom = padding.calculateBottomPadding(),
                    ),
            ) {
                // 只有页面内容进入 backdrop，悬浮底栏放在外层，避免自采样。
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = false,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    when (AppDestinations.entries[page]) {
                        AppDestinations.HOME -> HomeScreen(
                            state = homeState,
                            onSearchMovie = onSearchMovie,
                            onViewImage = onViewImage,
                            contentBottomPadding = contentBottomPadding,
                            contentTopPadding = padding.calculateTopPadding(),
                            scrollBehavior = scrollBehavior,
                        )

                        AppDestinations.DISCOVER -> DiscoverScreen(
                            onNavigateToDetail = onNavigateToDetail,
                            contentBottomPadding = contentBottomPadding,
                            contentTopPadding = padding.calculateTopPadding(),
                            scrollBehavior = scrollBehavior,
                        )

                        AppDestinations.MINE -> MineScreen(
                            onNavigateToHistory = onNavigateToHistory,
                            onNavigateToLocalVideos = onNavigateToLocalVideos,
                            onNavigateToAboutMe = onNavigateToAboutMe,
                            onNavigateToSponsor = onNavigateToSponsor,
                            contentBottomPadding = contentBottomPadding,
                            contentTopPadding = padding.calculateTopPadding(),
                            scrollBehavior = scrollBehavior,
                        )
                    }
                }
            }
            if (isFloating) {
                GlassBottomBar(
                    entries = navBarEntries,
                    selectedIndex = currentPageIndex,
                    onSelect = { index -> mainPagerState.selectPage(index) },
                    effect = navEffect,
                    backdrop = backdrop,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}
