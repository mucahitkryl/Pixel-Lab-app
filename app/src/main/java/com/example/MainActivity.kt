package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CurriculumRepository
import com.example.data.ProgressRepository
import com.example.data.UserProgress
import com.example.ui.curriculum.ChapterDetailScreen
import com.example.ui.curriculum.CurriculumScreen
import com.example.ui.lab.LabScreen
import com.example.ui.lab.LabViewModel
import com.example.ui.matrix.MatrixStudioScreen
import com.example.ui.quiz.QuizScreen
import com.example.ui.theme.PikselLabTheme
import kotlinx.coroutines.launch

private const val ROUTE_CURRICULUM = "curriculum"
private const val ROUTE_CHAPTER_DETAIL = "chapter/{chapterId}"
private const val ROUTE_LAB = "lab"
private const val ROUTE_MATRIX = "matrix"
private const val ROUTE_QUIZ = "quiz"

private data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topNavItems = listOf(
    TopNavItem(ROUTE_CURRICULUM, R.string.nav_curriculum, Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    TopNavItem(ROUTE_LAB, R.string.nav_lab, Icons.Filled.Science, Icons.Outlined.Science),
    TopNavItem(ROUTE_MATRIX, R.string.nav_matrix, Icons.Filled.GridOn, Icons.Outlined.GridOn),
    TopNavItem(ROUTE_QUIZ, R.string.nav_quiz, Icons.Filled.Quiz, Icons.Outlined.Quiz)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PikselLabTheme {
                PikselLabApp()
            }
        }
    }
}

@Composable
fun PikselLabApp() {
    val context = LocalContext.current
    val progressRepo = remember(context) { ProgressRepository(context.applicationContext) }
    val progress by progressRepo.progressFlow.collectAsStateWithLifecycle(initialValue = UserProgress())
    val coroutineScope = rememberCoroutineScope()

    val labViewModel: LabViewModel = viewModel()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CURRICULUM

    val isDetailRoute = currentRoute.startsWith("chapter/")

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail && !isDetailRoute) {
                    NavigationBar {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag("nav_${item.route}")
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
                if (useNavRail && !isDetailRoute) {
                    NavigationRail {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag("rail_${item.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_CURRICULUM
                    ) {
                        composable(ROUTE_CURRICULUM) {
                            CurriculumScreen(
                                progress = progress,
                                onChapterClick = { chapter ->
                                    navController.navigate("chapter/${chapter.id}")
                                },
                                onOpenLab = { navigateTopLevel(ROUTE_LAB) },
                                onOpenMatrix = { navigateTopLevel(ROUTE_MATRIX) }
                            )
                        }

                        composable(
                            route = ROUTE_CHAPTER_DETAIL,
                            arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
                        ) { entry ->
                            val chapterId = entry.arguments?.getString("chapterId").orEmpty()
                            val chapter = CurriculumRepository.getChapterById(chapterId)
                                ?: CurriculumRepository.chapters.first()
                            ChapterDetailScreen(
                                chapter = chapter,
                                isCompleted = chapter.id in progress.completedChapters,
                                onBack = { navController.popBackStack() },
                                onToggleComplete = {
                                    coroutineScope.launch {
                                        progressRepo.toggleChapterCompleted(chapter.id)
                                    }
                                },
                                onLaunchInLab = {
                                    labViewModel.launchPreset(
                                        operation = chapter.recommendedOperation,
                                        sampleId = chapter.recommendedSampleId
                                    )
                                    navigateTopLevel(ROUTE_LAB)
                                }
                            )
                        }

                        composable(ROUTE_LAB) {
                            LabScreen(viewModel = labViewModel)
                        }

                        composable(ROUTE_MATRIX) {
                            MatrixStudioScreen()
                        }

                        composable(ROUTE_QUIZ) {
                            QuizScreen(
                                progress = progress,
                                onQuizCompleted = { correctIds, percent ->
                                    coroutineScope.launch {
                                        progressRepo.recordQuizResult(correctIds, percent)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
