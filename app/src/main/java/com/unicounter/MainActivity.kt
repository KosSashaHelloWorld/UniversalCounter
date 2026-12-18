package com.unicounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.unicounter.data.UniCounterDatabase
import com.unicounter.data.UniCounterRepository
import com.unicounter.ui.CounterEditorScreen
import com.unicounter.ui.ProjectDetailsScreen
import com.unicounter.ui.ProjectsScreen
import com.unicounter.ui.UniCounterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = UniCounterDatabase.create(this)
        val repository = UniCounterRepository(database.dao())
        val viewModel = ViewModelProvider(
            this,
            AppViewModel.factory(repository),
        )[AppViewModel::class.java]

        setContent {
            UniCounterTheme {
                val navController = rememberNavController()
                val projects by viewModel.projects.collectAsState(initial = emptyList())
                val soundPlayer = remember { SoundPlayer() }

                DisposableEffect(Unit) {
                    onDispose { soundPlayer.release() }
                }
                LaunchedEffect(viewModel) {
                    viewModel.soundEvents.collect(soundPlayer::play)
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = "projects",
                        enterTransition = {
                            slideInHorizontally(initialOffsetX = { it / 4 }) + fadeIn()
                        },
                        exitTransition = { fadeOut() },
                        popEnterTransition = { fadeIn() },
                        popExitTransition = {
                            slideOutHorizontally(targetOffsetX = { it / 4 }) + fadeOut()
                        },
                    ) {
                        composable("projects") {
                            ProjectsScreen(
                                projects = projects,
                                onOpenProject = { navController.navigate("project/$it") },
                                onSaveProject = viewModel::saveProject,
                                onDeleteProject = viewModel::deleteProject,
                            )
                        }
                        composable(
                            route = "project/{projectId}",
                            arguments = listOf(navArgument("projectId") { type = NavType.LongType }),
                        ) { entry ->
                            val projectId = entry.arguments?.getLong("projectId") ?: return@composable
                            ProjectDetailsScreen(
                                projectId = projectId,
                                viewModel = viewModel,
                                onBack = navController::popBackStack,
                                onAddCounter = {
                                    navController.navigate("project/$projectId/counter?counterId=-1")
                                },
                                onEditCounter = { counterId ->
                                    navController.navigate(
                                        "project/$projectId/counter?counterId=$counterId",
                                    )
                                },
                            )
                        }
                        composable(
                            route = "project/{projectId}/counter?counterId={counterId}",
                            arguments = listOf(
                                navArgument("projectId") { type = NavType.LongType },
                                navArgument("counterId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                },
                            ),
                        ) { entry ->
                            val projectId = entry.arguments?.getLong("projectId") ?: return@composable
                            val counterId = entry.arguments?.getLong("counterId") ?: -1L
                            CounterEditorScreen(
                                projectId = projectId,
                                counterId = counterId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
