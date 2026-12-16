package com.englishapp.di

import android.content.Context
import com.englishapp.data.db.VocabularyDatabase
import com.englishapp.data.db.learning.LearningDatabase
import com.englishapp.data.dictionary.SqliteDictionaryRepository
import com.englishapp.data.evaluation.DefaultAnswerEvaluator
import com.englishapp.data.learning.RoomLearningRepository
import com.englishapp.data.review.DefaultReviewService
import com.englishapp.data.study.DefaultStudyService
import com.englishapp.domain.repository.DictionaryRepository
import com.englishapp.domain.repository.LearningRepository
import com.englishapp.domain.service.AnswerEvaluatorService
import com.englishapp.domain.service.ReviewService
import com.englishapp.domain.service.SrsScheduler
import com.englishapp.domain.service.StudyService
import com.englishapp.domain.srs.Sm2Scheduler

/**
 * Hand-rolled composition root — one module, so a framework would only add
 * indirection.
 *
 * Everything is lazy: opening the 14 MB dictionary on the main thread would jank
 * the first frame, so each dependency is built when a screen first asks for it.
 */
class AppContainer(context: Context, versionCode: Long) {

    private val appContext = context.applicationContext
    private val versionCode = versionCode

    val dictionary: DictionaryRepository by lazy {
        SqliteDictionaryRepository(VocabularyDatabase.get(appContext, this.versionCode))
    }

    val learning: LearningRepository by lazy {
        RoomLearningRepository(LearningDatabase.get(appContext))
    }

    val evaluator: AnswerEvaluatorService by lazy { DefaultAnswerEvaluator() }
    val scheduler: SrsScheduler by lazy { Sm2Scheduler() }

    val reviewService: ReviewService by lazy {
        DefaultReviewService(dictionary, learning, evaluator, scheduler)
    }

    val study: StudyService by lazy { DefaultStudyService(dictionary, reviewService) }

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun install(context: Context, versionCode: Long): AppContainer =
            instance ?: synchronized(this) {
                instance ?: AppContainer(context, versionCode).also { instance = it }
            }
    }
}
