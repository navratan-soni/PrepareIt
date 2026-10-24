package com.navratan.prepareit.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.net.Uri
import com.navratan.prepareit.ai.AiGraph
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.ui.activity.ActivityScreen
import com.navratan.prepareit.ui.generation.GenerationViewModel
import com.navratan.prepareit.ui.generation.ResultsScreen
import com.navratan.prepareit.ui.home.HomeScreen
import com.navratan.prepareit.ui.model.ModelCheckScreen
import com.navratan.prepareit.ui.processing.ProcessingReviewScreen
import com.navratan.prepareit.ui.resources.AddResourceScreen
import com.navratan.prepareit.ui.resources.RecentResourcesScreen
import com.navratan.prepareit.ui.resources.ResourceDetailScreen
import com.navratan.prepareit.ui.saved.SavedDetailScreen
import com.navratan.prepareit.ui.theme.PrepTheme

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val BOTTOM_TABS = listOf(
    Tab(Destinations.HOME, "Home", Icons.Outlined.Home),
    Tab(Destinations.RESOURCES, "Recent", Icons.Outlined.AutoStories),
    Tab(Destinations.ACTIVITY, "Activity", Icons.Outlined.Insights),
    Tab(Destinations.MODEL_CHECK, "Config", Icons.Outlined.Tune),
)

@Composable
fun PrepareItApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BOTTOM_TABS.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) BottomBar(currentRoute) { navController.selectTab(it) }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.HOME,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260)) +
                    fadeIn(tween(220))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(260)) +
                    fadeOut(tween(220))
            },
            popEnterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(260)) +
                    fadeIn(tween(220))
            },
            popExitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(260)) +
                    fadeOut(tween(220))
            },
        ) {
            composable(Destinations.HOME) {
                HomeScreen(
                    onAddResource = { navController.navigate(Destinations.ADD_RESOURCE) },
                    onOpenResource = { id -> navController.navigate(Destinations.resourceDetailRoute(id)) },
                )
            }

            composable(Destinations.RESOURCES) {
                RecentResourcesScreen(
                    onAddResource = { navController.navigate(Destinations.ADD_RESOURCE) },
                    onOpenResource = { id -> navController.navigate(Destinations.resourceDetailRoute(id)) },
                )
            }

            composable(Destinations.ACTIVITY) {
                ActivityScreen()
            }

            composable(Destinations.MODEL_CHECK) {
                ModelCheckScreen()
            }

            composable(Destinations.ADD_RESOURCE) {
                AddResourceScreen(
                    onBack = { navController.popBackStack() },
                    onResourceCreated = { id ->
                        navController.navigate(Destinations.resourceDetailRoute(id)) {
                            popUpTo(Destinations.ADD_RESOURCE) { inclusive = true }
                        }
                    },
                )
            }

            composable(
                route = Destinations.RESOURCE_DETAIL,
                arguments = listOf(
                    navArgument(Destinations.ARG_RESOURCE_ID) { type = NavType.StringType },
                ),
            ) { entry ->
                val resourceId = entry.arguments
                    ?.getString(Destinations.ARG_RESOURCE_ID)?.toLongOrNull() ?: -1L
                val activity = LocalContext.current as ComponentActivity
                val generationViewModel: GenerationViewModel = viewModel(viewModelStoreOwner = activity)
                ResourceDetailScreen(
                    onBack = { navController.popBackStack() },
                    onGenerate = { type, uri, kind ->
                        generationViewModel.setResource(resourceId)
                        navController.navigate(Destinations.processingRoute(type, kind, uri))
                    },
                    onOpenSaved = { kind, id ->
                        navController.navigate(Destinations.savedDetailRoute(kind.name, id))
                    },
                )
            }

            composable(
                route = Destinations.PROCESSING,
                arguments = listOf(
                    navArgument(Destinations.ARG_TYPE) { type = NavType.StringType },
                    navArgument(Destinations.ARG_KIND) { type = NavType.StringType },
                    navArgument(Destinations.ARG_URI) { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val genType = GenerationType.fromName(
                    backStackEntry.arguments?.getString(Destinations.ARG_TYPE),
                )
                val activity = LocalContext.current as ComponentActivity
                val generationViewModel: GenerationViewModel = viewModel(viewModelStoreOwner = activity)
                val context = LocalContext.current

                if (AiGraph.useDirectMedia(context)) {
                    val kind = DocumentType.fromName(backStackEntry.arguments?.getString(Destinations.ARG_KIND))
                    val uri = Uri.parse(backStackEntry.arguments?.getString(Destinations.ARG_URI).orEmpty())
                    LaunchedEffect(Unit) {
                        generationViewModel.generateFromDocument(uri, kind, genType)
                        navController.navigate(Destinations.resultsRoute(genType)) {
                            popUpTo(Destinations.PROCESSING) { inclusive = true }
                        }
                    }
                } else {
                    ProcessingReviewScreen(
                        generationType = genType,
                        onBack = { navController.popBackStack() },
                        onGenerate = { text ->
                            generationViewModel.generate(text, genType)
                            navController.navigate(Destinations.resultsRoute(genType))
                        },
                    )
                }
            }

            composable(
                route = Destinations.RESULTS,
                arguments = listOf(
                    navArgument(Destinations.ARG_TYPE) { type = NavType.StringType },
                ),
            ) { backStackEntry ->
                val genType = GenerationType.fromName(
                    backStackEntry.arguments?.getString(Destinations.ARG_TYPE),
                )
                val activity = LocalContext.current as ComponentActivity
                val generationViewModel: GenerationViewModel = viewModel(viewModelStoreOwner = activity)
                ResultsScreen(
                    generationType = genType,
                    onBack = { navController.popBackStack() },
                    onFinish = { navController.goHome() },
                    viewModel = generationViewModel,
                )
            }

            composable(
                route = Destinations.SAVED_DETAIL,
                arguments = listOf(
                    navArgument(Destinations.ARG_KIND) { type = NavType.StringType },
                    navArgument(Destinations.ARG_ID) { type = NavType.StringType },
                ),
            ) {
                SavedDetailScreen(
                    onBack = { navController.popBackStack() },
                    onFinish = { navController.goHome() },
                )
            }
        }
    }
}

@Composable
private fun BottomBar(currentRoute: String?, onSelect: (String) -> Unit) {
    val colors = PrepTheme.colors
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        BOTTOM_TABS.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.coral,
                    selectedTextColor = colors.coral,
                    indicatorColor = colors.coral.copy(alpha = 0.14f),
                    unselectedIconColor = colors.muted,
                    unselectedTextColor = colors.muted,
                ),
            )
        }
    }
}

private fun NavHostController.selectTab(route: String) {
    navigate(route) {
        popUpTo(Destinations.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.goHome() {
    navigate(Destinations.HOME) {
        popUpTo(Destinations.HOME) { inclusive = true }
        launchSingleTop = true
    }
}
