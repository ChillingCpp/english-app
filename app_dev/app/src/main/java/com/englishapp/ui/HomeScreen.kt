package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.ReviewType
import com.englishapp.presentation.home.HomeViewModel

private val modes = listOf(
    ReviewType.FLASHCARD to "Thẻ ghi nhớ",
    ReviewType.EN_VI to "Anh → Việt",
    ReviewType.VI_EN to "Việt → Anh",
    ReviewType.CONTEXT_EN to "Điền từ"
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearch: () -> Unit,
    onStart: (ReviewType) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("English App", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Ôn tập theo lịch SM-2, hoàn toàn ngoại tuyến.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (state.loading) {
            CircularProgressIndicator()
            return@Column
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${state.totalWords} từ · ${state.totalSenses} nghĩa · ${state.totalExamples} ví dụ",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Đã học ${state.studied} nghĩa",
                    style = MaterialTheme.typography.bodySmall
                )
                state.dictionaryVersion?.let {
                    Text("Từ điển phiên bản $it", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        modes.forEach { (type, label) ->
            val due = state.due[type] ?: 0
            Button(
                onClick = { onStart(type) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (due > 0) "$label · $due thẻ đến hạn" else label)
            }
        }

        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onSearch, modifier = Modifier.fillMaxWidth()) {
            Text("Tra từ điển")
        }
    }
}
