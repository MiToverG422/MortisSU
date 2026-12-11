package me.weishu.kernelsu.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults.flingBehavior
import androidx.compose.foundation.pager.PagerDefaults.pageNestedScrollConnection
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import com.itos.coui.layout.Scaffold as CouiScaffold
import me.weishu.kernelsu.ui.component.bottombar.BottomBar
import me.weishu.kernelsu.ui.component.bottombar.BottomBarDestination
import me.weishu.kernelsu.ui.component.bottombar.LocalBottomBarDestinations
import me.weishu.kernelsu.ui.component.bottombar.MainPagerState
import me.weishu.kernelsu.ui.component.bottombar.NavigationBadgeState
import me.weishu.kernelsu.ui.component.bottombar.NavigationRailMaterial
import me.weishu.kernelsu.ui.component.bottombar.NavigationRailCoui
import me.weishu.kernelsu.ui.component.bottombar.NavigationRailMiuix
import me.weishu.kernelsu.ui.component.bottombar.rememberMainPagerState
import me.weishu.kernelsu.ui.component.bottombar.rememberMiuixNavigationRailState
import me.weishu.kernelsu.ui.component.bottombar.useNavigationRail
import me.weishu.kernelsu.ui.component.dialog.GlassModalFocusHost
import me.weishu.kernelsu.ui.component.miuix.GlassMenuHost
import me.weishu.kernelsu.ui.component.miuix.GlassSearchRoute
import me.weishu.kernelsu.ui.navigation3.CouiNavigationHost
import me.weishu.kernelsu.ui.navigation3.IntentDispatcher
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Navigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.navigation3.rememberNavigator
import me.weishu.kernelsu.ui.screen.about.AboutScreen
import me.weishu.kernelsu.ui.screen.appprofile.AppProfileScreen
import me.weishu.kernelsu.ui.screen.colorpalette.ColorPaletteScreen
import me.weishu.kernelsu.ui.screen.executemoduleaction.ExecuteModuleActionScreen
import me.weishu.kernelsu.ui.screen.flash.FlashIt
import me.weishu.kernelsu.ui.screen.flash.FlashScreen
import me.weishu.kernelsu.ui.screen.home.HomePager
import me.weishu.kernelsu.ui.screen.install.InstallScreen
import me.weishu.kernelsu.ui.screen.kpm.KpmPager
import me.weishu.kernelsu.ui.screen.module.ModulePager
import me.weishu.kernelsu.ui.screen.modulerepo.ModuleRepoDetailScreen
import me.weishu.kernelsu.ui.screen.modulerepo.ModuleRepoScreen
import me.weishu.kernelsu.ui.screen.scriptrun.ScriptRunScreen
import me.weishu.kernelsu.ui.screen.settings.SettingPager
import me.weishu.kernelsu.ui.screen.settings.SettingsDetailScreen
import me.weishu.kernelsu.ui.screen.sulog.SulogScreen
import me.weishu.kernelsu.ui.screen.superuser.SuperUserPager
import me.weishu.kernelsu.ui.screen.template.AppProfileTemplateScreen
import me.weishu.kernelsu.ui.screen.templateeditor.TemplateEditorScreen
import me.weishu.kernelsu.ui.theme.KernelSUTheme
import me.weishu.kernelsu.ui.theme.LocalClassicUi
import me.weishu.kernelsu.ui.theme.LocalColorMode
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBar
import me.weishu.kernelsu.ui.theme.LocalEnableFloatingBottomBarBlur
import me.weishu.kernelsu.ui.theme.LocalEnableMaterialFloatingBottomBar
import me.weishu.kernelsu.ui.theme.LocalEnableNavigationBadge
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.util.KPM_UI_ENABLED
import me.weishu.kernelsu.ui.util.KpmStatus
import me.weishu.kernelsu.ui.util.LocalPageBackdrop
import me.weishu.kernelsu.ui.util.getSuperuserCount
import me.weishu.kernelsu.ui.util.LocalScrollAnimation
import me.weishu.kernelsu.ui.util.LocalShowSwitchIcon
import me.weishu.kernelsu.ui.util.install
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.util.rememberContentReady
import me.weishu.kernelsu.ui.viewmodel.HomeViewModel
import me.weishu.kernelsu.ui.viewmodel.MainActivityViewModel
import me.weishu.kernelsu.ui.viewmodel.ModuleViewModel
import me.weishu.kernelsu.ui.viewmodel.SuperUserViewModel
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerGestureNestedScrollConnection
import top.yukonga.miuix.kmp.utils.PagerInterceptionMode
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.pagerGestureOverride

