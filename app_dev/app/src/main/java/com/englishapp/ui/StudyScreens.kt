package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.Lesson
import com.englishapp.domain.model.LessonKey
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.study.StudyBrowseViewModel
import kotlinx.coroutines.launch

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
    reviewType: ReviewType,
    modeLabel: String,
    onLesson: (Int) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(contextId, cefr, reviewType) { viewModel.loadLessons(contextId, cefr, reviewType) }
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
                    LessonRow(
                        lesson = lesson,
                        studied = state.studied[lesson.index] ?: 0,
                        onStart = { onLesson(lesson.index) },
                        onRestart = {
                            viewModel.resetLesson(LessonKey(contextId, cefr, lesson.index, reviewType))
                            onLesson(lesson.index)
                        }
                    )
                }
            }
        }
    }
}

/** One lesson with its own progress: how many words are already studied, plus a guarded restart. */
@Composable
private fun LessonRow(
    lesson: Lesson,
    studied: Int,
    onStart: () -> Unit,
    onRestart: suspend () -> Unit
) {
    val scope = rememberCoroutineScope()
    var confirming by remember { mutableStateOf(false) }
    val total = lesson.senses.size

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(lesson.title, fontWeight = FontWeight.Medium)
                Text("$studied/$total từ đã học", style = MaterialTheme.typography.bodySmall)
            }
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else studied.toFloat() / total },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onStart, modifier = Modifier.weight(1f)) {
                    Text(if (studied > 0) "Tiếp tục" else "Bắt đầu")
                }
                OutlinedButton(onClick = { confirming = true }, enabled = studied > 0) {
                    Text("Học lại")
                }
            }
        }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Học lại bài này?") },
            text = {
                Text("Tiến độ của bài sẽ bị xoá và bạn sẽ học lại từ đầu, thứ tự từ được xáo trộn mới.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    scope.launch { onRestart() }
                }) { Text("Học lại") }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text("Huỷ") }
            }
        )
    }
}
