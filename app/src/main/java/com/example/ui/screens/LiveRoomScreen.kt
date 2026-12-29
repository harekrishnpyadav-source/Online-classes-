package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.LiveCommentEntity
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.Roles
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.components.BundledImage
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatTimestamp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomScreen(
    liveClassId: Long,
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    BackHandler { viewModel.popOverlay() }
    val lang = state.language
    val context = LocalContext.current
    val liveClass by viewModel.observeLiveClass(liveClassId).collectAsStateWithLifecycle(initialValue = null)
    val allComments by viewModel.observeComments(liveClassId).collectAsStateWithLifecycle(initialValue = emptyList())

    val isAdmin = state.isAdmin
    val visibleComments = if (isAdmin) allComments else allComments.filter { !it.isHidden }
    var commentDraft by rememberSaveable { mutableStateOf("") }
    var replyingTo by rememberSaveable { mutableStateOf<Long?>(null) }
    var replyText by rememberSaveable { mutableStateOf("") }
    var showEndDialog by rememberSaveable { mutableStateOf(false) }
    var recordingUriInput by rememberSaveable { mutableStateOf("") }

    val session = liveClass
    val isLive = session?.status == "LIVE"
    val subject = session?.let { BiharBoardCurriculum.byId(it.subjectId) }

    if (showEndDialog && session != null) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            title = { Text(tr(lang, "End Live & Save Recording", "लाइव समाप्त करें व रिकॉर्डिंग सहेजें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        tr(
                            lang,
                            "This ends the session and automatically publishes it in Recorded Classes under ${subject?.displayName(lang)}.",
                            "यह कक्षा समाप्त करके इसे रिकॉर्डेड क्लासेस में स्वतः प्रकाशित कर देगा।",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = recordingUriInput,
                        onValueChange = { recordingUriInput = it },
                        label = { Text(tr(lang, "Recording URL (optional)", "रिकॉर्डिंग लिंक (वैकल्पिक)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.endLiveAndPublish(session.id, recordingUriInput, closeRoom = true)
                        showEndDialog = false
                    },
                ) { Text(tr(lang, "End & Publish", "समाप्त करें")) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) { Text(tr(lang, "Cancel", "रद्द")) }
            },
        )
    }

    if (replyingTo != null) {
        AlertDialog(
            onDismissRequest = { replyingTo = null },
            title = { Text(tr(lang, "Reply to Student", "छात्र को उत्तर दें")) },
            text = {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text(tr(lang, "Your reply", "आपका उत्तर")) },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    val cid = replyingTo ?: return@Button
                    if (replyText.isNotBlank()) viewModel.replyToComment(cid, replyText)
                    replyingTo = null
                    replyText = ""
                }) { Text(tr(lang, "Send Reply", "उत्तर भेजें")) }
            },
            dismissButton = {
                TextButton(onClick = { replyingTo = null }) { Text(tr(lang, "Cancel", "रद्द")) }
            },
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = viewModel::popOverlay) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(session?.title ?: tr(lang, "Live Classroom", "लाइव कक्षा"), style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        if (subject != null && session != null) {
                            Text(
                                "${subject.displayName(lang)} • ${session.chapterName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                },
                actions = {
                    if (isAdmin && isLive && session != null) {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            onClick = {
                                recordingUriInput = session.streamUrl
                                showEndDialog = true
                            },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("end_live_class_button"),
                        ) {
                            Icon(Icons.Rounded.StopCircle, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(lang, "End", "समाप्त"))
                        }
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = commentDraft,
                        onValueChange = { commentDraft = it },
                        placeholder = {
                            Text(
                                if (isAdmin) tr(lang, "Post announcement to class...", "कक्षा में संदेश लिखें...")
                                else tr(lang, "Ask a doubt or comment...", "सवाल या टिप्पणी लिखें...")
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_comment_input"),
                    )
                    Button(
                        onClick = {
                            if (commentDraft.isNotBlank()) {
                                viewModel.postComment(liveClassId, commentDraft)
                                commentDraft = ""
                            }
                        },
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("live_comment_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send comment")
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Stream studio stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                BundledImage(
                    resId = R.drawable.img_live_studio,
                    contentDescription = "Live studio backdrop",
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x88000000), Color(0x55000000), Color(0xBB000000))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isLive) LivePulseBadge(text = tr(lang, "LIVE CLASS", "लाइव जारी"))
                    else StatusBadge(
                        text = tr(lang, "ENDED & RECORDED", "समाप्त व रिकॉर्डेड"),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val hasUrl = !session?.streamUrl.isNullOrBlank()
                    if (hasUrl) {
                        OutlinedButton(
                            onClick = {
                                val url = session?.streamUrl ?: return@OutlinedButton
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr(lang, "Open Live Video Stream", "लाइव वीडियो स्ट्रीम खोलें"))
                        }
                    } else {
                        Text(
                            tr(
                                lang,
                                "Interactive Classroom Session • Connect an HLS/YouTube Live URL for remote broadcast.",
                                "इंटरैक्टिव कक्षा सत्र • वीडियो प्रसारण हेतु लाइव स्ट्रीम लिंक जोड़ें।",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            }

            // Real-time comments list
            Text(
                text = tr(lang, "Live Comments (${visibleComments.size})", "लाइव टिप्पणियाँ (${visibleComments.size})"),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visibleComments, key = { it.id }) { comment: LiveCommentEntity ->
                    val isFaculty = comment.authorRole == Roles.ADMIN
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            comment.isHidden -> MaterialTheme.colorScheme.surfaceContainerHigh
                            isFaculty -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        comment.authorName,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isFaculty) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (isFaculty) {
                                        StatusBadge(
                                            text = tr(lang, "Admin", "शिक्षक"),
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    }
                                    if (comment.isHidden) {
                                        StatusBadge(
                                            text = tr(lang, "Hidden", "छिपा हुआ"),
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                }
                                Text(formatTimestamp(comment.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(comment.message, style = MaterialTheme.typography.bodyMedium)

                            if (comment.adminReply.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = "${tr(lang, "Admin Reply", "शिक्षक का उत्तर")}: ${comment.adminReply}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(8.dp),
                                    )
                                }
                            }

                            if (isAdmin) {
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    IconButton(onClick = {
                                        replyText = comment.adminReply
                                        replyingTo = comment.id
                                    }) {
                                        Icon(Icons.Rounded.Reply, contentDescription = "Reply")
                                    }
                                    IconButton(onClick = {
                                        viewModel.toggleCommentHidden(comment.id, !comment.isHidden)
                                    }) {
                                        Icon(
                                            if (comment.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                            contentDescription = "Moderate visibility",
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteComment(comment.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete comment", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}
