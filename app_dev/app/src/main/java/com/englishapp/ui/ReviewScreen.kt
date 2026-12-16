package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewItem
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.review.ReviewViewModel

private val ratings = listOf(
    Rating.AGAIN to "Quên",
    Rating.HARD to "Khó",
    Rating.GOOD to "Được",
    Rating.EASY to "Dễ"
)

private fun modeLabel(reviewType: ReviewType): String = when (reviewType) {
    ReviewType.FLASHCARD -> "Thẻ ghi nhớ"
    ReviewType.EN_VI -> "Anh Việt"
    ReviewType.VI_EN -> "Việt Anh"
    ReviewType.CONTEXT_EN -> "Điền từ"
}

/** Review batch launched from the dashboard. */
@Composable
fun ReviewScreen(
    viewModel: ReviewViewModel,
    reviewType: ReviewType,
    onBack: () -> Unit
) {
    LaunchedEffect(reviewType) { viewModel.start(reviewType) }
    ReviewScaffold(viewModel, modeLabel(reviewType), onBack)
}

/** One lesson launched from the study hierarchy. */
@Composable
fun LessonScreen(
    viewModel: ReviewViewModel,
    contextId: Long,
    cefr: String,
    lessonIndex: Int,
    reviewType: ReviewType,
    onBack: () -> Unit
) {
    LaunchedEffect(contextId, cefr, lessonIndex, reviewType) {
        viewModel.startLesson(contextId, cefr, lessonIndex, reviewType)
    }
    ReviewScaffold(viewModel, "$cefr · Bài ${lessonIndex + 1} · ${modeLabel(reviewType)}", onBack)
}

@Composable
private fun ReviewScaffold(
    viewModel: ReviewViewModel,
    title: String,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Kết thúc") }
        Text(title, style = MaterialTheme.typography.titleLarge)

        when {
            state.loading -> CircularProgressIndicator()

            state.error != null -> Text(
                "Lỗi: ${state.error}",
                color = MaterialTheme.colorScheme.error
            )

            state.finished -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Đã học xong ${state.total} từ.", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Các từ vừa học đã vào danh sách cần ôn theo lịch SM-2.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Xong") }
            }

            else -> {
                Text(
                    "${state.position}/${state.total}",
                    style = MaterialTheme.typography.labelLarge
                )
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier.fillMaxWidth()
                )
                state.current?.let { item ->
                    ReviewCard(item, state.revealed)
                    if (!state.revealed) {
                        AnswerInput(viewModel, item, state.input)
                        Button(
                            onClick = viewModel::submit,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Xem đáp án") }
                    } else {
                        AnswerReveal(item)
                        Text(
                            "Bạn tự chấm mức độ nhớ:",
                            style = MaterialTheme.typography.labelLarge
                        )
                        RatingButtons(
                            enabled = !state.answered,
                            onRate = viewModel::rate
                        )
                        if (state.answered) {
                            Button(onClick = viewModel::next, modifier = Modifier.fillMaxWidth()) {
                                Text(if (state.index + 1 >= state.total) "Hoàn tất" else "Tiếp")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(item: ReviewItem, revealed: Boolean) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val prompt = when (item.reviewType) {
                ReviewType.CONTEXT_EN -> item.cloze ?: item.promptText
                else -> item.promptText
            }
            Text(prompt, style = MaterialTheme.typography.headlineSmall)
            if (item.reviewType == ReviewType.FLASHCARD && revealed) {
                Text(item.meaningVi, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun AnswerInput(
    viewModel: ReviewViewModel,
    item: ReviewItem,
    input: String
) {
    if (item.reviewType == ReviewType.FLASHCARD) return
    OutlinedTextField(
        value = input,
        onValueChange = viewModel::onInputChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Câu trả lời") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { viewModel.submit() })
    )
}

@Composable
private fun AnswerReveal(item: ReviewItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Đáp án", style = MaterialTheme.typography.labelLarge)
            Text(item.answer.primary, style = MaterialTheme.typography.titleLarge)
            if (item.answer.accepted.isNotEmpty()) {
                Text(
                    "Chấp nhận: " + item.answer.accepted.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (item.answer.synonyms.isNotEmpty()) {
                Text(
                    "Đồng nghĩa: " + item.answer.synonyms.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun RatingButtons(enabled: Boolean, onRate: (Rating) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ratings.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { (rating, label) ->
                    OutlinedButton(
                        onClick = { onRate(rating) },
                        enabled = enabled,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
