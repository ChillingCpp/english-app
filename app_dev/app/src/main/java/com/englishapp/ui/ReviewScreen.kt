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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.AnswerOutcome
import com.englishapp.domain.model.LessonKey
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
    ReviewType.GRAMMAR -> "Ngữ pháp"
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

/** One lesson launched from the study hierarchy — resumes the words still to study. */
@Composable
fun LessonScreen(
    viewModel: ReviewViewModel,
    key: LessonKey,
    onBack: () -> Unit
) {
    LaunchedEffect(key) { viewModel.startLesson(key) }
    ReviewScaffold(
        viewModel,
        "${key.cefr} · Bài ${key.lessonIndex + 1} · ${modeLabel(key.reviewType)}",
        onBack
    )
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

        if (state.isLesson) {
            LessonProgressHeader(
                completed = state.lessonCompleted,
                total = state.lessonTotal,
                progress = state.lessonProgress,
                onRestart = viewModel::restartLesson
            )
        }

        when {
            state.loading -> CircularProgressIndicator()

            state.error != null -> Text(
                "Lỗi: ${state.error}",
                color = MaterialTheme.colorScheme.error
            )

            state.finished -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (state.isLesson) {
                        "Đã học xong ${state.lessonCompleted}/${state.lessonTotal} từ trong bài."
                    } else {
                        "Đã học xong ${state.total} từ."
                    },
                    style = MaterialTheme.typography.titleMedium
                )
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
                    ReviewCard(item)
                    if (!state.revealed) {
                        AnswerInput(viewModel, item, state.input)
                        Button(
                            onClick = viewModel::submit,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Xem đáp án") }
                    } else {
                        AnswerReveal(item, state.feedback, state.checking, state.input)
                        Text(
                            "Bạn tự chấm mức độ nhớ:",
                            style = MaterialTheme.typography.labelLarge
                        )
                        RatingButtons(
                            selected = state.selectedRating,
                            enabled = !state.committing,
                            onRate = viewModel::rate
                        )
                        state.selectedRating?.let { selected ->
                            Text(
                                "Bạn đang chọn: ${ratings.first { it.first == selected }.second}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = viewModel::next,
                                enabled = !state.committing,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (state.committing) "Đang lưu…" else if (state.index + 1 >= state.total) "Hoàn tất" else "Tiếp")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Progress inside the lesson plus the button that starts the lesson over. */
@Composable
private fun LessonProgressHeader(
    completed: Int,
    total: Int,
    progress: Float,
    onRestart: () -> Unit
) {
    var asking by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Đã học $completed/$total từ trong bài",
                style = MaterialTheme.typography.labelLarge
            )
            OutlinedButton(onClick = { asking = true }) { Text("Học lại") }
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
    }

    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text("Học lại bài này?") },
            text = {
                Text(
                    "Tiến độ của bài sẽ bị xoá. Bài học sẽ bắt đầu lại từ từ đầu " +
                        "với thứ tự từ được xáo trộn mới."
                )
            },
            confirmButton = {
                TextButton(onClick = { asking = false; onRestart() }) { Text("Học lại") }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) { Text("Huỷ") }
            }
        )
    }
}

@Composable
private fun ReviewCard(item: ReviewItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(item.promptText, style = MaterialTheme.typography.headlineSmall)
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

/**
 * The answer panel: first whether the learner's own answer was right, then the answer with the
 * information that helps learning it — meaning, part of speech, example sentence.
 */
@Composable
private fun AnswerReveal(
    item: ReviewItem,
    feedback: AnswerOutcome?,
    checking: Boolean,
    typedAnswer: String
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when {
                checking -> Text(
                    "Đang kiểm tra câu trả lời…",
                    style = MaterialTheme.typography.titleMedium
                )

                feedback is AnswerOutcome.Correct -> Text(
                    "✔ Bạn đã trả lời đúng.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                feedback is AnswerOutcome.Incorrect -> Text(
                    "✘ Bạn đã trả lời sai.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )

                typedAnswer.isNotBlank() -> Text(
                    "Chưa kiểm tra được câu trả lời của bạn.",
                    style = MaterialTheme.typography.titleMedium
                )

                else -> Text(
                    "Bạn chưa nhập câu trả lời.",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (feedback is AnswerOutcome.Incorrect && typedAnswer.isNotBlank()) {
                Text("Bạn đã nhập: $typedAnswer", style = MaterialTheme.typography.bodySmall)
            }

            Text("Đáp án", style = MaterialTheme.typography.labelLarge)
            Text(item.answer.primary, style = MaterialTheme.typography.titleLarge)

            if (item.meaningVi.isNotBlank() && item.meaningVi != item.answer.primary) {
                Text("Nghĩa", style = MaterialTheme.typography.labelLarge)
                Text(item.meaningVi, style = MaterialTheme.typography.bodyLarge)
            }

            PartOfSpeech.label(item.partOfSpeech)?.let { pos ->
                Text("Từ loại", style = MaterialTheme.typography.labelLarge)
                Text(pos, style = MaterialTheme.typography.bodyLarge)
            }

            item.exampleSentence?.takeIf { it.isNotBlank() }?.let { example ->
                Text("Câu ví dụ", style = MaterialTheme.typography.labelLarge)
                Text(example, style = MaterialTheme.typography.bodyMedium)
            }

            Text("Chú giải nghĩa", style = MaterialTheme.typography.labelLarge)
            Text(
                "Chưa hỗ trợ — dữ liệu chú giải nghĩa chưa có trong DB.",
                style = MaterialTheme.typography.bodyMedium
            )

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
private fun RatingButtons(
    selected: Rating?,
    enabled: Boolean,
    onRate: (Rating) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ratings.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { (rating, label) ->
                    val isSelected = rating == selected
                    OutlinedButton(
                        onClick = { onRate(rating) },
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                        colors = if (isSelected) {
                            androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            androidx.compose.material3.ButtonDefaults.outlinedButtonColors()
                        },
                        border = if (isSelected) {
                            androidx.compose.foundation.BorderStroke(
                                2.dp,
                                MaterialTheme.colorScheme.primary
                            )
                        } else {
                            null
                        }
                    ) {
                        Text(
                            if (isSelected) "✓ $label" else label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
