package com.englishapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishapp.domain.model.Sense
import com.englishapp.domain.model.SenseRelation
import com.englishapp.presentation.word.WordDetailViewModel

/** Full entry for one word: every meaning, its topics and its relations. */
@Composable
fun WordDetailScreen(
    viewModel: WordDetailViewModel,
    word: String,
    onBack: () -> Unit
) {
    LaunchedEffect(word) { viewModel.load(word) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Quay lại") }

        when {
            state.loading -> CircularProgressIndicator()
            state.error != null -> Text("Lỗi: ${state.error}", color = MaterialTheme.colorScheme.error)
            state.word == null -> Text("Không tìm thấy từ \"$word\".")
            else -> {
                val entry = state.word!!
                Text(entry.word, style = MaterialTheme.typography.headlineMedium)
                entry.pronunciation?.let {
                    Text(it, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    listOfNotNull(PartOfSpeech.label(entry.partOfSpeech), entry.cefr).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium
                )
                entry.senses.forEach { sense ->
                    SenseCard(sense, state.relations[sense.id].orEmpty())
                }
            }
        }
    }
}

@Composable
private fun SenseCard(sense: Sense, relations: List<SenseRelation>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${sense.senseOrder}. ${sense.meaningVi}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    listOfNotNull(PartOfSpeech.label(sense.pos), sense.cefr).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (sense.contexts.isNotEmpty()) {
                Text(
                    "Chủ đề: " + sense.contexts.joinToString(", ") { it.name },
                    style = MaterialTheme.typography.bodySmall
                )
            }
            relations.groupBy { it.label }.forEach { (label, group) ->
                Text(
                    "$label: " + group.joinToString(", ") { it.relatedWord },
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
