package com.englishapp.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.englishapp.di.AppContainer
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.AppViewModelFactory
import com.englishapp.presentation.home.HomeViewModel
import com.englishapp.presentation.review.ReviewViewModel
import com.englishapp.presentation.search.SearchViewModel

private object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val REVIEW = "review/{type}"

    fun review(type: ReviewType) = "review/${type.wire}"
}

@Composable
fun AppNav(container: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val factory = remember(container) { AppViewModelFactory(container) }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier
    ) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = viewModel,
                onSearch = { navController.navigate(Routes.SEARCH) },
                onStart = { type -> navController.navigate(Routes.review(type)) }
            )
        }

        composable(Routes.SEARCH) {
            val viewModel: SearchViewModel = viewModel(factory = factory)
            SearchScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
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
    }
}