open class MainActivity : ComponentActivity() {

    private val intentChannel = Channel<Intent>(capacity = Channel.BUFFERED)
    private var contentReady = false
    private var splashStartedAt = 0L
    private val splashAnimationDurationMs = 500L


    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashStartedAt = SystemClock.uptimeMillis()
        super.onCreate(savedInstanceState)
        splashScreen.setKeepOnScreenCondition {
            !contentReady || SystemClock.uptimeMillis() - splashStartedAt < splashAnimationDurationMs
        }

        val isManager = Natives.isManager
        if (isManager && Natives.kernelUAPIVersion == Natives.managerUAPIVersion) install()

        if (savedInstanceState == null) intent?.let { intentChannel.trySend(it) }

        setContent {
            val viewModel = viewModel<MainActivityViewModel>()
            val superUserViewModel = viewModel<SuperUserViewModel>()
            val moduleViewModel = viewModel<ModuleViewModel>()
            val homeViewModel = viewModel<HomeViewModel>()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val selectedMainPage by viewModel.selectedMainPage.collectAsStateWithLifecycle()
            val kpmActive by remember(homeViewModel) {
                homeViewModel.componentVersions
                    .map { it?.corePatch?.status == KpmStatus.Active }
                    .distinctUntilChanged()
            }.collectAsStateWithLifecycle(
                initialValue = homeViewModel.componentVersions.value?.corePatch?.status == KpmStatus.Active,
            )
            val destinations = remember(kpmActive) {
                BottomBarDestination.entries.filter {
                    it != BottomBarDestination.Kpm || (KPM_UI_ENABLED && kpmActive)
                }
            }
            val appSettings = uiState.appSettings
            val uiMode = uiState.uiMode
            val darkMode = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && isSystemInDarkTheme())

