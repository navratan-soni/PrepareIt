package com.navratan.prepareit.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.navratan.prepareit.ui.home.HomeScreen
import com.navratan.prepareit.ui.importdoc.ImportScreen
import com.navratan.prepareit.ui.model.ModelCheckScreen
import com.navratan.prepareit.ui.processing.ProcessingReviewScreen

@Composable
fun StudyMindApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.HOME,
        modifier = modifier,
    ) {
        composable(Destinations.HOME) {
            HomeScreen(
                onGenerate = { type -> navController.navigate(Destinations.importRoute(type)) },
                onOpenModelCheck = { navController.navigate(Destinations.MODEL_CHECK) },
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
            ProcessingReviewScreen(
                generationType = genType,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Destinations.MODEL_CHECK) {
            ModelCheckScreen(onBack = { navController.popBackStack() })
        }
    }
}
