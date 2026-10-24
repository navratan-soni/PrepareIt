package com.navratan.prepareit.ui

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.net.Uri
import com.navratan.prepareit.ai.AiGraph
import com.navratan.prepareit.data.extract.DocumentType
import com.navratan.prepareit.ui.generation.GenerationViewModel
import com.navratan.prepareit.ui.generation.ResultsScreen
import com.navratan.prepareit.ui.home.HomeScreen
import com.navratan.prepareit.ui.importdoc.ImportScreen
import com.navratan.prepareit.ui.model.ModelCheckScreen
import com.navratan.prepareit.ui.processing.ProcessingReviewScreen
import com.navratan.prepareit.ui.saved.SavedDetailScreen

@Composable
fun StudyMindApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.HOME,
        modifier = modifier,
        // Light cross-fade transitions — avoids the jitter of the default slide animations
        // when moving between these screens (including on back / predictive back).
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) },
    ) {
        composable(Destinations.HOME) {
            HomeScreen(
                onGenerate = { type -> navController.navigate(Destinations.importRoute(type)) },
                onOpenModelCheck = { navController.navigate(Destinations.MODEL_CHECK) },
                onOpenSaved = { kind, id ->
                    navController.navigate(Destinations.savedDetailRoute(kind.name, id))
                },
            )
        }

        composable(
            route = Destinations.IMPORT,
            arguments = listOf(
                navArgument(Destinations.IMPORT_ARG_TYPE) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val type = GenerationType.fromName(
                backStackEntry.arguments?.getString(Destinations.IMPORT_ARG_TYPE),
            )
            ImportScreen(
                generationType = type,
                onBack = { navController.popBackStack() },
                onContinue = { uri, kind ->
                    navController.navigate(Destinations.processingRoute(type, kind, uri))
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
                // Direct path: skip on-device extraction/review and send the raw document to the
                // multimodal model, then hand off to the results screen (which shows progress).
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
                viewModel = generationViewModel,
            )
        }

        composable(Destinations.MODEL_CHECK) {
            ModelCheckScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Destinations.SAVED_DETAIL,
            arguments = listOf(
                navArgument(Destinations.ARG_KIND) { type = NavType.StringType },
                navArgument(Destinations.ARG_ID) { type = NavType.StringType },
            ),
        ) {
            SavedDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
