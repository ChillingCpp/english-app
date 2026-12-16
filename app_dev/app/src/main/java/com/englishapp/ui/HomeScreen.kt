package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.ContextCount
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.home.HomeViewModel

/** The two study modes the hierarchy offers (SuperTask #6). */
enum class StudyMode(val reviewType: ReviewType, val label: String) {
    VI_EN(ReviewType.VI_EN, "Việt → Anh"),
    FLASHCARD(ReviewType.FLASHCARD, "Thẻ ghi nhớ")
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearch: () -> Unit,
    onOpenContext: (ContextCount, StudyMode) -> Unit,
    onReview: (ReviewType) -> Unit,
    studyMode: StudyMode,
    onStudyModeChange: (StudyMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("English App", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Học theo chủ đề, ôn tập theo lịch SM-2, hoàn toàn ngoại tuyến.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (state.loading) {
            CircularProgressIndicator()
            return@Column
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "${state.totalWords} từ · ${state.totalSenses} nghĩa · ${state.totalExamples} ví dụ",
                    style = MaterialTheme.typography.titleSmall
                )
                Text("Đã học ${state.studied} nghĩa", style = MaterialTheme.typography.bodySmall)
                state.dictionaryVersion?.let {
                    Text("Từ điển phiên bản $it", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyMode.entries.forEach { mode ->
                FilterChip(
                    selected = mode == studyMode,
                    onClick = { onStudyModeChange(mode) },
                    label = { Text(mode.label) }
                )
            }
        }

        Text("Ôn tập hôm nay", style = MaterialTheme.typography.titleMedium)
        val due = state.due[studyMode.reviewType] ?: 0
        OutlinedButton(
            onClick = { onReview(studyMode.reviewType) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (due > 0) "Ôn $due từ đến hạn (${studyMode.label})"
                else "Chưa có từ đến hạn — chọn chủ đề để học"
            )
        }

        Text("Học theo chủ đề", style = MaterialTheme.typography.titleMedium)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.contexts, key = { it.id }) { context ->
                ContextRow(context, onClick = { onOpenContext(context, studyMode) })
            }
        }

        Spacer(Modifier.height(4.dp))
        Button(onClick = onSearch, modifier = Modifier.fillMaxWidth()) { Text("Tra từ điển") }
    }
}

@Composable
private fun ContextRow(context: ContextCount, onClick: () -> Unit) {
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
                Text(context.name, fontWeight = FontWeight.Medium)
                Text("${context.senseCount} nghĩa", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun modeName(type: ReviewType): String = when (type) {
    ReviewType.FLASHCARD -> "Thẻ"
    ReviewType.EN_VI -> "Anh→Việt"
    ReviewType.VI_EN -> "Việt→Anh"
    ReviewType.CONTEXT_EN -> "Điền từ"
}