            LifecycleResumeEffect(homeViewModel) {
                homeViewModel.refreshComponentVersions()
                onPauseOrDispose {}
            }

            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkMode },
                )
                window.isNavigationBarContrastEnforced = false
                onDispose { }
            }

            val navigator = rememberNavigator(Route.Main)
            val context = LocalContext.current
            val uriHandler = LocalUriHandler.current
            val systemDensity = LocalDensity.current
            val density = remember(systemDensity, uiState.pageScale) {
                Density(systemDensity.density * uiState.pageScale, systemDensity.fontScale)
            }

            CompositionLocalProvider(
                LocalUriHandler provides object : UriHandler {
                    override fun openUri(uri: String) {
                        try {
                            uriHandler.openUri(uri)
                        } catch (_: IllegalArgumentException) {
                            Toast.makeText(context, R.string.external_link_open_failed, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                LocalNavigator provides navigator,
                LocalBottomBarDestinations provides destinations,
                LocalDensity provides density,
                LocalColorMode provides appSettings.colorMode.value,
                LocalEnableBlur provides uiState.enableBlur,
                LocalEnableFloatingBottomBar provides uiState.enableFloatingBottomBar,
                LocalEnableFloatingBottomBarBlur provides uiState.enableFloatingBottomBarBlur,
                LocalEnableMaterialFloatingBottomBar provides uiState.enableMaterialFloatingBottomBar,
                LocalEnableNavigationBadge provides uiState.enableNavigationBadge,
                LocalModuleDescriptionMaxLines provides uiState.moduleDescriptionMaxLines,
                LocalUiMode provides uiMode,
                LocalShowSwitchIcon provides appSettings.showSwitchIcon,
                LocalScrollAnimation provides appSettings.scrollAnimation,
                LocalClassicUi provides appSettings.classicUi
            ) {
                KernelSUTheme(appSettings = appSettings, uiMode = uiMode) {
                    val swipeDismiss = if (uiState.enableSwipeDismiss) {
                        if (LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl) {
                            NavSwipeDirection.RightToLeft
                        } else {
                            NavSwipeDirection.LeftToRight
                        }
                    } else {
                        NavSwipeDirection.None
                    }
                    val flashRoute = navigator.current() as? Route.Flash
                    var flashBackEnabled by remember(flashRoute) { mutableStateOf(false) }
                    val scriptRunRoute = navigator.current() as? Route.ScriptRun
                    var scriptRunBackEnabled by remember(scriptRunRoute) { mutableStateOf(true) }
                    val canGoBack = (flashRoute == null || flashBackEnabled) && (scriptRunRoute == null || scriptRunBackEnabled)
                    val onRouteBack = {
                        val top = navigator.current()
                        if (canGoBack) {
                            if (top is Route.TemplateEditor && !top.readOnly) navigator.setResult("template_edit", true)
                            else navigator.pop()
                        }
                    }
                    val routeContent: @Composable (Route) -> Unit = { route ->
                        val body: @Composable () -> Unit = {
                            when (route) {
                                Route.Main, Route.Home, Route.SuperUser, Route.Module, Route.Settings -> MainScreen(
                                    initialPage = selectedMainPage,
                                    homeViewModel = homeViewModel,
                                    moduleViewModel = moduleViewModel,
                                    pagerInterceptionMode = uiState.pagerInterceptionMode,
                                    onPageChanged = viewModel::setSelectedMainPage,
                                )
                                Route.About -> AboutScreen()
                                Route.Sulog -> SulogScreen()
                                Route.ColorPalette -> ColorPaletteScreen()
                                is Route.SettingsDetail -> SettingsDetailScreen(route.section)
                                Route.AppProfileTemplate -> AppProfileTemplateScreen()
                                is Route.TemplateEditor -> TemplateEditorScreen(route.template, route.readOnly)
                                is Route.AppProfile -> AppProfileScreen(route.uid)
                                Route.ModuleRepo -> ModuleRepoScreen(moduleViewModel)
                                is Route.ModuleRepoDetail -> ModuleRepoDetailScreen(route.module, moduleViewModel)
                                is Route.Install -> InstallScreen(openKpm = route.openKpm)
                                is Route.Flash -> {
                                    if (!KPM_UI_ENABLED && route.flashIt is FlashIt.PatchKpm) {
                                        LaunchedEffect(route) {
                                            if (navigator.current() == route) navigator.pop()
                                        }
                                    } else {
                                        FlashScreen(
                                            route.flashIt,
                                            onBackEnabledChange = { if (navigator.current() == route) flashBackEnabled = it },
                                            onModuleFlashFinished = {
                                                moduleViewModel.markNeedRefresh()
                                                moduleViewModel.fetchModuleList()
                                            },
                                        )
                                    }
                                }
                                is Route.ExecuteModuleAction -> ExecuteModuleActionScreen(route.moduleId, route.fromShortcut)
                                is Route.ScriptRun -> ScriptRunScreen(
                                    route.arg,
                                    onBackEnabledChange = { if (navigator.current() == route) scriptRunBackEnabled = it },
                                )
                            }
                        }
                        if (uiMode == UiMode.Miuix && (route == Route.Main || route == Route.Home || route == Route.SuperUser ||
                                route == Route.Module || route == Route.Settings || route == Route.Sulog || route == Route.ModuleRepo)) {
                            GlassSearchRoute(active = navigator.current() == route, content = body)
                        } else {
                            body()
                        }
                    }
                    val navDisplay = @Composable {
                        NavDisplay(
                            backStack = navigator.backStack,
                            effects = NavDisplayEffects(cornerClipRadius = rememberNavSystemCornerRadius()),
                            onBack = onRouteBack,
                        ) {
                            entry<Route.Main>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.Home>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.SuperUser>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.Module>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.Settings>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.About>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.Sulog>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.ColorPalette>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.SettingsDetail>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.AppProfileTemplate>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.TemplateEditor>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.AppProfile>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.ModuleRepo>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.ModuleRepoDetail>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.Install>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.Flash>(swipeDismiss = if (flashBackEnabled) swipeDismiss else NavSwipeDirection.None, content = routeContent)
                            entry<Route.ExecuteModuleAction>(swipeDismiss = swipeDismiss, content = routeContent)
                            entry<Route.ScriptRun>(swipeDismiss = if (scriptRunBackEnabled) swipeDismiss else NavSwipeDirection.None, content = routeContent)
                        }
                    }

                    when (uiMode) {
                        UiMode.Coui -> {
                            IntentDispatcher(intentChannel = intentChannel)
                            CouiNavigationHost(
                                routes = navigator.backStack.map { it as Route },
                                canGoBack = canGoBack,
                                swipeDismiss = uiState.enableSwipeDismiss,
                                onBack = onRouteBack,
                                content = routeContent,
                            )
                        }
                        UiMode.Material -> androidx.compose.material3.Scaffold(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            IntentDispatcher(intentChannel = intentChannel)
                            navDisplay()
                        }

                        UiMode.Miuix -> {
                            val pageBackdrop = rememberBlurBackdrop(uiState.enableBlur)
                            Scaffold {
                                CompositionLocalProvider(LocalPageBackdrop provides pageBackdrop) {
                                    GlassModalFocusHost(activeDestination = navigator.current()) {
                                        IntentDispatcher(intentChannel = intentChannel)
                                        GlassMenuHost {
                                            Box(Modifier.then(if (pageBackdrop != null) Modifier.layerBackdrop(pageBackdrop) else Modifier)) {
                                                navDisplay()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    SideEffect { contentReady = true }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intentChannel.trySend(intent)
    }
}

val LocalMainPagerState = staticCompositionLocalOf<MainPagerState> { error("LocalMainPagerState not provided") }

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
private fun MainScreen(
    initialPage: Int = 0,
    homeViewModel: HomeViewModel,
    moduleViewModel: ModuleViewModel,
    pagerInterceptionMode: Int = PagerInterceptionMode.CrossAxis.ordinal,
    onPageChanged: (Int) -> Unit = {},
) {
    val navController = LocalNavigator.current
    val enableBlur = LocalEnableBlur.current
    val enableFloatingBottomBar = LocalEnableFloatingBottomBar.current
    val enableFloatingBottomBarBlur = LocalEnableFloatingBottomBarBlur.current
    val uiMode = LocalUiMode.current
    val useNavigationRail = useNavigationRail(enableFloatingBottomBar && uiMode != UiMode.Coui)
    val isFullFeatured = Natives.isFullFeatured()
    val glassRailState = if (useNavigationRail && uiMode == UiMode.Miuix && isFullFeatured) {
        rememberMiuixNavigationRailState()
    } else {
        null
    }
    val scrollAnimation = LocalScrollAnimation.current
    val destinations = LocalBottomBarDestinations.current
    val initialIndex = destinations.indexOfFirst { it.ordinal == initialPage }.coerceAtLeast(0)
    val mainPagerState = key(destinations) {
        val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { destinations.size })
        rememberMainPagerState(
            pagerState = pagerState,
            initialPage = initialIndex,
            animatePageChanges = { glassRailState?.let { !it.expanded } ?: !useNavigationRail },
        )
    }
    mainPagerState.usePager = scrollAnimation
    // Pager interception is only available while the scrollable pager is enabled.
    val pagerMode = if (scrollAnimation) {
        PagerInterceptionMode.entries.getOrElse(pagerInterceptionMode) {
            PagerInterceptionMode.Native
        }
    } else {
        PagerInterceptionMode.Native
    }
    val interceptPagerGestures = pagerMode == PagerInterceptionMode.CrossAxis
    var userScrollEnabled by remember(isFullFeatured) { mutableStateOf(isFullFeatured) }

    val enableNavigationBadge = LocalEnableNavigationBadge.current
    val badgeEnabled = enableNavigationBadge && isFullFeatured
    val moduleUiState by moduleViewModel.uiState.collectAsStateWithLifecycle()

    val superUserViewModel = viewModel<SuperUserViewModel>()
    val grantedUidCount by remember(superUserViewModel) {
        superUserViewModel.uiState
            .map { state -> state.groupedApps.count { it.anyAllowSu } }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(0)

    LifecycleResumeEffect(isFullFeatured, moduleViewModel) {
        if (isFullFeatured) {
            val state = moduleViewModel.uiState.value
            if (!state.hasLoaded && !state.isRefreshing) {
                moduleViewModel.fetchModuleList()
            }
        }
        onPauseOrDispose {}
    }

    LaunchedEffect(isFullFeatured, superUserViewModel) {
        if (isFullFeatured) {
            val state = superUserViewModel.uiState.value
            if (!state.hasLoaded && !state.isRefreshing) {
                superUserViewModel.initializePreferences()
                superUserViewModel.loadAppList()
            }
        }
    }

    // Loading the app list just for a badge is too expensive; read the kernel allowlist instead.
    var superuserCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(badgeEnabled, grantedUidCount) {
        superuserCount = if (badgeEnabled) withContext(Dispatchers.IO) { getSuperuserCount() } else 0
    }

    val navigationBadge = if (badgeEnabled) {
        NavigationBadgeState(
            superuserCount = superuserCount,
            moduleEnabledCount = moduleUiState.modules.count { it.enabled },
            moduleUpdatableCount = moduleUiState.updateInfo.count { it.value.downloadUrl.isNotBlank() },
        )
    } else {
        NavigationBadgeState()
    }
    val surfaceColor = when (uiMode) {
        UiMode.Material -> MaterialTheme.colorScheme.surface
        UiMode.Coui -> com.itos.coui.theme.CouiTheme.colorScheme.surface
        UiMode.Miuix -> MiuixTheme.colorScheme.surface
    }
    val blurBackdrop = rememberBlurBackdrop(uiMode == UiMode.Miuix && enableBlur && !useNavigationRail && !enableFloatingBottomBar)

    val backdrop = rememberLayerBackdrop {
        drawRect(surfaceColor)
        drawContent()
    }

    val settledPage = mainPagerState.pagerState.settledPage
    val currentPage = mainPagerState.pagerState.currentPage
    LaunchedEffect(mainPagerState, currentPage) {
        mainPagerState.syncPage()
    }

    LaunchedEffect(mainPagerState, mainPagerState.selectedPage) {
        onPageChanged(destinations[mainPagerState.selectedPage].ordinal)
    }

    MainScreenBackHandler(mainPagerState, navController)

    CompositionLocalProvider(
        LocalMainPagerState provides mainPagerState
    ) {
        val contentReady = rememberContentReady()
        val pagerFlingBehavior = flingBehavior(
            state = mainPagerState.pagerState,
            snapAnimationSpec = PagerNavigationSpringSpec,
        )
        val pagerContent = @Composable { bottomInnerPadding: Dp ->

            val mainModifier = Modifier
                .then(if (enableFloatingBottomBar && enableFloatingBottomBarBlur) Modifier.layerBackdrop(backdrop) else Modifier)

            Box(modifier = if (blurBackdrop != null) Modifier.layerBackdrop(blurBackdrop) else Modifier) {
                if (scrollAnimation) {
                    HorizontalPager(
                        modifier = Modifier
                            .then(if (uiMode == UiMode.Miuix) Modifier.focusRestorer() else Modifier)
                            .pagerGestureOverride(
                                pagerState = mainPagerState.pagerState,
                                flingBehavior = pagerFlingBehavior,
                                mode = pagerMode,
                                enabled = userScrollEnabled,
                            )
                            .then(if (enableFloatingBottomBar && enableFloatingBottomBarBlur) Modifier.layerBackdrop(backdrop) else Modifier),
                        state = mainPagerState.pagerState,
                        key = { destinations[it] },
                        beyondViewportPageCount = if (contentReady) destinations.size - 1 else 0,
                        overscrollEffect = null,
                        userScrollEnabled = userScrollEnabled && !interceptPagerGestures,
                        pageNestedScrollConnection = if (interceptPagerGestures) {
                            PagerGestureNestedScrollConnection
                        } else {
                            pageNestedScrollConnection(
                                state = mainPagerState.pagerState,
                                orientation = androidx.compose.foundation.gestures.Orientation.Horizontal,
                            )
                        },
                        flingBehavior = pagerFlingBehavior,
                    ) { page ->
                        val isCurrentPage = page == settledPage
                        MainPage(
                            destination = destinations[page],
                            navigator = navController,
                            bottomInnerPadding = bottomInnerPadding,
                            homeViewModel = homeViewModel,
                            moduleViewModel = moduleViewModel,
                            isCurrentPage = isCurrentPage,
                            contentReady = contentReady,
                        )
                    }
                } else {
                    key(destinations) {
                        AnimatedContent(
                            modifier = mainModifier,
                            targetState = destinations[mainPagerState.selectedPage],
                            transitionSpec = {
                                fadeIn(tween(340)) togetherWith fadeOut(tween(340))
                            },
                            label = "MainScreenTransition"
                        ) { destination ->
                            MainPage(destination, navController, bottomInnerPadding, homeViewModel, moduleViewModel)
                        }
                    }
                }
            }
        }

        if (useNavigationRail) {
            val startInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Start)
            val navBarBottomPadding = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

            when (uiMode) {
                UiMode.Coui -> Row {
                    NavigationRailCoui(navigationBadge)
                    Box(Modifier.weight(1f).consumeWindowInsets(startInsets)) { pagerContent(navBarBottomPadding) }
                }
                UiMode.Material -> androidx.compose.material3.Scaffold(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row {
                        NavigationRailMaterial(navigationBadge)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(startInsets)
                        ) {
                            pagerContent(navBarBottomPadding)
                        }
                    }
                }

                UiMode.Miuix -> Scaffold(popupHost = {}) { _ ->
                    if (glassRailState != null) {
                        NavigationRailMiuix(navigationBadge, glassRailState) { pagerContent(navBarBottomPadding) }
                    } else {
                        pagerContent(navBarBottomPadding)
                    }
                }
            }
        } else {
            val bottomBar = @Composable {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BottomBar(
                        blurBackdrop = blurBackdrop,
                        backdrop = backdrop,
                        navigationBadge = navigationBadge,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }

            when (uiMode) {
                UiMode.Coui -> CouiScaffold(bottomBar = bottomBar) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding())
                }

                UiMode.Material -> androidx.compose.material3.Scaffold(
                    bottomBar = bottomBar,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding())
                }

                UiMode.Miuix -> Scaffold(bottomBar = bottomBar, popupHost = {}) { innerPadding ->
                    pagerContent(innerPadding.calculateBottomPadding())
                }
            }
        }
    }
}

@Composable
private fun MainPage(
    destination: BottomBarDestination,
    navigator: Navigator,
    bottomInnerPadding: Dp,
    homeViewModel: HomeViewModel,
    moduleViewModel: ModuleViewModel,
    isCurrentPage: Boolean = true,
    contentReady: Boolean = true,
) {
    if (!contentReady && !isCurrentPage) return

    when (destination) {
        BottomBarDestination.Home -> HomePager(navigator, bottomInnerPadding, homeViewModel, isCurrentPage)
        BottomBarDestination.Kpm -> KpmPager(bottomInnerPadding, isCurrentPage)
        BottomBarDestination.SuperUser -> SuperUserPager(navigator, bottomInnerPadding, isCurrentPage)
        BottomBarDestination.Module -> ModulePager(bottomInnerPadding, isCurrentPage, moduleViewModel)
        BottomBarDestination.Setting -> SettingPager(navigator, bottomInnerPadding, isCurrentPage)
    }
}
@Composable
private fun MainScreenBackHandler(
    mainState: MainPagerState,
    navController: Navigator,
) {
    val isPagerBackHandlerEnabled by remember {
        derivedStateOf {
            navController.current() is Route.Main && navController.backStackSize() == 1 && mainState.selectedPage != 0
        }
    }

    val navEventState = rememberNavigationEventState(NavigationEventInfo.None)

    NavigationBackHandler(
        state = navEventState,
        isBackEnabled = isPagerBackHandlerEnabled,
        onBackCompleted = {
            mainState.animateToPage(0)
        }
    )
}
