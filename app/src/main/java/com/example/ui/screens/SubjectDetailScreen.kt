package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.OverlayScreen
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: String,
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    BackHandler { viewModel.popOverlay() }
    val lang = state.language
    val subject = BiharBoardCurriculum.byId(subjectId)
    var selectedChapter by rememberSaveable { mutableStateOf("ALL") }
    var expandedQuestionId by rememberSaveable { mutableStateOf<Long?>(null) }

    val subjectLive = state.liveNow.filter {
        it.subjectId == subjectId && (selectedChapter == "ALL" || it.chapterName == selectedChapter)
    }
    val subjectVideos = state.recordedClasses.filter {
        it.subjectId == subjectId && (selectedChapter == "ALL" || it.chapterName == selectedChapter)
    }
    val subjectNotes = state.studyMaterials.filter {
        it.subjectId == subjectId && (selectedChapter == "ALL" || it.chapterName == selectedChapter)
    }
    val subjectQuestions = state.questions.filter {
        it.subjectId == subjectId && (selectedChapter == "ALL" || it.chapterName == selectedChapter)
    }
    val importantQuestions = subjectQuestions.filter { it.isImportantQuestion }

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
                    Column {
                        Text(subject.displayName(lang), style = MaterialTheme.typography.titleLarge)
                        Text(
                            tr(lang, "${subject.chapters.size} Bihar Board chapters", "${subject.chapters.size} अध्याय"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = subject.accentColor.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(subject.accentColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(subject.icon, null, tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(28.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(subject.displayName(lang), style = MaterialTheme.typography.titleLarge)
                            Text(
                                tr(
                                    lang,
                                    "${subjectVideos.size} videos • ${subjectNotes.size} notes • ${subjectQuestions.size} MCQs",
                                    "${subjectVideos.size} वीडियो • ${subjectNotes.size} नोट्स • ${subjectQuestions.size} प्रश्न",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedChapter == "ALL",
                            onClick = { selectedChapter = "ALL" },
                            label = { Text(tr(lang, "All Chapters", "सभी अध्याय")) },
                        )
                    }
                    items(subject.chapters) { chapter ->
                        FilterChip(
                            selected = selectedChapter == chapter,
                            onClick = { selectedChapter = chapter },
                            label = { Text(chapter, maxLines = 1) },
                        )
                    }
                }
            }

            // Practice Test quick launch
            item {
                Button(
                    onClick = {
                        viewModel.pushOverlay(
                            OverlayScreen.PracticeQuiz(subjectId, selectedChapter.takeIf { it != "ALL" })
                        )
                    },
                    enabled = subjectQuestions.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Icon(Icons.Rounded.Quiz, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr(
                            lang,
                            "Start Practice Test (${subjectQuestions.size} Qs)",
                            "प्रैक्टिस टेस्ट शुरू करें (${subjectQuestions.size} प्रश्न)",
                        )
                    )
                }
            }

            // Live classes
            if (subjectLive.isNotEmpty()) {
                item { SectionHeader(title = tr(lang, "Live Classes", "लाइव क्लासेस")) }
                items(subjectLive, key = { "sl_${it.id}" }) { live ->
                    Card(
                        onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(live.id)) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.LiveTv, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                LivePulseBadge()
                                Text(live.title, style = MaterialTheme.typography.titleSmall)
                            }
                            Button(onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(live.id)) }) {
                                Text(tr(lang, "Join", "जुड़ें"))
                            }
                        }
                    }
                }
            }

            // Recorded videos
            item { SectionHeader(title = tr(lang, "Recorded Classes", "रिकॉर्डेड वीडियो")) }
            if (subjectVideos.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Rounded.LiveTv,
                        title = tr(lang, "No Recordings Yet", "अभी कोई रिकॉर्डिंग नहीं"),
                        description = tr(lang, "Admin-uploaded and archived live classes appear here.", "रिकॉर्ड किए गए वीडियो यहाँ दिखेंगे।"),
                    )
                }
            } else {
                items(subjectVideos, key = { "sv_${it.id}" }) { video ->
                    val progress = state.myVideoProgress[video.id]
                    val unlocked = state.hasPaidAccess(video.courseId)
                    RecordedVideoRow(
                        video = video,
                        language = lang,
                        unlocked = unlocked,
                        savedPositionMs = progress?.positionMs ?: 0L,
                        durationMs = progress?.durationMs ?: 0L,
                        onClick = {
                            if (unlocked) viewModel.pushOverlay(OverlayScreen.VideoPlayer(video))
                            else viewModel.showMessage(tr(lang, "Enroll in the course to unlock.", "कोर्स में नामांकन करें।"))
                        },
                    )
                }
            }

            // PDF notes
            item { SectionHeader(title = tr(lang, "PDF Notes & Papers", "नोट्स एवं प्रश्न पत्र")) }
            if (subjectNotes.isEmpty()) {
                item {
                    Text(
                        tr(lang, "No PDF notes uploaded for this filter yet.", "इस चयन के लिए अभी कोई नोट्स नहीं है।"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(subjectNotes, key = { "sn_${it.id}" }) { mat ->
                    val unlocked = mat.isFreePreview || state.hasPaidAccess(mat.courseId)
                    StudyMaterialRow(
                        material = mat,
                        language = lang,
                        unlocked = unlocked,
                        onClick = {
                            if (unlocked) viewModel.pushOverlay(OverlayScreen.PdfViewer(mat))
                            else viewModel.showMessage(tr(lang, "Enroll to open this restricted PDF.", "इस PDF हेतु नामांकन करें।"))
                        },
                    )
                }
            }

            // Important Board Questions
            if (importantQuestions.isNotEmpty()) {
                item { SectionHeader(title = tr(lang, "Important Board Questions", "महत्वपूर्ण बोर्ड प्रश्न")) }
                items(importantQuestions, key = { "imp_${it.id}" }) { q ->
                    val isExpanded = expandedQuestionId == q.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedQuestionId = if (isExpanded) null else q.id },
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Star, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (lang == AppLanguage.HINDI) q.answerHi.ifBlank { q.questionHi } else q.answerEn.ifBlank { q.questionEn },
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Expand hint",
                                )
                            }
                            AnimatedVisibility(visible = isExpanded) {
                                Text(
                                    text = tr(lang, q.explanationEn, q.explanationHi),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
