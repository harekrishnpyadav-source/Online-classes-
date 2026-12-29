package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.components.EmptyStateBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeQuizScreen(
    subjectId: String,
    chapterName: String?,
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    BackHandler { viewModel.popOverlay() }
    val lang = state.language
    val subject = BiharBoardCurriculum.byId(subjectId)
    val questions = state.questions.filter {
        it.subjectId == subjectId && (chapterName == null || it.chapterName == chapterName)
    }

    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<Int?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = viewModel::popOverlay) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        tr(lang, "${subject.displayName(lang)} Practice Test", "${subject.displayName(lang)} टेस्ट"),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (questions.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Rounded.Quiz,
                    title = tr(lang, "No Questions Added", "कोई प्रश्न उपलब्ध नहीं"),
                    description = tr(lang, "Select another chapter or subject to practice.", "अन्य विषय या अध्याय चुनें।"),
                )
            } else if (completed) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(56.dp),
                        )
                        Text(tr(lang, "Test Completed!", "टेस्ट समाप्त!"), style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "$score / ${questions.size}",
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            tr(lang, "Your attempt has been saved to your profile.", "आपका स्कोर प्रोफ़ाइल में सहेजा गया है।"),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Button(
                    onClick = {
                        currentIndex = 0
                        selectedOption = null
                        score = 0
                        completed = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) { Text(tr(lang, "Retry Test", "फिर से प्रयास करें")) }
                OutlinedButton(
                    onClick = viewModel::popOverlay,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) { Text(tr(lang, "Back to Subject", "विषय पर लौटें")) }
            } else {
                val q = questions[currentIndex]
                val options = q.optionsCsv.split("|")
                val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        tr(lang, "Question ${currentIndex + 1} of ${questions.size}", "प्रश्न ${currentIndex + 1} / ${questions.size}"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        tr(lang, "Score: $score", "स्कोर: $score"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(q.chapterName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            if (lang == AppLanguage.HINDI) q.questionHi else q.questionEn,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }

                options.forEachIndexed { idx, opt ->
                    val answered = selectedOption != null
                    val isSelected = selectedOption == idx
                    val isCorrect = idx == q.correctIndex
                    val bg = when {
                        answered && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                        answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val border = when {
                        answered && isCorrect -> MaterialTheme.colorScheme.tertiary
                        answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Surface(
                        onClick = {
                            if (selectedOption == null) {
                                selectedOption = idx
                                if (idx == q.correctIndex) score++
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        border = BorderStroke(1.dp, border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (answered && isCorrect) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary)
                            }
                        }
                    }
                }

                if (selectedOption != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (lang == AppLanguage.HINDI) q.explanationHi else q.explanationEn,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    Button(
                        onClick = {
                            if (currentIndex + 1 < questions.size) {
                                currentIndex++
                                selectedOption = null
                            } else {
                                completed = true
                                viewModel.saveQuizAttempt(subjectId, chapterName ?: "All Chapters", score, questions.size)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Text(
                            if (currentIndex + 1 < questions.size) tr(lang, "Next Question", "अगला प्रश्न")
                            else tr(lang, "Finish & Save Score", "समाप्त व स्कोर सेव करें")
                        )
                    }
                }
            }
        }
    }
}
