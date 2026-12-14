package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.Rating
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.review.ReviewViewModel

private val ratings = listOf(
    Rating.AGAIN to "Quên",
    Rating.HARD to "Khó",
    Rating.GOOD to "Được",
    Rating.EASY to "Dễ"
)

@Composable
fun ReviewScreen(viewModel: ReviewViewModel, reviewType: ReviewType, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(reviewType) { viewModel.start(reviewType) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Kết thúc") }
        Text(modeLabel(reviewType), style = MaterialTheme.typography.titleMedium)

        if (state.items.isNotEmpty()) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth()
            )
            Text("${state.position}/${state.total}", style = MaterialTheme.typography.bodySmall)
        }

        val item = state.current
        when {
            state.loading && state.items.isEmpty() -> CircularProgressIndicator()

            state.error != null && state.items.isEmpty() -> Text(state.error!!)

            item == null -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    if (state.items.isEmpty()) "Không có thẻ nào đến hạn."
                    else "Đã xong phiên học.",
                    style = MaterialTheme.typography.headlineSmall
                )
                Button(onClick = onBack) { Text("Về trang chủ") }
            }

            else -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (item.isNew) Text("Thẻ mới", style = MaterialTheme.typography.labelMedium)

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(item.promptText, style = MaterialTheme.typography.headlineSmall)
                        if (reviewType == ReviewType.FLASHCARD && !state.revealed) {
                            Text(
                                "Nhớ được nghĩa của từ này?",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (state.revealed || state.answered) {
                            Text(
                                item.answer.primary,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }

                when {
                    state.answered -> {
                        val outcome = state.outcome!!
                        Text(
                            if (outcome.isCorrect) "Đúng" else "Sai",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (!outcome.isCorrect) {
                            Text("Đáp án: ${item.answer.primary}")
                        }
                        outcome.matchedAnswer?.let { Text("Khớp: $it") }
                        Button(onClick = viewModel::next, modifier = Modifier.fillMaxWidth()) {
                            Text("Tiếp")
                        }
                    }

                    reviewType == ReviewType.FLASHCARD -> {
                        if (!state.revealed) {
                            Button(onClick = viewModel::reveal, modifier = Modifier.fillMaxWidth()) {
                                Text("Hiện đáp án")
                            }
                        } else {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ratings.forEach { (rating, label) ->
                                    Button(
                                        onClick = { viewModel.rate(rating) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text(label) }
                                }
                            }
                        }
                    }

                    else -> {
                        OutlinedTextField(
                            value = state.input,
                            onValueChange = viewModel::onInputChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Câu trả lời") },
                            singleLine = true,
                            enabled = !state.loading
                        )
                        Button(
                            onClick = viewModel::submit,
                            enabled = !state.loading && state.input.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Kiểm tra") }
                    }
                }
            }
        }
    }
}

private fun modeLabel(type: ReviewType): String = when (type) {
    ReviewType.FLASHCARD -> "Thẻ ghi nhớ"
    ReviewType.EN_VI -> "Anh → Việt"
    ReviewType.VI_EN -> "Việt → Anh"
    ReviewType.CONTEXT_EN -> "Điền từ"
}
