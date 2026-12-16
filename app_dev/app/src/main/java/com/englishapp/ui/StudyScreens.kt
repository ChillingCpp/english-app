package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.Lesson
import com.englishapp.presentation.study.StudyBrowseViewModel

/** CEFR levels available for one topic, each with its sense count. */
@Composable
fun LevelScreen(
    viewModel: StudyBrowseViewModel,
    contextId: Long,
    contextName: String,
    modeLabel: String,
    onLevel: (String) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(contextId) { viewModel.loadLevels(contextId) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Quay lại") }
        Text(contextName, style = MaterialTheme.typography.headlineSmall)
        Text("Chế độ: $modeLabel", style = MaterialTheme.typography.bodyMedium)

        when {
            state.loading -> CircularProgressIndicator()
            state.error != null -> Text("Lỗi: ${state.error}", color = MaterialTheme.colorScheme.error)
            state.levels.isEmpty() -> Text("Chủ đề này chưa có từ vựng.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.levels, key = { it.first }) { (level, count) ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onLevel(level) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(level, fontWeight = FontWeight.SemiBold)
                                Text("$count nghĩa", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Lessons of ≤30 words cut from one (topic, level) bucket. */
@Composable
fun LessonListScreen(
    viewModel: StudyBrowseViewModel,
    contextId: Long,
    cefr: String,
    modeLabel: String,
    onLesson: (Int) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(contextId, cefr) { viewModel.loadLessons(contextId, cefr) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Quay lại") }
        Text("$cefr · $modeLabel", style = MaterialTheme.typography.headlineSmall)

        when {
            state.loading -> CircularProgressIndicator()
            state.error != null -> Text("Lỗi: ${state.error}", color = MaterialTheme.colorScheme.error)
            state.lessons.isEmpty() -> Text("Cấp độ này chưa có bài học.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.lessons, key = { it.index }) { lesson ->
                    LessonRow(lesson, onClick = { onLesson(lesson.index) })
                }
            }
        }
    }
}

@Composable
private fun LessonRow(lesson: Lesson, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(lesson.title, fontWeight = FontWeight.Medium)
                Text("Học lại", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
