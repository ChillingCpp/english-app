package com.englishapp.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.englishapp.di.AppContainer
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.AppViewModelFactory
import com.englishapp.presentation.home.HomeViewModel
import com.englishapp.presentation.review.ReviewViewModel
import com.englishapp.presentation.search.SearchViewModel
import com.englishapp.presentation.study.StudyBrowseViewModel
import com.englishapp.presentation.word.WordDetailViewModel

private object Routes {
    const val HOME = "home"
    const val SEARCH = "search"

    /** `word` is URI-encoded because headwords may contain spaces or punctuation. */
    const val WORD = "word/{word}?name={name}"
    fun word(word: String): String = "word/${Uri.encode(word)}?name=${Uri.encode(word)}"

    const val REVIEW = "review/{type}"
    fun review(type: ReviewType): String = "review/${type.wire}"

    const val LEVELS = "levels/{contextId}?name={name}&mode={mode}"
    fun levels(contextId: Long, name: String, mode: StudyMode): String =
        "levels/$contextId?name=${Uri.encode(name)}&mode=${mode.name}"

    const val LESSONS = "lessons/{contextId}/{cefr}?name={name}&mode={mode}"
    fun lessons(contextId: Long, cefr: String, name: String, mode: StudyMode): String =
        "lessons/$contextId/$cefr?name=${Uri.encode(name)}&mode=${mode.name}"

    const val LESSON = "lesson/{contextId}/{cefr}/{index}?mode={mode}"
    fun lesson(contextId: Long, cefr: String, index: Int, mode: StudyMode): String =
        "lesson/$contextId/$cefr/$index?mode=${mode.name}"
}

@Composable
fun AppNav(container: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val factory = remember(container) { AppViewModelFactory(container) }
    var studyMode by rememberSaveable { mutableStateOf(StudyMode.VI_EN) }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = viewModel,
                studyMode = studyMode,
                onStudyModeChange = { studyMode = it },
                onSearch = { navController.navigate(Routes.SEARCH) },
                onReview = { navController.navigate(Routes.review(it)) },
                onOpenContext = { context, mode ->
                    navController.navigate(Routes.levels(context.id, context.name, mode))
                }
            )
        }

        composable(Routes.SEARCH) {
            val viewModel: SearchViewModel = viewModel(factory = factory)
            SearchScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onWord = { navController.navigate(Routes.word(it)) }
            )
        }

        composable(
            route = Routes.WORD,
            arguments = listOf(
                navArgument("word") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val viewModel: WordDetailViewModel = viewModel(factory = factory)
            val encoded = entry.arguments?.getString("word").orEmpty()
            val display = entry.arguments?.getString("name").orEmpty().ifBlank { encoded }
            WordDetailScreen(
                viewModel = viewModel,
                word = Uri.decode(display),
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REVIEW) { entry ->
            val viewModel: ReviewViewModel = viewModel(factory = factory)
            val type = entry.arguments?.getString("type").orEmpty()
            ReviewScreen(
                viewModel = viewModel,
                reviewType = runCatching { ReviewType.fromWire(type) }
                    .getOrDefault(ReviewType.FLASHCARD),
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.LEVELS,
            arguments = listOf(
                navArgument("contextId") { type = NavType.LongType },
                navArgument("name") { type = NavType.StringType; defaultValue = "" },
                navArgument("mode") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val viewModel: StudyBrowseViewModel = viewModel(factory = factory)
            val contextId = entry.arguments?.getLong("contextId") ?: 0L
            val name = Uri.decode(entry.arguments?.getString("name").orEmpty())
            val mode = modeOf(entry.arguments?.getString("mode"))
            LevelScreen(
                viewModel = viewModel,
                contextId = contextId,
                contextName = name.ifBlank { "Chủ đề $contextId" },
                modeLabel = mode.label,
                onLevel = { cefr ->
                    navController.navigate(Routes.lessons(contextId, cefr, name, mode))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.LESSONS,
            arguments = listOf(
                navArgument("contextId") { type = NavType.LongType },
                navArgument("cefr") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType; defaultValue = "" },
                navArgument("mode") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val viewModel: StudyBrowseViewModel = viewModel(factory = factory)
            val contextId = entry.arguments?.getLong("contextId") ?: 0L
            val cefr = entry.arguments?.getString("cefr").orEmpty()
            val mode = modeOf(entry.arguments?.getString("mode"))
            LessonListScreen(
                viewModel = viewModel,
                contextId = contextId,
                cefr = cefr,
                reviewType = mode.reviewType,
                modeLabel = mode.label,
                onLesson = { index ->
                    navController.navigate(Routes.lesson(contextId, cefr, index, mode))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(
                navArgument("contextId") { type = NavType.LongType },
                navArgument("cefr") { type = NavType.StringType },
                navArgument("index") { type = NavType.IntType },
                navArgument("mode") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            val viewModel: ReviewViewModel = viewModel(factory = factory)
            val mode = modeOf(entry.arguments?.getString("mode"))
            LessonScreen(
                viewModel = viewModel,
                key = LessonKey(
                    contextId = entry.arguments?.getLong("contextId") ?: 0L,
                    cefr = entry.arguments?.getString("cefr").orEmpty(),
                    lessonIndex = entry.arguments?.getInt("index") ?: 0,
                    reviewType = mode.reviewType
                ),
                onBack = { navController.popBackStack() }
            )
        }
    }
}

private fun modeOf(wire: String?): StudyMode =
    StudyMode.entries.firstOrNull { it.name == wire } ?: StudyMode.VI_EN

/** The two study modes the hierarchy offers (SuperTask #6). */
enum class StudyMode(val reviewType: ReviewType, val label: String) {
    VI_EN(ReviewType.VI_EN, "Việt → Anh"),
    FLASHCARD(ReviewType.FLASHCARD, "Thẻ ghi nhớ")
}
