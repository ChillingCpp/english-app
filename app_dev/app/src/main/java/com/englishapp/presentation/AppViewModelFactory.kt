package com.englishapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.englishapp.di.AppContainer
import com.englishapp.presentation.home.HomeViewModel
import com.englishapp.presentation.review.ReviewViewModel
import com.englishapp.presentation.search.SearchViewModel

/** Keeps ViewModel construction next to the container instead of repeating factories at call sites. */
class AppViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(HomeViewModel::class.java) ->
            HomeViewModel(container.dictionary, container.learning) as T

        modelClass.isAssignableFrom(SearchViewModel::class.java) ->
            SearchViewModel(container.dictionary) as T

        modelClass.isAssignableFrom(ReviewViewModel::class.java) ->
            ReviewViewModel(container.reviewService) as T

        else -> throw IllegalArgumentException("unknown ViewModel: ${modelClass.name}")
    }
}
