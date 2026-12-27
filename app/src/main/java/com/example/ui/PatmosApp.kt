package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.BibleScreen
import com.example.ui.screens.CreatorDashboardScreen
import com.example.ui.screens.DetourScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.JourneyScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.OnboardingLoadingScreen
import com.example.ui.screens.SceneEditorScreen
import com.example.ui.screens.SceneScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VisualBibleScreen
import com.example.ui.theme.PatmosVisionTheme
import com.example.ui.theme.PatmosVisualConfig

private data class TopNavDest(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private object Routes {
    const val JOURNEY = "journey"
    const val MAP = "map"
    const val BIBLE = "bible"
    const val JOURNAL = "journal"
    const val CREATOR = "creator"
    const val SETTINGS = "settings"
    const val SCENE = "scene/{sceneId}"
    const val DETOUR = "detour/{detourId}"
    const val EDITOR = "editor/{sceneId}"
    const val VISUAL_BIBLE = "visual_bible"

    fun scene(id: Long) = "scene/$id"
    fun detour(id: Long) = "detour/$id"
    fun editor(id: Long) = "editor/$id"
}

private val topDestinations = listOf(
    TopNavDest(Routes.JOURNEY, "Journey", Icons.Filled.AutoAwesome, "nav_journey"),
    TopNavDest(Routes.MAP, "Map", Icons.Filled.Map, "nav_map"),
    TopNavDest(Routes.BIBLE, "Bible", Icons.AutoMirrored.Filled.MenuBook, "nav_bible"),
    TopNavDest(Routes.JOURNAL, "Notes", Icons.Filled.Bookmark, "nav_journal"),
    TopNavDest(Routes.CREATOR, "Creator", Icons.Filled.Edit, "nav_creator"),
    TopNavDest(Routes.SETTINGS, "Settings", Icons.Filled.Settings, "nav_settings")
)

@Composable
fun PatmosApp(viewModel: PatmosViewModel) {
    val initState by viewModel.initState.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val toast by viewModel.toastMessage.collectAsStateWithLifecycle()

    val visualConfig = PatmosVisualConfig(
        style = prefs.globalVisualStyle,
        highContrast = prefs.highContrast,
        reduceMotion = prefs.reduceMotion,
        animationsEnabled = prefs.animationsEnabled,
        fontScale = prefs.fontScale,
        ambientVisualsEnabled = prefs.ambientVisualsEnabled
    )

    PatmosVisionTheme(visualConfig = visualConfig) {
        if (!initState.isReady) {
            OnboardingLoadingScreen(
                state = initState,
                onRetry = { viewModel.startInitialization() }
            )
            return@PatmosVisionTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val isTopLevel = topDestinations.any { it.route == currentRoute }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(toast) {
            if (!toast.isNullOrBlank()) {
                snackbarHostState.showSnackbar(toast!!)
                viewModel.clearMessage()
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (isTopLevel && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (currentRoute != dest.route) {
                                            navController.navigate(dest.route) {
                                                popUpTo(Routes.JOURNEY) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = { Icon(dest.icon, dest.label, modifier = Modifier.size(21.dp)) },
                                    label = { Text(dest.label, fontSize = 10.sp, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevel && useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            topDestinations.forEach { dest ->
                                NavigationRailItem(
                                    selected = currentRoute == dest.route,
                                    onClick = {
                                        if (currentRoute != dest.route) {
                                            navController.navigate(dest.route) {
                                                popUpTo(Routes.JOURNEY) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = { Icon(dest.icon, dest.label) },
                                    label = { Text(dest.label, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(navController = navController, startDestination = Routes.JOURNEY) {
                            composable(Routes.JOURNEY) {
                                JourneyScreen(
                                    viewModel = viewModel,
                                    onOpenScene = { id -> navController.navigate(Routes.scene(id)) },
                                    onOpenMap = { navController.navigate(Routes.MAP) }
                                )
                            }
                            composable(Routes.MAP) {
                                MapScreen(
                                    viewModel = viewModel,
                                    onOpenScene = { id -> navController.navigate(Routes.scene(id)) },
                                    onOpenDetour = { id -> navController.navigate(Routes.detour(id)) }
                                )
                            }
                            composable(Routes.BIBLE) {
                                BibleScreen(
                                    viewModel = viewModel,
                                    onEditNewScene = { id -> navController.navigate(Routes.editor(id)) }
                                )
                            }
                            composable(Routes.JOURNAL) {
                                JournalScreen(
                                    viewModel = viewModel,
                                    onOpenScene = { id -> navController.navigate(Routes.scene(id)) },
                                    onOpenDetour = { id -> navController.navigate(Routes.detour(id)) }
                                )
                            }
                            composable(Routes.CREATOR) {
                                CreatorDashboardScreen(
                                    viewModel = viewModel,
                                    onEditScene = { id -> navController.navigate(Routes.editor(id)) },
                                    onPreviewScene = { id -> navController.navigate(Routes.scene(id)) },
                                    onOpenVisualBible = { navController.navigate(Routes.VISUAL_BIBLE) },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                                )
                            }
                            composable(Routes.SETTINGS) {
                                SettingsScreen(viewModel = viewModel)
                            }
                            composable(
                                route = Routes.SCENE,
                                arguments = listOf(navArgument("sceneId") { type = NavType.LongType })
                            ) { entry ->
                                val sid = entry.arguments?.getLong("sceneId") ?: return@composable
                                SceneScreen(
                                    sceneId = sid,
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack(Routes.JOURNEY, inclusive = false) },
                                    onOpenScene = { nextId ->
                                        navController.navigate(Routes.scene(nextId)) {
                                            popUpTo(Routes.SCENE) { inclusive = true }
                                        }
                                    },
                                    onOpenDetour = { detourId -> navController.navigate(Routes.detour(detourId)) },
                                    onOpenMap = { navController.navigate(Routes.MAP) }
                                )
                            }
                            composable(
                                route = Routes.DETOUR,
                                arguments = listOf(navArgument("detourId") { type = NavType.LongType })
                            ) { entry ->
                                val did = entry.arguments?.getLong("detourId") ?: return@composable
                                DetourScreen(
                                    detourId = did,
                                    viewModel = viewModel,
                                    onReturnToPatmos = { returnSceneId ->
                                        val popped = navController.popBackStack(Routes.SCENE, inclusive = false)
                                        if (!popped) {
                                            navController.navigate(Routes.scene(returnSceneId)) {
                                                popUpTo(Routes.JOURNEY) { inclusive = false }
                                            }
                                        }
                                    }
                                )
                            }
                            composable(
                                route = Routes.EDITOR,
                                arguments = listOf(navArgument("sceneId") { type = NavType.LongType })
                            ) { entry ->
                                val sid = entry.arguments?.getLong("sceneId") ?: return@composable
                                SceneEditorScreen(
                                    sceneId = sid,
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() },
                                    onPreview = { id -> navController.navigate(Routes.scene(id)) }
                                )
                            }
                            composable(Routes.VISUAL_BIBLE) {
                                VisualBibleScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
